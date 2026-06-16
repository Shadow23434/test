import db from "../config/db.js";
import { validationResult } from "express-validator";
import { invalidateDashboardCache } from "./dashboard.controller.js";
import axios from "axios";

export const getTasks = async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const { userId } = req.query;
    const page = parseInt(req.query.page) || 1;
    const limit = parseInt(req.query.limit) || 10;
    const offset = (page - 1) * limit;

    const priority = req.query.priority;
    const assignee = req.query.assignee;
    const date = req.query.date;

    let query = `
      SELECT 
        task_id,
        task_id_platfrom,
        description,
        priority,
        assignee,
        created_at,
        updated_at
       FROM tasks 
       WHERE user_id = $1
    `;
    const params = [userId];
    let paramCount = 1;

    if (priority && priority !== 'all') {
      paramCount++;
      query += ` AND priority = $${paramCount}`;
      params.push(priority);
    }

    if (assignee && assignee !== 'all') {
      paramCount++;
      query += ` AND assignee = $${paramCount}`;
      params.push(assignee);
    }

    if (date) {
      paramCount++;
      query += ` AND DATE(created_at) = $${paramCount}`;
      params.push(date);
    }

    // Count total
    const countQuery = `SELECT COUNT(*) FROM (${query}) as subquery`;
    const countResult = await db.query(countQuery, params);
    const total = parseInt(countResult.rows[0].count);

    // Add pagination
    query += ` ORDER BY created_at DESC LIMIT $${paramCount + 1} OFFSET $${paramCount + 2}`;
    params.push(limit, offset);

    const result = await db.query(query, params);

    res.status(200).json({
      status: "success",
      tasks: result.rows.map((task) => ({
        task_id: task.task_id,
        task_id_platfrom: task.task_id_platfrom,
        description: task.description,
        priority: task.priority || "medium",
        assignee: task.assignee || "Unassigned",
        created_at: task.created_at,
        updated_at: task.updated_at,
      })),
      pagination: {
        total,
        page,
        limit,
        totalPages: Math.ceil(total / limit)
      }
    });
  } catch (error) {
    console.error("Error in getTasks:", error);
    res.status(500).json({
      status: "error",
      message: "Lỗi server khi lấy danh sách task",
    });
  }
};

export const completeTask = async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const { userId, taskId, status } = req.body;

    // Kiểm tra task tồn tại và thuộc về user
    const taskCheck = await db.query(
      `SELECT task_id, user_id 
       FROM tasks 
       WHERE task_id = $1`,
      [taskId]
    );

    if (taskCheck.rows.length === 0) {
      return res.status(400).json({
        error: "Task không tồn tại",
      });
    }

    const task = taskCheck.rows[0];

    // Kiểm tra quyền cập nhật task
    if (task.user_id !== userId) {
      return res.status(403).json({
        error: "Bạn không có quyền cập nhật task này",
      });
    }

    // Cập nhật trạng thái task
    await db.query(
      `UPDATE tasks 
       SET priority = $1, updated_at = NOW()
       WHERE task_id = $2 AND user_id = $3
       RETURNING task_id, priority as status`,
      [status, taskId, userId]
    );

    // Xóa cache dashboard
    invalidateDashboardCache(userId);

    res.json({
      message: "Task updated successfully",
      task: {
        taskId: taskId,
        status: status,
      },
    });
  } catch (error) {
    console.error("Error updating task:", error);
    res.status(500).json({
      error: "Internal server error",
    });
  }
};

export const updateTask = async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const { userId, taskId, description, priority, assignee } = req.body;

    // Check task existence and ownership
    const taskCheck = await db.query(
      `SELECT task_id, user_id FROM tasks WHERE task_id = $1`,
      [taskId]
    );

    if (taskCheck.rows.length === 0) {
      return res.status(404).json({ error: "Task not found" });
    }

    if (taskCheck.rows[0].user_id !== userId) {
      return res.status(403).json({ error: "Unauthorized" });
    }

    // Update task
    const result = await db.query(
      `UPDATE tasks 
       SET description = COALESCE($1, description),
           priority = COALESCE($2, priority),
           assignee = COALESCE($3, assignee),
           updated_at = NOW()
       WHERE task_id = $4 AND user_id = $5
       RETURNING *`,
      [description, priority, assignee, taskId, userId]
    );

    res.json({
      status: "success",
      message: "Task updated successfully",
      task: result.rows[0],
    });
  } catch (error) {
    console.error("Error in updateTask:", error);
    res.status(500).json({
      status: "error",
      message: "Internal server error",
    });
  }
};



export const sendReminders = async (req, res) => {
  try {
    const { userId, taskIds } = req.body;

    if (!taskIds || !Array.isArray(taskIds) || taskIds.length === 0) {
      return res.status(400).json({
        status: "error",
        message: "No tasks selected",
      });
    }

    // Fetch tasks with assignee info
    // We need to join with employees table to get platform info
    // Assignee in tasks table now stores Employee ID (UUID)
    const query = `
      SELECT t.task_id, t.description, t.assignee, e.platform, e.uid_platform
      FROM tasks t
      LEFT JOIN employees e ON t.assignee = e.id AND e.user_id = t.user_id
      WHERE t.task_id = ANY($1) AND t.user_id = $2
    `;

    const result = await db.query(query, [taskIds, userId]);
    const tasks = result.rows;

    // Fetch bot config for this user
    const botConfigResult = await db.query(
      `SELECT platform_configs FROM bot_config WHERE user_id = $1`,
      [userId]
    );

    const platformConfigs = botConfigResult.rows[0]?.platform_configs || {};
    const telegramToken = platformConfigs.telegram?.bot_token;
    const zaloToken = platformConfigs.zalo?.bot_token;

    const results = [];

    for (const task of tasks) {
      if (!task.uid_platform) {
        results.push({
          taskId: task.task_id,
          status: "skipped",
          reason: "No linked employee found for assignee: " + task.assignee,
        });
        continue;
      }

      const message = `Sếp nhắc nhở thực hiện task [${task.description}] sớm, nếu có khó khăn gì thì báo bộ phận liên quan ngay.`;

      try {
        let reminderSent = false;
        let platform = "";

        if (task.platform === 1) {
          // Telegram
          if (telegramToken) {
            await axios.post(`https://api.telegram.org/bot${telegramToken}/sendMessage`, {
              chat_id: task.uid_platform,
              text: message,
            });
            reminderSent = true;
            platform = "telegram";
            results.push({ taskId: task.task_id, status: "sent", platform: "telegram" });
          } else {
            results.push({ taskId: task.task_id, status: "failed", reason: "Missing Telegram Token in Bot Config" });
          }
        } else if (task.platform === 2) {
          // Zalo
          if (zaloToken) {
            await axios.post(
              `https://bot-api.zapps.me/bot${zaloToken}/sendMessage`,
              {
                chat_id: task.uid_platform,
                text: message,
              },
              {
                headers: {
                  "Content-Type": "application/json",
                },
              }
            );
            reminderSent = true;
            platform = "zalo";
            results.push({ taskId: task.task_id, status: "sent", platform: "zalo" });
          } else {
            results.push({ taskId: task.task_id, status: "failed", reason: "Missing Zalo Token in Bot Config" });
          }
        } else {
          results.push({ taskId: task.task_id, status: "skipped", reason: "Unknown platform" });
        }

        // Save to requests table if reminder was sent successfully
        if (reminderSent) {
          const requestResult = await db.query(
            `INSERT INTO requests (user_id, task_id, description, created_at, updated_at)
             VALUES ($1, $2, $3, NOW(), NOW())
             RETURNING id`,
            [userId, task.task_id, `Reminder sent via ${platform}: ${message}`]
          );

          const requestId = requestResult.rows[0].id;

          // Update request tracking for this employee
          // We use ON CONFLICT to update if exists
          await db.query(
            `INSERT INTO request_tracking (employee_id, request_id, task_id, updated_at)
             VALUES ($1, $2, $3, NOW())
             ON CONFLICT (employee_id) 
             DO UPDATE SET request_id = $2, task_id = $3, updated_at = NOW()`,
            [task.assignee, requestId, task.task_id]
          );
        }
      } catch (err) {
        console.error(`Failed to send reminder for task ${task.task_id}:`, err.message);
        results.push({ taskId: task.task_id, status: "failed", error: err.message });
      }
    }

    res.json({
      status: "success",
      results,
    });

  } catch (error) {
    console.error("Error in sendReminders:", error);
    res.status(500).json({
      status: "error",
      message: "Internal server error",
    });
  }
};


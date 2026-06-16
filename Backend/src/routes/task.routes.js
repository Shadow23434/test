import express from "express";
import { query, body } from "express-validator";
import { getTasks, completeTask, updateTask, sendReminders } from "../controllers/task.controller.js";
import { verifyToken } from "../middleware/auth.middleware.js";

const router = express.Router();

/**
 * @swagger
 * tags:
 *   name: Tasks
 *   description: Quản lý các task
 */

/**
 * @swagger
 * /api/tasks:
 *   get:
 *     summary: Lấy danh sách task nhắc việc
 *     description: Lấy danh sách task của một user cụ thể
 *     tags: [Tasks]
 *     security:
 *       - bearerAuth: []
 *     parameters:
 *       - in: query
 *         name: userId
 *         required: true
 *         schema:
 *           type: string
 *         description: ID của user cần lấy tasks
 *         example: "123"
 *     responses:
 *       200:
 *         description: Danh sách task được trả về thành công
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 status:
 *                   type: string
 *                   example: success
 *                 tasks:
 *                   type: array
 *                   items:
 *                     type: object
 *                     properties:
 *                       taskId:
 *                         type: string
 *                         example: "15"
 *                       title:
 *                         type: string
 *                         example: "Họp nhóm dự án"
 *                       remindTime:
 *                         type: string
 *                         format: date-time
 *                         example: "2025-10-11T14:30:00"
 *                       status:
 *                         type: string
 *                         example: "pending"
 *       400:
 *         description: Thiếu userId hoặc dữ liệu không hợp lệ
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 errors:
 *                   type: array
 *                   items:
 *                     type: object
 *                     properties:
 *                       msg:
 *                         type: string
 *       500:
 *         description: Lỗi server
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 status:
 *                   type: string
 *                   example: error
 *                 message:
 *                   type: string
 */
router.get(
  "/",
  verifyToken,
  [query("userId").notEmpty().withMessage("User ID is required")],
  getTasks
);

/**
 * @swagger
 * /api/tasks/complete:
 *   put:
 *     summary: Đánh dấu nhiệm vụ đã hoàn thành
 *     description: Cập nhật trạng thái của task
 *     tags: [Tasks]
 *     security:
 *       - bearerAuth: []
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - userId
 *               - taskId
 *               - status
 *             properties:
 *               userId:
 *                 type: string
 *                 example: "U001"
 *               taskId:
 *                 type: string
 *                 example: "T001"
 *               status:
 *                 type: string
 *                 enum: [pending, in_progress, done, cancelled]
 *                 example: "done"
 *     responses:
 *       200:
 *         description: Task được cập nhật thành công
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: "Task updated successfully"
 *                 task:
 *                   type: object
 *                   properties:
 *                     taskId:
 *                       type: string
 *                       example: "T001"
 *                     status:
 *                       type: string
 *                       example: "done"
 *       400:
 *         description: Dữ liệu không hợp lệ hoặc task không tồn tại
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 error:
 *                   type: string
 *       403:
 *         description: Không có quyền cập nhật task này
 *       500:
 *         description: Lỗi server
 */
router.put(
  "/complete",
  verifyToken,
  [
    body("userId").notEmpty().withMessage("userId is required"),
    body("taskId").notEmpty().withMessage("taskId is required"),
    body("status")
      .notEmpty()
      .withMessage("status is required")
      .isIn(["pending", "in_progress", "done", "cancelled"])
      .withMessage("Invalid status value"),
  ],
  completeTask
);

/**
 * @swagger
 * /api/tasks/update:
 *   put:
 *     summary: Cập nhật thông tin task
 *     tags: [Tasks]
 *     security:
 *       - bearerAuth: []
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required: [userId, taskId]
 *             properties:
 *               userId: { type: string }
 *               taskId: { type: string }
 *               description: { type: string }
 *               priority: { type: string }
 *               assignee: { type: string }
 *     responses:
 *       200: { description: Success }
 */
router.put(
  "/update",
  verifyToken,
  [
    body("userId").notEmpty().withMessage("userId is required"),
    body("taskId").notEmpty().withMessage("taskId is required"),
  ],
  updateTask
);

/**
 * @swagger
 * /api/tasks/reminders:
 *   post:
 *     summary: Gửi nhắc nhở cho task
 *     tags: [Tasks]
 *     security:
 *       - bearerAuth: []
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required: [userId, taskIds]
 *             properties:
 *               userId: { type: string }
 *               taskIds: 
 *                 type: array
 *                 items: { type: string }
 *     responses:
 *       200: { description: Success }
 */
router.post(
  "/reminders",
  verifyToken,
  [
    body("userId").notEmpty().withMessage("userId is required"),
    body("taskIds").isArray().withMessage("taskIds must be an array"),
  ],
  sendReminders
);

export default router;

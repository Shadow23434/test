import {
  createOrUpdatePlatformConnection,
  findPlatformConnection,
  findAllPlatformConnections,
  deletePlatformConnection,
} from "../models/platform.model.js";
import {
  getClickUpAuthUrl,
  exchangeCodeForToken,
  getTeams,
  fetchAndMapTasks,
} from "../services/clickup.service.js";
import pool from "../config/db.js";
import crypto from "crypto";

/**
 * Khởi tạo OAuth flow cho platform
 * POST /api/platform/connect
 * Body: { platform: 'clickup', clientId: 'xxx', clientSecret: 'xxx' }
 */
export const initiateOAuth = async (req, res) => {
  try {
    const { platform, clientId, clientSecret } = req.body;
    const userId = req.user.id;

    if (!platform) {
      return res.status(400).json({
        status: "error",
        message: "Vui lòng chọn platform để kết nối",
      });
    }

    if (!clientId || !clientSecret) {
      return res.status(400).json({
        status: "error",
        message: "Vui lòng nhập Client ID và Client Secret",
      });
    }

    // Xử lý theo từng platform
    if (platform === "clickup") {
      const redirectUri = process.env.CLICKUP_REDIRECT_URI || "http://localhost:5000/api/platform/callback";

      // Lưu client credentials vào database trước khi redirect
      await createOrUpdatePlatformConnection(userId, platform, {
        clientId,
        clientSecret,
        accessToken: "temp", // Tạm thời, sẽ update sau khi có token thật
      });

      // Tạo state chứa userId để lấy lại sau callback
      const state = JSON.stringify({ userId, platform });
      const authUrl = getClickUpAuthUrl(clientId, redirectUri) + `&state=${encodeURIComponent(state)}`;

      return res.status(200).json({
        status: "success",
        authUrl,
        platform: "clickup",
      });
    }

    // Thêm các platform khác ở đây
    return res.status(400).json({
      status: "error",
      message: `Platform '${platform}' chưa được hỗ trợ`,
    });
  } catch (error) {
    console.error("❌ initiateOAuth error:", error);
    return res.status(500).json({
      status: "error",
      message: "Lỗi khi khởi tạo OAuth",
      error: error.message,
    });
  }
};

/**
 * Xử lý OAuth callback
 * GET /api/platform/callback?code=xxx&state={userId,platform}
 */
export const handleOAuthCallback = async (req, res) => {
  try {
    const { code, state } = req.query;
    const frontendUrl = process.env.FRONTEND_URL || "http://localhost:8080";

    if (!code) {
      return res.redirect(
        `${frontendUrl}/tasks?connection=error&message=missing_code`
      );
    }

    if (!state) {
      return res.redirect(
        `${frontendUrl}/tasks?connection=error&message=missing_state`
      );
    }

    // Parse state để lấy userId và platform
    const { userId, platform } = JSON.parse(decodeURIComponent(state));

    if (platform === "clickup") {
      // Lấy client credentials từ database
      const connection = await findPlatformConnection(userId, platform);

      if (!connection || !connection.client_id || !connection.client_secret) {
        return res.redirect(
          `${frontendUrl}/tasks?connection=error&message=missing_credentials`
        );
      }

      const clientId = connection.client_id;
      const clientSecret = connection.client_secret;

      // Đổi code lấy access token
      const tokenData = await exchangeCodeForToken(code, clientId, clientSecret);
      const accessToken = tokenData.access_token;

      // Lấy thông tin teams/workspace
      const teams = await getTeams(accessToken);

      if (teams.length === 0) {
        return res.redirect(
          `${frontendUrl}/tasks?connection=error&message=no_teams`
        );
      }

      // Lấy team đầu tiên (theo yêu cầu chỉ 1 workspace)
      const team = teams[0];

      // Cập nhật connection với access token thật
      await createOrUpdatePlatformConnection(userId, "clickup", {
        clientId,
        clientSecret,
        accessToken,
        workspaceId: team.id,
        workspaceName: team.name,
        metadata: {
          team_id: team.id,
          team_name: team.name,
          color: team.color,
          avatar: team.avatar,
        },
      });

      // Redirect về frontend với thông báo thành công
      return res.redirect(
        `${frontendUrl}/tasks?connection=success&platform=clickup&workspace=${encodeURIComponent(team.name)}`
      );
    }

    return res.redirect(
      `${frontendUrl}/tasks?connection=error&message=unsupported_platform`
    );
  } catch (error) {
    console.error("❌ handleOAuthCallback error:", error);
    const frontendUrl = process.env.FRONTEND_URL || "http://localhost:8080";
    return res.redirect(
      `${frontendUrl}/tasks?connection=error&message=${encodeURIComponent(error.message)}`
    );
  }
};

/**
 * Kiểm tra trạng thái kết nối
 * GET /api/platform/status?platform=clickup
 */
export const getConnectionStatus = async (req, res) => {
  try {
    const { platform } = req.query;
    const userId = req.user.id;

    if (!platform) {
      return res.status(400).json({
        status: "error",
        message: "Vui lòng chỉ định platform",
      });
    }

    const connection = await findPlatformConnection(userId, platform);

    if (!connection) {
      return res.status(200).json({
        status: "success",
        connected: false,
        platform,
      });
    }

    return res.status(200).json({
      status: "success",
      connected: true,
      platform,
      workspace: {
        id: connection.workspace_id,
        name: connection.workspace_name,
      },
      connectedAt: connection.created_at,
    });
  } catch (error) {
    console.error("❌ getConnectionStatus error:", error);
    return res.status(500).json({
      status: "error",
      message: "Lỗi khi kiểm tra trạng thái kết nối",
    });
  }
};

/**
 * Đồng bộ tasks từ platform về database
 * POST /api/platform/sync
 * Body: { platform: 'clickup' }
 */
export const syncTasks = async (req, res) => {
  try {
    const { platform } = req.body;
    const userId = req.user.id;

    if (!platform) {
      return res.status(400).json({
        status: "error",
        message: "Vui lòng chỉ định platform",
      });
    }

    // Tìm connection
    const connection = await findPlatformConnection(userId, platform);

    if (!connection) {
      return res.status(404).json({
        status: "error",
        message: `Chưa kết nối với ${platform}. Vui lòng kết nối trước.`,
      });
    }

    if (platform === "clickup") {
      // Lấy tasks từ ClickUp
      const tasks = await fetchAndMapTasks(
        connection.access_token,
        connection.workspace_id,
        userId
      );

      // Insert/update tasks vào database
      let syncedCount = 0;
      let errorCount = 0;

      for (const task of tasks) {
        try {
          // Validate dữ liệu trước khi insert
          if (!task.task_id_platfrom || !task.user_id || !task.description) {
            console.error("❌ Task thiếu thông tin bắt buộc:", task);
            errorCount++;
            continue;
          }

          // Sanitize và validate dữ liệu
          // Để tránh lỗi UUID, luôn set assignee = null nếu có giá trị
          // (Có thể database có constraint hoặc trigger yêu cầu UUID cho các field này)
          let assignee = null; // Luôn null để tránh lỗi UUID

          // Validate user_id phải là UUID format hoặc VARCHAR hợp lệ
          if (!task.user_id || typeof task.user_id !== "string") {
            console.error("❌ Invalid user_id:", task.user_id);
            errorCount++;
            continue;
          }

          // Kiểm tra xem task đã tồn tại chưa dựa vào task_id_platfrom
          const existingTask = await pool.query(
            `SELECT task_id FROM tasks WHERE task_id_platfrom = $1 AND user_id = $2`,
            [task.task_id_platfrom, task.user_id]
          );

          if (existingTask.rows.length > 0) {
            // UPDATE task đã tồn tại
            await pool.query(
              `UPDATE tasks 
               SET description = $1, priority = $2, assignee = $3, updated_at = $4
               WHERE task_id_platfrom = $5 AND user_id = $6`,
              [
                task.description || "",
                task.priority || "medium",
                assignee,
                task.updated_at || new Date(),
                task.task_id_platfrom,
                task.user_id,
              ]
            );
          } else {
            // INSERT task mới (task_id sẽ auto-generate UUID)
            // Chỉ insert các fields không phải UUID, task_id sẽ tự động generate
            await pool.query(
              `INSERT INTO tasks (task_id_platfrom, user_id, description, priority, assignee, created_at, updated_at)
               VALUES ($1, $2, $3, $4, $5, $6, $7)`,
              [
                task.task_id_platfrom,
                task.user_id,
                task.description || "",
                task.priority || "medium",
                assignee,  // NULL hoặc string hợp lệ
                task.created_at || new Date(),
                task.updated_at || new Date(),
              ]
            );
          }
          syncedCount++;
        } catch (insertError) {
          console.error("❌ Error inserting task:", insertError.message);
          console.error("❌ Error code:", insertError.code);
          console.error("❌ Task data:", JSON.stringify(task, null, 2));
          console.error("❌ Sanitized values:", {
            assignee: null, // assignee variable might not be accessible if error happened before declaration, so hardcode null or use safe access if we moved it out. 
            // Actually, I'll move 'let assignee = null' inside the try block but ensure it's initialized. 
            // Wait, if I move it outside 'try', it resets for each loop iteration? Yes if inside 'for'.
            // But to be safe in catch, I should declare it before try.
          });

          // Nếu lỗi là UUID, thử insert với assignee = null
          if (insertError.message.includes("uuid")) {
            console.log("🔄 Retrying with assignee = null...");
            try {
              await pool.query(
                `INSERT INTO tasks (task_id_platfrom, user_id, description, priority, assignee, created_at, updated_at)
                 VALUES ($1, $2, $3, $4, NULL, $5, $6)`,
                [
                  task.task_id_platfrom,
                  task.user_id,
                  task.description || "",
                  task.priority || "medium",
                  task.created_at || new Date(),
                  task.updated_at || new Date(),
                ]
              );
              syncedCount++;
              console.log("✅ Retry successful with assignee = null");
            } catch (retryError) {
              console.error("❌ Retry also failed:", retryError.message);
              errorCount++;
            }
          } else {
            errorCount++;
          }
        }
      }

      return res.status(200).json({
        status: "success",
        message: `Đã đồng bộ ${syncedCount} tasks từ ClickUp`,
        synced: syncedCount,
        errors: errorCount,
        tasks: tasks,
      });
    }

    return res.status(400).json({
      status: "error",
      message: `Platform '${platform}' chưa được hỗ trợ`,
    });
  } catch (error) {
    console.error("❌ syncTasks error:", error);
    return res.status(500).json({
      status: "error",
      message: "Lỗi khi đồng bộ tasks",
      error: error.message,
    });
  }
};

/**
 * Hủy kết nối với platform
 * POST /api/platform/unlink
 * Body: { platform: 'clickup' }
 */
export const unlinkPlatform = async (req, res) => {
  try {
    const { platform } = req.body;
    const userId = req.user.id;

    if (!platform) {
      return res.status(400).json({
        status: "error",
        message: "Vui lòng chỉ định platform",
      });
    }

    const connection = await findPlatformConnection(userId, platform);

    if (!connection) {
      return res.status(404).json({
        status: "error",
        message: `Chưa kết nối với ${platform}`,
      });
    }

    await deletePlatformConnection(userId, platform);

    return res.status(200).json({
      status: "success",
      message: `Đã hủy kết nối với ${platform}`,
    });
  } catch (error) {
    console.error("❌ unlinkPlatform error:", error);
    return res.status(500).json({
      status: "error",
      message: "Lỗi khi hủy kết nối",
    });
  }
};

/**
 * Lấy danh sách tất cả platform đã kết nối
 * GET /api/platform/list
 */
export const listConnections = async (req, res) => {
  try {
    const userId = req.user.id;

    const connections = await findAllPlatformConnections(userId);

    return res.status(200).json({
      status: "success",
      connections: connections.map((conn) => ({
        platform: conn.platform_type,
        workspace: {
          id: conn.workspace_id,
          name: conn.workspace_name,
        },
        connectedAt: conn.created_at,
      })),
    });
  } catch (error) {
    console.error("❌ listConnections error:", error);
    return res.status(500).json({
      status: "error",
      message: "Lỗi khi lấy danh sách kết nối",
    });
  }
};


import express from "express";
import {
  initiateOAuth,
  handleOAuthCallback,
  getConnectionStatus,
  syncTasks,
  unlinkPlatform,
  listConnections,
} from "../controllers/platform.controller.js";
import { verifyToken } from "../middleware/auth.middleware.js";

const router = express.Router();

/**
 * POST /api/platform/connect
 * Khởi tạo OAuth flow cho platform
 * Body: { platform: 'clickup' }
 * Protected: Yêu cầu authentication
 */
router.post("/connect", verifyToken, initiateOAuth);

/**
 * GET /api/platform/callback
 * Xử lý OAuth callback từ platform
 * Query: ?code=xxx
 * Public: Không cần authentication (sẽ tạo session sau khi verify)
 */
router.get("/callback", handleOAuthCallback);

/**
 * GET /api/platform/status
 * Kiểm tra trạng thái kết nối với platform
 * Query: ?platform=clickup
 * Protected: Yêu cầu authentication
 */
router.get("/status", verifyToken, getConnectionStatus);

/**
 * POST /api/platform/sync
 * Đồng bộ tasks từ platform về database
 * Body: { platform: 'clickup' }
 * Protected: Yêu cầu authentication
 */
router.post("/sync", verifyToken, syncTasks);

/**
 * POST /api/platform/unlink
 * Hủy kết nối với platform
 * Body: { platform: 'clickup' }
 * Protected: Yêu cầu authentication
 */
router.post("/unlink", verifyToken, unlinkPlatform);

/**
 * GET /api/platform/list
 * Lấy danh sách tất cả platform đã kết nối
 * Protected: Yêu cầu authentication
 */
router.get("/list", verifyToken, listConnections);

export default router;


import express from "express";
import { verifyToken } from "../middleware/auth.middleware.js";
import {
  getAuthUrl,
  handleCallback,

  saveEmails,
  listEmails,
  updateSeenStatus,
  fetchFullEmails,
} from "../controllers/gmail.controller.js";

const router = express.Router();

/**
 * @swagger
 * tags:
 *   name: Gmail
 *   description: Quản lý tích hợp Gmail
 */

/**
 * @swagger
 * /api/gmail/auth-url:
 *   get:
 *     summary: Lấy URL xác thực Gmail
 *     description: Tạo URL để user có thể xác thực với Gmail OAuth2
 *     tags: [Gmail]
 *     security:
 *       - bearerAuth: []
 *     parameters:
 *       - in: query
 *         name: userId
 *         required: true
 *         schema:
 *           type: string
 *         description: ID của user cần kết nối Gmail
 *         example: "U001"
 *     responses:
 *       200:
 *         description: URL xác thực được tạo thành công
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 authUrl:
 *                   type: string
 *                   example: "https://accounts.google.com/o/oauth2/auth?client_id=..."
 *                 state:
 *                   type: string
 *                   example: "RANDOM_STATE_U001"
 *       400:
 *         description: Thiếu userId
 *       500:
 *         description: Lỗi server
 */
router.get("/auth-url", getAuthUrl);

/**
 * @swagger
 * /api/gmail/callback:
 *   post:
 *     summary: Xử lý callback từ Gmail OAuth2
 *     description: Nhận và xử lý authorization code từ Gmail sau khi user xác thực
 *     tags: [Gmail]
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - authorizationCode
 *               - state
 *               - userId
 *             properties:
 *               authorizationCode:
 *                 type: string
 *                 example: "4/P7q7W91a-oMsCeLvIaQm6bTrgtp7"
 *               state:
 *                 type: string
 *                 example: "RANDOM_STATE_U001"
 *               userId:
 *                 type: string
 *                 example: "U001"
 *     responses:
 *       200:
 *         description: Gmail được kết nối thành công
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: "Gmail connected successfully"
 *                 email:
 *                   type: string
 *                   example: "user@gmail.com"
 *                 scopes:
 *                   type: array
 *                   items:
 *                     type: string
 *                   example: ["https://www.googleapis.com/auth/gmail.readonly"]
 *                 tokenExpiry:
 *                   type: string
 *                   format: date-time
 *                   example: "2025-10-27T15:37:00Z"
 *       400:
 *         description: State token không hợp lệ hoặc hết hạn
 *       500:
 *         description: Lỗi server
 */
router.post("/callback", handleCallback);



/**
 * @swagger
 * /api/gmail/save:
 *   post:
 *     summary: Lưu danh sách Gmail vào database
 *     description: Lưu trạng thái và thông tin của các email vào database
 *     tags: [Gmail]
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
 *               - emails
 *             properties:
 *               userId:
 *                 type: string
 *                 example: "U001"
 *               emails:
 *                 type: array
 *                 items:
 *                   type: object
 *                   required:
 *                     - email_id
 *                     - status
 *                   properties:
 *                     email_id:
 *                       type: string
 *                       example: "17c8d123abc"
 *                     status:
 *                       type: string
 *                       enum: [new, important, read, archived]
 *                       example: "new"
 *     responses:
 *       200:
 *         description: Emails được lưu thành công
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: "Lưu danh sách Gmail thành công"
 *                 saved_count:
 *                   type: integer
 *                   example: 2
 *       400:
 *         description: Dữ liệu không hợp lệ
 *       500:
 *         description: Lỗi server
 */
router.post("/save", saveEmails);

/**
 * @swagger
 * /api/gmail/list:
 *   get:
 *     summary: Lấy danh sách emails từ database
 *     description: Lấy danh sách emails đã được lưu trong database của user hiện tại
 *     tags: [Gmail]
 *     security:
 *       - bearerAuth: []
 *     responses:
 *       200:
 *         description: Danh sách email được lấy thành công
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 status:
 *                   type: string
 *                   example: "success"
 *                 data:
 *                   type: array
 *                   items:
 *                     type: object
 *                     properties:
 *                       id:
 *                         type: string
 *                         example: "uuid-123"
 *                       email_id:
 *                         type: string
 *                         example: "17c8d123abc"
 *                       user_id:
 *                         type: string
 *                         example: "U001"
 *                       description:
 *                         type: string
 *                         example: "Customer inquiry about product features"
 *                       is_seen:
 *                         type: boolean
 *                         example: false
 *                       status:
 *                         type: string
 *                         example: "pending"
 *                       created_at:
 *                         type: string
 *                         format: date-time
 *                         example: "2024-01-15T10:30:00Z"
 *                       updated_at:
 *                         type: string
 *                         format: date-time
 *                         example: "2024-01-15T10:30:00Z"
 *       401:
 *         description: Unauthorized
 *       500:
 *         description: Lỗi server
 */
router.get("/list", verifyToken, listEmails);

/**
 * @swagger
 * /api/gmail/update-seen:
 *   patch:
 *     summary: Cập nhật trạng thái is_seen của email
 *     description: Đánh dấu email là đã đọc hoặc chưa đọc
 *     tags: [Gmail]
 *     security:
 *       - bearerAuth: []
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - emailId
 *               - isSeen
 *             properties:
 *               emailId:
 *                 type: string
 *                 example: "uuid-123"
 *               isSeen:
 *                 type: boolean
 *                 example: true
 *     responses:
 *       200:
 *         description: Cập nhật thành công
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 status:
 *                   type: string
 *                   example: "success"
 *                 message:
 *                   type: string
 *                   example: "Email updated successfully"
 *       400:
 *         description: Dữ liệu không hợp lệ
 *       401:
 *         description: Unauthorized
 *       404:
 *         description: Email không tồn tại
 *       500:
 *         description: Lỗi server
 */
router.patch("/update-seen", verifyToken, updateSeenStatus);

/**
 * @swagger
 * /api/gmail/fetch-full:
 *   post:
 *     summary: Lấy danh sách 10 email Gmail với nội dung đầy đủ và lưu vào database
 *     description: Lấy danh sách 10 email gần đây từ Gmail của user kèm theo nội dung đầy đủ của từng email. Tự động lưu tất cả email vào bảng emails trong database. Access token lấy từ bảng google_tokens
 *     tags: [Gmail]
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
 *             properties:
 *               userId:
 *                 type: string
 *                 example: "U001"
 *     responses:
 *       200:
 *         description: Danh sách email được lấy và lưu thành công
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 emails:
 *                   type: array
 *                   items:
 *                     type: object
 *                     properties:
 *                       email_id:
 *                         type: string
 *                         example: "17c8d123abc"
 *                       subject:
 *                         type: string
 *                         example: "Xác nhận đơn hàng #1234"
 *                       from:
 *                         type: string
 *                         example: "Shop ABC <support@shopabc.com>"
 *                       to:
 *                         type: string
 *                         example: "user@gmail.com"
 *                       date:
 *                         type: string
 *                         format: date-time
 *                         example: "2025-10-13T03:25:00Z"
 *                       snippet:
 *                         type: string
 *                         example: "Cảm ơn bạn đã đặt hàng tại Shop ABC..."
 *                       body:
 *                         type: string
 *                         example: "Nội dung đầy đủ của email..."
 *                       body_html:
 *                         type: string
 *                         example: "<html>...</html>"
 *                 saved_count:
 *                   type: integer
 *                   example: 10
 *                   description: Số lượng email đã được lưu thành công vào database
 *                 saved_emails:
 *                   type: array
 *                   items:
 *                     type: object
 *                     properties:
 *                       email_id:
 *                         type: string
 *                       id:
 *                         type: string
 *                         description: ID của email trong bảng emails
 *                       saved:
 *                         type: string
 *                         enum: [created, updated, error]
 *                         description: Trạng thái lưu (created = mới tạo, updated = đã cập nhật, error = lỗi)
 *       400:
 *         description: User chưa kết nối Gmail hoặc thiếu userId
 *       401:
 *         description: Token Gmail hết hạn
 *       500:
 *         description: Lỗi server
 */
router.post("/fetch-full", fetchFullEmails);

export default router;

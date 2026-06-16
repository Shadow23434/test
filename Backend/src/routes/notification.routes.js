import express from "express";
import { body } from "express-validator";
import { sendNotification } from "../controllers/notification.controller.js";

const router = express.Router();

/**
 * @swagger
 * /api/notifications/send:
 *   post:
 *     summary: Gửi thông báo nhắc nhở
 *     tags: [Notifications]
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - taskId
 *               - userId
 *               - message
 *             properties:
 *               taskId:
 *                 type: string
 *                 example: "15"
 *               userId:
 *                 type: string
 *                 example: "123"
 *               message:
 *                 type: string
 *                 example: "Đến giờ thực hiện: Họp nhóm dự án"
 *     responses:
 *       200:
 *         description: Thông báo đã được gửi thành công
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 status:
 *                   type: string
 *                   example: success
 *                 message:
 *                   type: string
 *                   example: Gửi nhắc nhở thành công
 *                 failedPlatforms:
 *                   type: array
 *                   items:
 *                     type: string
 *                   example: []
 *       400:
 *         description: Dữ liệu không hợp lệ
 *       404:
 *         description: Task không tồn tại
 *       500:
 *         description: Lỗi server
 */
router.post(
  "/send",
  [
    body("taskId").notEmpty().withMessage("Task ID is required"),
    body("userId").notEmpty().withMessage("User ID is required"),
    body("message").notEmpty().withMessage("Message is required"),
  ],
  sendNotification
);

export default router;
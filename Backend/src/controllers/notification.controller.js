import db from "../config/db.js";
import { validationResult } from "express-validator";

export const sendNotification = async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const { taskId, userId, message } = req.body;

    // Kiểm tra task tồn tại và thuộc về user
    const taskCheck = await db.query(
      "SELECT task_id FROM tasks WHERE task_id = $1 AND user_id = $2",
      [taskId, userId]
    );

    if (taskCheck.rows.length === 0) {
      return res.status(404).json({
        status: "error",
        message: "Task không tồn tại hoặc không thuộc về user này",
      });
    }

    // Trong thực tế, tại đây sẽ tích hợp với các dịch vụ gửi thông báo như:
    // - Firebase Cloud Messaging cho mobile
    // - Email service
    // - WebSocket cho web realtime notifications

    res.status(200).json({
      status: "success",
      message: "Gửi nhắc nhở thành công",
      failedPlatforms: [],
    });
  } catch (error) {
    console.error("Error in sendNotification:", error);
    res.status(500).json({
      status: "error",
      message: "Lỗi server khi gửi thông báo",
      failedPlatforms: ["all"],
    });
  }
};


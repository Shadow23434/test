import pool from "../config/db.js";
import { findUserById } from "../models/user.model.js";

// Cache dashboard stats (key: userId, value: { data, timestamp })
const dashboardCache = new Map();
const CACHE_TTL = 5 * 60 * 1000; // 5 phút

export const getDashboardStats = async (req, res) => {
  try {
    const userId = req.user?.id;
    if (!userId) {
      return res.status(401).json({ message: "Unauthorized" });
    }

    // Kiểm tra cache
    const cached = dashboardCache.get(userId);
    if (cached && Date.now() - cached.timestamp < CACHE_TTL) {
      return res.json({
        status: "success",
        data: cached.data,
        cached: true,
      });
    }

    // 1. Lấy thông tin người dùng với timeout
    let userInfo;
    try {
      userInfo = await Promise.race([
        findUserById(userId),
        new Promise((_, reject) =>
          setTimeout(() => reject(new Error("Database timeout")), 5000)
        ),
      ]);
    } catch (dbError) {
      console.error("❌ Database error:", dbError.message);
      // Trả về cached data cũ nếu có, hoặc error
      if (cached) {
        return res.json({
          status: "success",
          data: cached.data,
          cached: true,
          stale: true,
        });
      }
      return res.status(503).json({
        message: "Không thể kết nối database. Vui lòng thử lại sau.",
        error: dbError.message,
      });
    }

    if (!userInfo) {
      return res.status(404).json({ message: "User not found" });
    }

    // Wrap all queries with timeout
    const queryWithTimeout = async (query, params, timeoutMs = 5000) => {
      return Promise.race([
        pool.query(query, params),
        new Promise((_, reject) =>
          setTimeout(
            () => reject(new Error(`Query timeout after ${timeoutMs}ms`)),
            timeoutMs
          )
        ),
      ]);
    };

    // 2. Lấy số lượng email chưa đọc (is_seen = false)
    const unreadEmailsResult = await queryWithTimeout(
      "SELECT COUNT(*) FROM emails WHERE user_id = $1 AND is_seen = false",
      [userId]
    );
    const unreadEmails = parseInt(unreadEmailsResult.rows[0].count);

    // 3. Lấy số lượng task chưa hoàn thành (priority != 'done')
    const pendingTasksResult = await queryWithTimeout(
      "SELECT COUNT(*) FROM tasks WHERE user_id = $1 AND priority != $2",
      [userId, "done"]
    );
    const pendingTasks = parseInt(pendingTasksResult.rows[0].count);

    // 4. Lấy số lượng file phân tích của ngày hôm nay
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const tomorrow = new Date(today);
    tomorrow.setDate(tomorrow.getDate() + 1);

    const todayDataReportsResult = await queryWithTimeout(
      "SELECT COUNT(*) FROM data_analyst WHERE user_id = $1 AND created_at >= $2 AND created_at < $3",
      [userId, today, tomorrow]
    );
    const todayDataReports = parseInt(todayDataReportsResult.rows[0].count);

    // 5. Lấy tổng số data reports
    const dataReportsResult = await queryWithTimeout(
      "SELECT COUNT(*) FROM data_analyst WHERE user_id = $1",
      [userId]
    );
    const dataReports = parseInt(dataReportsResult.rows[0].count);

    // 6. Lấy số lượng meetings sắp tới (meeting_date >= now)
    const upcomingMeetingsResult = await queryWithTimeout(
      "SELECT COUNT(*) FROM meetings WHERE user_id = $1 AND meeting_date >= NOW()",
      [userId]
    );
    const upcomingMeetings = parseInt(
      upcomingMeetingsResult.rows[0].count || 0
    );

    // 7. Lấy hoạt động gần đây từ bảng data_analyst (5 records mới nhất)
    const recentActivityResult = await queryWithTimeout(
      `SELECT filename, created_at, status, chart_title 
       FROM data_analyst 
       WHERE user_id = $1 
       ORDER BY created_at DESC 
       LIMIT 5`,
      [userId]
    );

    const formattedActivity = recentActivityResult.rows.map((item) => ({
      action: `Data analyzed: ${item.filename}`,
      time: new Date(item.created_at).toLocaleString("vi-VN"),
      type: "data",
      status: item.status,
    }));

    const dashboardData = {
      userInfo: {
        id: userInfo.id,
        gmail: userInfo.gmail,
        name: userInfo.name,
        phone_number: userInfo.phone_number,
        date_of_birth: userInfo.date_of_birth,
      },
      unreadEmails,
      pendingTasks,
      dataReports,
      todayDataReports,
      upcomingMeetings,
      recentActivity: formattedActivity,
    };

    // Lưu vào cache
    dashboardCache.set(userId, {
      data: dashboardData,
      timestamp: Date.now(),
    });

    res.json({
      status: "success",
      data: dashboardData,
      cached: false,
    });
  } catch (err) {
    console.error("❌ Lỗi getDashboardStats:", err);
    res.status(500).json({
      message: "Lỗi khi lấy thống kê dashboard",
      error: err.message,
    });
  }
};

// Hàm xóa cache khi có thay đổi dữ liệu
export const invalidateDashboardCache = (userId) => {
  if (dashboardCache.has(userId)) {
    dashboardCache.delete(userId);
  }
};

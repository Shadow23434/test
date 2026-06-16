import jwt from "jsonwebtoken";

export const verifyToken = async (req, res, next) => {
  // 🔹 Hỗ trợ cả cookie (Web) và Authorization header (Mobile)
  const token =
    req.cookies.accessToken ||
    req.headers.authorization?.replace("Bearer ", "");
  const refreshToken =
    req.cookies.refreshToken || req.headers["x-refresh-token"];

  if (!token) {
    return res.status(401).json({ message: "Chưa đăng nhập." });
  }

  try {
    // ✅ Xác thực accessToken
    const decoded = jwt.verify(token, process.env.JWT_SECRET);
    req.user = decoded;
    return next();
  } catch (err) {
    // ⚠️ Nếu accessToken hết hạn
    if (err.name === "TokenExpiredError") {
      if (!refreshToken)
        return res.status(403).json({ message: "Phiên đăng nhập đã hết hạn." });

      try {
        // ✅ Xác thực refreshToken
        const decodedRefresh = jwt.verify(refreshToken, process.env.JWT_SECRET);

        const userId = decodedRefresh.id;

        // 🔁 Tạo lại accessToken mới
        const newAccessToken = jwt.sign(
          { id: userId },
          process.env.JWT_SECRET,
          { expiresIn: "15m" }
        );
        res.cookie("accessToken", newAccessToken, {
          httpOnly: true,
          secure: false, // true nếu dùng HTTPS
          sameSite: "lax",
          maxAge: 15 * 60 * 1000,
        });

        req.user = { id: userId };
        console.log("🔁 AccessToken mới đã được refresh");
        return next();
      } catch (refreshErr) {
        console.error("❌ Refresh token không hợp lệ:", refreshErr.message);
        return res
          .status(403)
          .json({ message: "Refresh token không hợp lệ. Đăng nhập lại." });
      }
    }

    // ❌ Trường hợp token sai hoàn toàn
    return res.status(403).json({ message: "Token không hợp lệ." });
  }
};

import {
  findUserByGmail,
  findUserByPhone,
  createUser,
  updateUserById,
  findUserById,
  updateUserPasswordById,
  updateUserEmail,
} from "../models/user.model.js";
import {
  createToken,
  findTokenByUserId,
  updateToken,
  deleteTokenByUserId,
  findTokenByClientCredentials,
} from "../models/tokenModel.js";
import { hashPassword, comparePassword } from "../utils/hash.js";
import {
  generateToken,
  generateRefreshToken,
  verifyRefreshToken,
} from "../utils/jwt.js";
import nodemailer from "nodemailer";
import crypto from "crypto";
import { google } from "googleapis";

export const register = async (req, res) => {
  try {
    console.log("📝 Register request body:", req.body);
    const { gmail, password, fullName, phone, date } = req.body;
    if (!gmail || !password || !fullName)
      return res.status(400).json({
        status: "error",
        message: "Vui lòng nhập đầy đủ gmail, mật khẩu và họ tên.",
      });
    const existingUser = await findUserByGmail(gmail);
    if (existingUser)
      return res
        .status(400)
        .json({ status: "error", message: "Gmail đã tồn tại." });
    const existingUserByPhone = await findUserByPhone(phone);
    if (existingUserByPhone)
      return res
        .status(400)
        .json({ status: "error", message: "Số điện thoại đã tồn tại." });
    if (password.length < 8) {
      return res.status(400).json({
        status: "error",
        message: "Mật khẩu mới phải có ít nhất 6 ký tự.",
      });
    }

    const hashedPassword = await hashPassword(password);
    const newUser = await createUser(
      gmail,
      hashedPassword,
      fullName,
      phone,
      date
    );

    return res.status(201).json({
      status: "success",
      message: "User registered successfully",
      data: {
        userId: newUser.id,
        gmail: newUser.gmail,
        fullName: newUser.name,
        phone: newUser.phone_number,
        date: newUser.date_of_birth,
        createdAt: newUser.created_at,
      },
    });
  } catch (err) {
    console.error("❌ Register error:", err);
    res
      .status(500)
      .json({ status: "error", message: "Lỗi máy chủ", error: err.message });
  }
};

export const login = async (req, res) => {
  try {
    const { gmail, password } = req.body;
    console.log(gmail, password);

    if (!gmail || !password)
      return res
        .status(400)
        .json({ message: "Vui lòng nhập đầy đủ thông tin." });

    const user = await findUserByGmail(gmail);
    if (!user)
      return res.status(400).json({ message: "Tài khoản không tồn tại." });

    const isMatch = await comparePassword(password, user.password);
    if (!isMatch) return res.status(400).json({ message: "Sai mật khẩu." });

    const accessToken = generateToken(user);
    const refreshToken = generateRefreshToken(user);

    res.cookie("accessToken", accessToken, {
      httpOnly: true,
      secure: false, // ⚠️ để test local, dùng true khi chạy HTTPS
      sameSite: "lax",
      maxAge: 15 * 60 * 1000, // 15 phút
    });

    res.cookie("refreshToken", refreshToken, {
      httpOnly: true,
      secure: false,
      sameSite: "lax",
      maxAge: 7 * 24 * 60 * 60 * 1000, // 7 ngày
    });

    // Trả thông tin user và tokens trong data
    return res.status(200).json({
      status: "success",
      message: "Đăng nhập thành công!",
      data: {
        userId: user.id,
        gmail: user.gmail,
        fullName: user.name,
        accessToken: accessToken,
        refreshToken: refreshToken,
      },
    });
  } catch (err) {
    console.error(err);
    res.status(500).json({ message: "Lỗi máy chủ" });
  }
};
export const refreshToken = async (req, res) => {
  try {
    // 1️⃣ Lấy refresh token từ cookie (Web) HOẶC body (Mobile)
    const refreshToken = req.cookies.refreshToken || req.body.refreshToken;

    if (!refreshToken) {
      return res.status(401).json({
        status: "error",
        message: "Không tìm thấy refresh token",
      });
    }

    // 2️⃣ Xác minh refresh token
    const payload = verifyRefreshToken(refreshToken);
    if (!payload) {
      return res.status(403).json({
        status: "error",
        message: "Refresh token không hợp lệ hoặc đã hết hạn",
      });
    }

    // 3️⃣ Sinh access token mới
    const newAccessToken = generateToken({
      id: payload.id,
      email: payload.email,
    });

    // 4️⃣ Ghi đè cookie accessToken cũ (cho Web)
    res.cookie("accessToken", newAccessToken, {
      httpOnly: true,
      secure: false,
      sameSite: "lax",
      maxAge: 15 * 60 * 1000, // 15 phút
    });

    // 5️⃣ Trả về kết quả với tokens trong data (cho Mobile)
    return res.status(200).json({
      status: "success",
      message: "Access token refreshed successfully",
      data: {
        accessToken: newAccessToken,
        refreshToken: refreshToken,
      },
    });
  } catch (err) {
    console.error(err);
    return res.status(500).json({
      status: "error",
      message: "Lỗi máy chủ",
    });
  }
};
export const getProfile = async (req, res) => {
  try {
    const user = await findUserById(req.user.id);
    if (!user) return res.status(404).json({ message: "User not found" });
    res.status(200).json({
      status: "success",
      data: {
        userId: user.id,
        gmail: user.gmail,
        fullName: user.name,
        phone: user.phone_number,
        date: user.date_of_birth,
      },
    });
  } catch (err) {
    res.status(500).json({ message: "Server error" });
  }
};

export const updateProfile = async (req, res) => {
  try {
    const userId = req.user.id;
    const { username, date, phone } = req.body;

    const updatedUser = await updateUserById(userId, {
      username,
      date,
      phone,
    });

    return res.status(200).json({
      status: "success",
      message: "Cập nhật thông tin cá nhân thành công!",
      data: updatedUser,
    });
  } catch (err) {
    console.error(err);
    res.status(500).json({ message: "Server error" });
  }
};
export const changePassword = async (req, res) => {
  try {
    const userId = req.user.id;
    const { oldPassword, newPassword, confirmPassword } = req.body;

    // Kiểm tra dữ liệu đầu vào
    if (!oldPassword || !newPassword || !confirmPassword) {
      return res.status(400).json({
        status: "error",
        message:
          "Vui lòng nhập đầy đủ mật khẩu cũ, mật khẩu mới và xác nhận mật khẩu.",
      });
    }

    if (newPassword !== confirmPassword) {
      return res.status(400).json({
        status: "error",
        message: "Mật khẩu xác nhận không khớp.",
      });
    }

    // Lấy thông tin người dùng từ DB
    const user = await findUserById(userId);
    if (!user) {
      return res.status(404).json({
        status: "error",
        message: "Không tìm thấy người dùng.",
      });
    }

    // Kiểm tra mật khẩu cũ
    const isMatch = await comparePassword(oldPassword, user.password);
    if (!isMatch) {
      return res.status(400).json({
        status: "error",
        message: "Mật khẩu cũ không chính xác.",
      });
    }

    // Kiểm tra độ dài mật khẩu mới
    if (newPassword.length < 8) {
      return res.status(400).json({
        status: "error",
        message: "Mật khẩu mới phải có ít nhất 6 ký tự.",
      });
    }

    // Hash mật khẩu mới
    const hashedPassword = await hashPassword(newPassword);

    // Cập nhật vào DB
    await updateUserPasswordById(userId, {
      password: hashedPassword,
    });
    return res.status(200).json({
      status: "success",
      message: "Đổi mật khẩu thành công!",
    });
  } catch (err) {
    console.error("Lỗi khi đổi mật khẩu:", err);
    return res
      .status(500)
      .json({ message: "Lỗi máy chủ, vui lòng thử lại sau." });
  }
};
export const updateEmail = async (req, res) => {
  try {
    const userId = req.user.id; // Lấy từ middleware verifyToken
    const { newEmail } = req.body;
    if (!newEmail)
      return res.status(400).json({
        status: "error",
        message: "Thiếu email mới trong request body.",
      });

    // Kiểm tra xem email đã tồn tại chưa
    const existed = await findUserById(userId);
    console.log(existed);
    if (existed && existed.gmail === newEmail) {
      return res.status(400).json({
        status: "error",
        message: "Email mới trùng với email hiện tại.",
      });
    }

    // Xóa token Google cũ khi người dùng đổi gmail để buộc Verify OAuth2 lại
    try {
      await deleteTokenByUserId(userId);
    } catch (e) {
      // không chặn luồng nếu xóa thất bại, chỉ log
      console.error("⚠️ Không thể xóa token Google cũ:", e);
    }

    const updatedUser = await updateUserEmail(userId, newEmail);

    return res.status(200).json({
      status: "success",
      message: "Cập nhật email thành công. Vui lòng verify Gmail mới.",
      data: updatedUser,
      nextStep: "/api/auth/verify-email",
    });
  } catch (err) {
    console.error("❌ Lỗi updateEmail:", err);
    return res.status(500).json({
      status: "error",
      message: "Lỗi máy chủ khi cập nhật email.",
      error: err.message,
    });
  }
};
export const verifyEmail = async (req, res) => {
  try {
    console.log(req.body);

    const { client_id, client_secret } = req.body;

    if (!client_id || !client_secret) {
      return res.status(400).json({
        status: "error",
        message: "Thiếu client_id hoặc client_secret trong request body.",
      });
    }

    // 🔎 Kiểm tra xem client_id & client_secret đã tồn tại trong DB chưa
    try {
      const existing = await findTokenByClientCredentials(
        client_id,
        client_secret
      );
      if (existing) {
        return res.status(400).json({
          status: "error",
          message:
            "Cấu hình OAuth2 (client_id/client_secret) đã tồn tại trong hệ thống.",
        });
      }
    } catch (e) {
      console.error("❌ Lỗi khi kiểm tra client credentials:", e);
      // không chặn luồng, nhưng nên thông báo lỗi rõ ràng
      return res
        .status(500)
        .json({ status: "error", message: "Lỗi kiểm tra client credentials" });
    }

    // Tạo OAuth client tạm thời
    const oauth2Client = new google.auth.OAuth2(
      client_id,
      client_secret,
      `${process.env.BACKEND_URL}/api/auth/verify-email/callback` // redirect về API này
    );

    // Quyền mà bạn yêu cầu người dùng cho phép
    const scopes = [
      "https://www.googleapis.com/auth/userinfo.email",
      "https://www.googleapis.com/auth/userinfo.profile",
      "https://www.googleapis.com/auth/gmail.readonly",
      "openid",
    ];

    // Tạo URL đăng nhập Google
    const url = oauth2Client.generateAuthUrl({
      access_type: "offline",
      prompt: "consent",
      scope: scopes,
      state: JSON.stringify({ client_id, client_secret }),
    });

    return res.status(200).json({
      status: "success",
      message: "Tạo link xác thực Gmail thành công!",
      url,
    });
  } catch (err) {
    console.error("Lỗi khi tạo URL verify Gmail:", err);
    res.status(500).json({ message: "Lỗi máy chủ khi tạo URL xác thực." });
  }
};
export const verifyEmailCallback = async (req, res) => {
  try {
    console.log("👉 Google redirect params:", req.query);
    const { code, state } = req.query;

    if (!code || !state) {
      return res.status(400).json({ message: "Thiếu code hoặc state" });
    }

    // Parse state để lấy client_id & client_secret
    const { client_id, client_secret } = JSON.parse(state);

    // Khởi tạo OAuth2 Client
    const oauth2Client = new google.auth.OAuth2(
      client_id,
      client_secret,
      `${process.env.BACKEND_URL}/api/auth/verify-email/callback`
    );

    // Đổi code lấy token
    const { tokens } = await oauth2Client.getToken(code);
    oauth2Client.setCredentials(tokens);

    // Gọi API lấy thông tin người dùng
    const oauth2 = google.oauth2({
      auth: oauth2Client,
      version: "v2",
    });

    const { data } = await oauth2.userinfo.get();
    const { email, name } = data;

    const accessToken = tokens.access_token;
    const refreshToken = tokens.refresh_token || null;
    const expiresAt = tokens.expiry_date ? new Date(tokens.expiry_date) : null;

    console.log("✅ Thông tin user:", data);
    console.log("✅ Token nhận được:", tokens);
    let user = await findUserByGmail(email);
    if (!user) {
      console.log("User not found");
      return res.status(404).json({ message: "User not found" });
    }

    const savedToken = await createToken(
      user.id,
      accessToken,
      refreshToken,
      expiresAt,
      client_id,
      client_secret
    );
    console.log("💾 Token đã được lưu vào DB cho user:", user.id);
    return res.redirect(`${process.env.FRONTEND_URL}/dashboard`);

    // return res.status(200).json({
    //   status: "success",
    //   message: "Xác thực Gmail thành công",
    //   data: {
    //     user: {
    //       id: user.id,
    //       name: user.name,
    //       email: user.gmail,
    //     },
    //     token: {
    //       access_token: savedToken.access_token,
    //       refresh_token: savedToken.refresh_token,
    //       expires_at: savedToken.expires_at,
    //     },
    //   },
    // });
  } catch (err) {
    console.error("❌ Lỗi verifyEmailCallback:", err);
    return res.status(500).json({
      status: "error",
      message: "Lỗi xác thực Gmail",
      error: err.message,
    });
  }
};
export const forgotPassword = async (req, res) => {
  try {
    const { gmail } = req.body;

    const user = await findUserByGmail(gmail);
    if (!user) return res.status(404).json({ message: "Email not found" });

    const newPassword = crypto.randomBytes(6).toString("hex");

    // Mã hóa mật khẩu trước khi lưu
    const hashedPassword = await hashPassword(newPassword);
    await updateUserPasswordById(user.id, { password: hashedPassword }); // Gửi email thông báo
    const transporter = nodemailer.createTransport({
      host: "smtp.gmail.com",
      port: 465,
      secure: true,
      auth: {
        user: process.env.SMTP_USER,
        pass: process.env.SMTP_PASS,
      },
    });

    await transporter.sendMail({
      from: `"Toio Auth" <${process.env.SMTP_USER}>`,
      to: gmail,
      subject: "Your password has been reset",
      html: `<p>Your new temporary password is: <b>${newPassword}</b></p>
             <p>Please log in and change it immediately.</p>`,
    });

    res.status(200).json({ message: "Password reset and email sent" });
  } catch (error) {
    console.error(error);
    res.status(500).json({ message: "Internal Server Error" });
  }
};
export const refreshGoogleToken = async (req, res) => {
  try {
    const userId = req.user.id; // Lấy từ middleware verifyToken

    // 🔹 1. Lấy token hiện tại từ DB
    const tokenData = await findTokenByUserId(userId);
    if (!tokenData)
      return res.status(404).json({ message: "User chưa liên kết Gmail." });

    const refreshToken = tokenData.refresh_token;
    if (!refreshToken)
      return res
        .status(400)
        .json({ message: "Không có refresh_token để làm mới token." });

    // 🔹 2. Khởi tạo OAuth2 client
    const oauth2Client = new google.auth.OAuth2(
      tokenData.client_id,
      tokenData.client_secret,
      `${process.env.BACKEND_URL}/api/auth/verify-email/callback`
    );

    oauth2Client.setCredentials({ refresh_token: refreshToken });

    // 🔹 3. Xin access_token mới từ Google
    const { credentials } = await oauth2Client.refreshAccessToken();
    const newAccessToken = credentials.access_token;
    const newExpiresAt = credentials.expiry_date
      ? new Date(credentials.expiry_date)
      : null;

    // 🔹 4. Cập nhật lại DB bằng hàm createToken có sẵn
    await updateToken(userId, newAccessToken, refreshToken, newExpiresAt);

    console.log("🔁 Access token mới:", newAccessToken);

    // 🔹 5. Trả kết quả về client
    return res.status(200).json({
      status: "success",
      message: "Làm mới access_token thành công",
      data: {
        access_token: newAccessToken,
        expires_at: newExpiresAt,
      },
    });
  } catch (err) {
    console.error("❌ Lỗi refreshGoogleToken:", err);
    return res.status(500).json({
      status: "error",
      message: "Không thể làm mới token Google",
      error: err.message,
    });
  }
};

// ✅ Kiểm tra trạng thái OAuth/Google token của user
export const getGoogleStatus = async (req, res) => {
  try {
    const userId = req.user.id;
    const token = await findTokenByUserId(userId);
    if (!token) {
      return res.status(200).json({
        status: "success",
        data: { verified: false },
      });
    }
    return res.status(200).json({
      status: "success",
      data: {
        verified: true,
        clientIdMasked: token.client_id
          ? `${token.client_id.slice(0, 6)}****${token.client_id.slice(-4)}`
          : null,
        updatedAt: token.updated_at || token.created_at || null,
      },
    });
  } catch (err) {
    console.error("❌ Lỗi getGoogleStatus:", err);
    return res.status(500).json({ status: "error", message: "Lỗi máy chủ" });
  }
};

// ✅ Hủy liên kết Google/OAuth2 để cho phép đổi client_id/secret
export const unlinkGoogle = async (req, res) => {
  try {
    const userId = req.user.id;
    await deleteTokenByUserId(userId);
    return res.status(200).json({
      status: "success",
      message: "Đã hủy liên kết Google. Bạn có thể cấu hình OAuth2 mới.",
    });
  } catch (err) {
    console.error("❌ Lỗi unlinkGoogle:", err);
    return res
      .status(500)
      .json({ status: "error", message: "Không thể hủy liên kết." });
  }
};

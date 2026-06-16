import express from "express";
import {
  register,
  login,
  refreshToken,
  getProfile,
  updateProfile,
  verifyEmail,
  forgotPassword,
  changePassword,
  verifyEmailCallback,
  refreshGoogleToken,
  updateEmail,
  getGoogleStatus,
  unlinkGoogle,
} from "../controllers/auth.controller.js";
import { verifyToken } from "../middleware/auth.middleware.js";

const router = express.Router();
router.post("/register", register);
router.post("/login", login);
router.post("/refresh", refreshToken);
router.get("/profile", verifyToken, getProfile);
router.post("/updateprofile", verifyToken, updateProfile);
router.post("/changepassword", verifyToken, changePassword);
router.post("/forgot-password", forgotPassword);
router.post("/verify-email", verifyEmail);
router.post("/update-email", verifyToken, updateEmail);
router.get("/verify-email/callback", verifyEmailCallback);
router.post("/google/refresh-token", verifyToken, refreshGoogleToken);

// ✅ New routes to manage Google OAuth status
router.get("/google/status", verifyToken, getGoogleStatus);
router.post("/google/unlink", verifyToken, unlinkGoogle);

// ✅ Route chỉ truy cập được nếu có token trong cookie

export default router;

import express from "express";
import { getBotConfig, updateBotConfig, getPlatformUpdates, setZaloWebhook } from "../controllers/botConfig.controller.js";
import { verifyToken } from "../middleware/auth.middleware.js";

const router = express.Router();

router.get("/", verifyToken, getBotConfig);
router.put("/", verifyToken, updateBotConfig);
router.post("/updates", verifyToken, getPlatformUpdates);
router.post("/set-zalo-webhook", verifyToken, setZaloWebhook);

export default router;

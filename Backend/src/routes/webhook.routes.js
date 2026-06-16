import express from "express";
import { handleTelegramWebhook, handleZaloWebhook } from "../controllers/webhook.controller.js";

const router = express.Router();

// Webhook routes (No auth middleware needed as they come from external platforms)
router.post("/webhooks/telegram", handleTelegramWebhook);
router.post("/webhooks/zalo", handleZaloWebhook);

export default router;

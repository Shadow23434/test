import db from "../config/db.js";
import axios from "axios";

// In-memory cache for Zalo webhook messages
// Map: userId -> array of messages with timestamps
const zaloMessageCache = new Map();

// Cleanup old messages every 10 seconds
setInterval(() => {
    const now = Date.now();
    for (const [userId, messages] of zaloMessageCache.entries()) {
        const filtered = messages.filter(m => now - m.timestamp < 60000); // Keep messages < 60s old
        if (filtered.length === 0) {
            zaloMessageCache.delete(userId);
        } else {
            zaloMessageCache.set(userId, filtered);
        }
    }
}, 10000);

// Helper to handle Telegram updates with webhook conflict resolution
const handleTelegramUpdates = async (token) => {
    try {
        // 1. Get current webhook info
        const webhookInfo = await axios.get(`https://api.telegram.org/bot${token}/getWebhookInfo`);
        const currentWebhookUrl = webhookInfo.data.result?.url;

        // 2. Delete webhook and drop pending updates to clear old acknowledged messages
        // 2. Delete webhook but KEEP pending updates so we can read them
        if (currentWebhookUrl) {
            await axios.post(`https://api.telegram.org/bot${token}/deleteWebhook`, {
                drop_pending_updates: false
            });
            // Wait a bit for Telegram to process the webhook deletion and accumulation of pending messages
            await new Promise(resolve => setTimeout(resolve, 1000));
        }

        // 3. Get recent updates (limit to last 10 messages)
        const updates = await axios.get(`https://api.telegram.org/bot${token}/getUpdates`, {
            params: {
                limit: 10,
                timeout: 0,
                allowed_updates: ["message"]
            }
        });

        // 4. Restore webhook if it was set
        if (currentWebhookUrl) {
            await axios.post(`https://api.telegram.org/bot${token}/setWebhook`, {
                url: currentWebhookUrl
            });
        }

        return updates.data;
    } catch (error) {
        console.error("Telegram update error:", error.response?.data || error.message);
        throw error;
    }
};

// Export function to add message to cache (called from webhook)
export const addZaloMessageToCache = (userId, messageData) => {
    const messages = zaloMessageCache.get(userId) || [];
    messages.push({
        ...messageData,
        timestamp: Date.now()
    });
    // Keep only last 10 messages per user
    if (messages.length > 10) {
        messages.shift();
    }
    zaloMessageCache.set(userId, messages);
    console.log(`[Zalo Cache] Added message for user ${userId}, total: ${messages.length}`);
};

export const getPlatformUpdates = async (req, res) => {
    try {
        const { userId, platform } = req.body;

        // Get bot config
        const result = await db.query(
            `SELECT platform_configs FROM bot_config WHERE user_id = $1`,
            [userId]
        );

        const platformConfigs = result.rows[0]?.platform_configs || {};
        let updates = null;

        if (platform === 'telegram') {
            const token = platformConfigs.telegram?.bot_token;
            if (!token) return res.status(400).json({ message: "Telegram token not configured" });
            updates = await handleTelegramUpdates(token);
        } else if (platform === 'zalo') {
            // For Zalo, retrieve from cache instead of API
            const messages = zaloMessageCache.get(userId) || [];
            updates = {
                ok: true,
                result: messages.map(msg => ({
                    message: {
                        from: msg.from,
                        text: msg.text,
                        message_id: msg.message_id
                    },
                    timestamp: msg.timestamp
                }))
            };
            console.log(`[Zalo Cache] Retrieved ${messages.length} messages for user ${userId}`);
        } else {
            return res.status(400).json({ message: "Unsupported platform" });
        }

        res.json({
            status: "success",
            data: updates
        });

    } catch (error) {
        console.error("Error getting updates:", error);
        res.status(500).json({
            status: "error",
            message: error.response?.data?.description || "Failed to get updates"
        });
    }
};

// Get bot config for a user
export const getBotConfig = async (req, res) => {
    try {
        const { userId } = req.query;

        const result = await db.query(
            `SELECT platform_configs FROM bot_config WHERE user_id = $1`,
            [userId]
        );

        if (result.rows.length === 0) {
            return res.json({
                status: "success",
                config: {
                    telegram: { bot_token: "", webhook_secret: "" },
                    zalo: { bot_token: "", webhook_secret: "" },
                },
            });
        }

        res.json({
            status: "success",
            config: result.rows[0].platform_configs || {},
        });
    } catch (error) {
        console.error("Error in getBotConfig:", error);
        res.status(500).json({
            status: "error",
            message: "Internal server error",
        });
    }
};

// Update bot config for a user
export const updateBotConfig = async (req, res) => {
    try {
        const { userId, platformConfigs } = req.body;

        // Auto-append userId to Zalo webhook secret to ensure uniqueness
        if (platformConfigs.zalo) {
            let userSecret = platformConfigs.zalo.webhook_secret || "";

            // Remove existing userId suffix if present (to prevent duplicates on re-save)
            // Format is: {secret}_{userId}, so we split by '_' and check if last part is a UUID
            const parts = userSecret.split('_');
            if (parts.length >= 2) {
                const lastPart = parts[parts.length - 1];
                // Check if last part looks like a UUID (contains hyphens and is long enough)
                if (lastPart.includes('-') && lastPart.length >= 36) {
                    // Remove the userId suffix
                    parts.pop();
                    userSecret = parts.join('_');
                }
            }

            const baseSecret = userSecret.trim() || "auto";
            platformConfigs.zalo.webhook_secret = `${baseSecret}_${userId}`;
            console.log(`[Bot Config] Generated Zalo secret: ${platformConfigs.zalo.webhook_secret}`);
        }

        // Upsert bot config with JSONB
        await db.query(
            `INSERT INTO bot_config (user_id, platform_configs, updated_at)
       VALUES ($1, $2, NOW())
       ON CONFLICT (user_id) 
       DO UPDATE SET 
         platform_configs = $2,
         updated_at = NOW()`,
            [userId, JSON.stringify(platformConfigs)]
        );

        // --- Auto Set Webhooks ---
        // Env BACKEND_URL is like "https://datn.tedux.vn/api"
        const WEBHOOK_BASE_URL = `${process.env.BACKEND_URL}/webhooks`;
        const webhookResults = { telegram: "skipped", zalo: "skipped" };

        // 1. Telegram Webhook
        if (platformConfigs.telegram?.bot_token) {
            try {
                const telegramUrl = `${WEBHOOK_BASE_URL}/telegram`;
                await axios.post(`https://api.telegram.org/bot${platformConfigs.telegram.bot_token}/setWebhook`, {
                    url: telegramUrl,
                    drop_pending_updates: false
                });
                console.log(`[Auto Webhook] Telegram webhook set to: ${telegramUrl}`);
                webhookResults.telegram = "success";
            } catch (err) {
                console.error(`[Auto Webhook] Failed to set Telegram:`, err.response?.data || err.message);
                webhookResults.telegram = "failed";
            }
        }

        // 2. Zalo Webhook
        if (platformConfigs.zalo?.bot_token && platformConfigs.zalo?.webhook_secret) {
            try {
                const zaloUrl = `${WEBHOOK_BASE_URL}/zalo`;
                await axios.post(
                    `https://bot-api.zapps.me/bot${platformConfigs.zalo.bot_token}/setWebhook`,
                    {
                        url: zaloUrl,
                        secret_token: platformConfigs.zalo.webhook_secret
                    },
                    { headers: { "Content-Type": "application/json" } }
                );
                console.log(`[Auto Webhook] Zalo webhook set to: ${zaloUrl}`);
                webhookResults.zalo = "success";
            } catch (err) {
                console.error(`[Auto Webhook] Failed to set Zalo:`, err.response?.data || err.message);
                webhookResults.zalo = "failed";
            }
        }

        res.json({
            status: "success",
            message: "Bot configuration updated and webhooks auto-configured",
            config: platformConfigs,
            webhooks: webhookResults
        });
    } catch (error) {
        console.error("Error in updateBotConfig:", error);
        res.status(500).json({
            status: "error",
            message: "Internal server error",
        });
    }
};

// Set Zalo webhook
export const setZaloWebhook = async (req, res) => {
    try {
        const { userId, webhookUrl } = req.body;

        if (!webhookUrl) {
            return res.status(400).json({
                status: "error",
                message: "Webhook URL is required"
            });
        }

        // Get bot config
        const result = await db.query(
            `SELECT platform_configs FROM bot_config WHERE user_id = $1`,
            [userId]
        );

        if (result.rows.length === 0) {
            return res.status(400).json({
                status: "error",
                message: "Bot config not found. Please save your Zalo bot token first."
            });
        }

        const platformConfigs = result.rows[0].platform_configs || {};
        const zaloToken = platformConfigs.zalo?.bot_token;
        const zaloSecret = platformConfigs.zalo?.webhook_secret;

        if (!zaloToken) {
            return res.status(400).json({
                status: "error",
                message: "Zalo bot token not configured"
            });
        }

        if (!zaloSecret) {
            return res.status(400).json({
                status: "error",
                message: "Zalo webhook secret not configured"
            });
        }

        // Call Zalo API to set webhook
        const response = await axios.post(
            `https://bot-api.zapps.me/bot${zaloToken}/setWebhook`,
            {
                url: webhookUrl,
                secret_token: zaloSecret
            },
            {
                headers: {
                    "Content-Type": "application/json"
                }
            }
        );

        console.log(`[Zalo Webhook] Set webhook for user ${userId}: ${webhookUrl}`);

        res.json({
            status: "success",
            message: "Zalo webhook configured successfully",
            data: response.data
        });

    } catch (error) {
        console.error("Error setting Zalo webhook:", error.response?.data || error.message);
        res.status(500).json({
            status: "error",
            message: error.response?.data?.description || "Failed to set Zalo webhook"
        });
    }
};


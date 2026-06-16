import db from "../config/db.js";

// Handle Telegram Webhook
export const handleTelegramWebhook = async (req, res) => {
    try {
        const { message } = req.body;

        // Check if it's a text message
        if (!message || !message.text) {
            return res.status(200).send("OK");
        }

        const chatId = message.chat.id.toString();
        const text = message.text;
        const messageId = message.message_id.toString();

        // Find employee by platform UID (Telegram)
        const employeeResult = await db.query(
            "SELECT id, user_id FROM employees WHERE uid_platform = $1 AND platform = 1",
            [chatId]
        );

        if (employeeResult.rows.length === 0) {
            console.log(`[Telegram Webhook] Unknown employee for chat_id: ${chatId}`);
            return res.status(200).send("OK");
        }

        const employee = employeeResult.rows[0];

        // Find the last request sent to this employee
        const trackingResult = await db.query(
            "SELECT request_id FROM request_tracking WHERE employee_id = $1",
            [employee.id]
        );

        let requestId = null;
        if (trackingResult.rows.length > 0) {
            requestId = trackingResult.rows[0].request_id;
        }

        // Save response
        await db.query(
            `INSERT INTO responses (request_id, employee_id, user_id, description, platform, message_id, chat_id, created_at, updated_at)
       VALUES ($1, $2, $3, $4, $5, $6, $7, NOW(), NOW())`,
            [
                requestId,
                employee.id,
                employee.user_id,
                text,
                1, // Platform: Telegram
                messageId,
                chatId,
            ]
        );

        console.log(`[Telegram Webhook] Saved response from ${employee.id}: ${text}`);
        res.status(200).send("OK");
    } catch (error) {
        console.error("[Telegram Webhook] Error:", error);
        res.status(500).send("Internal Server Error");
    }
};

// Handle Zalo Webhook
export const handleZaloWebhook = async (req, res) => {
    try {
        const { event_name, message, sender } = req.body;

        // We only care about text messages for now
        if (event_name !== "message.text.received") {
            return res.status(200).json({ message: "Ignored event" });
        }

        const text = message.text;
        const fromId = message.from.id; // This is the user ID (uid_platform)
        const messageId = message.message_id;

        // Get secret token from header
        const secretToken = req.headers["x-bot-api-secret-token"];

        // Extract userId from secret (format: {secret}_{userId})
        let userId = null;
        if (secretToken) {
            const parts = secretToken.split('_');
            if (parts.length >= 2) {
                userId = parts[parts.length - 1]; // Last part is userId
            }
        }

        // Cache message for UID discovery (even if employee not found)
        if (userId) {
            const { addZaloMessageToCache } = await import('./botConfig.controller.js');
            addZaloMessageToCache(userId, {
                from: { id: fromId },
                text: text,
                message_id: messageId
            });
        }

        // Find employee by platform UID (Zalo)
        const employeeResult = await db.query(
            "SELECT id, user_id FROM employees WHERE uid_platform = $1 AND platform = 2",
            [fromId]
        );

        if (employeeResult.rows.length === 0) {
            console.log(`[Zalo Webhook] Unknown employee for sender_id: ${fromId}`);
            return res.status(200).json({ message: "Unknown employee" });
        }

        const employee = employeeResult.rows[0];

        // Validate Secret Token from bot_config
        const botConfigResult = await db.query(
            `SELECT platform_configs FROM bot_config WHERE user_id = $1`,
            [employee.user_id]
        );

        if (botConfigResult.rows.length > 0) {
            const platformConfigs = botConfigResult.rows[0].platform_configs || {};
            const expectedSecret = platformConfigs.zalo?.webhook_secret;
            if (expectedSecret && secretToken !== expectedSecret) {
                console.warn("[Zalo Webhook] Invalid secret token");
                return res.status(403).json({ message: "Unauthorized" });
            }
        }

        // Find the last request sent to this employee
        const trackingResult = await db.query(
            "SELECT request_id FROM request_tracking WHERE employee_id = $1",
            [employee.id]
        );

        let requestId = null;
        if (trackingResult.rows.length > 0) {
            requestId = trackingResult.rows[0].request_id;
        }

        // Save response
        await db.query(
            `INSERT INTO responses (request_id, employee_id, user_id, description, platform, message_id, chat_id, created_at, updated_at)
       VALUES ($1, $2, $3, $4, $5, $6, $7, NOW(), NOW())`,
            [
                requestId,
                employee.id,
                employee.user_id,
                text,
                2, // Platform: Zalo
                messageId,
                fromId,
            ]
        );

        console.log(`[Zalo Webhook] Saved response from ${employee.id}: ${text}`);
        res.status(200).json({ message: "Success" });
    } catch (error) {
        console.error("[Zalo Webhook] Error:", error);
        res.status(500).json({ message: "Internal Server Error" });
    }
};

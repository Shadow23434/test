import { randomUUID } from "crypto";
import { google } from "googleapis";
import db from "../config/db.js";
import OpenAI from "openai";
import { oauth2Client, GMAIL_SCOPES } from "../config/gmail.config.js";
import { invalidateDashboardCache } from "./dashboard.controller.js";

const openai = new OpenAI({
  apiKey: process.env.OPENAI_API_KEY,
});

const analyzeEmailContent = async (subject, snippet, body) => {
  try {
    const prompt = `
      Analyze this email and provide a JSON response with two fields:
      1. 'status': Classify into 'high' (urgent/important), 'medium' (news/updates), or 'low' (spam/promo).
      2. 'description': A very concise summary (max 15 words) of what this email is about.

      Email Subject: ${subject}
      Email Snippet: ${snippet}
      Email Body Preview: ${body.substring(0, 500)}
    `;

    const completion = await openai.chat.completions.create({
      messages: [{ role: "user", content: prompt }],
      model: "gpt-4o-mini",
      response_format: { type: "json_object" },
    });

    const result = JSON.parse(completion.choices[0].message.content);

    return {
      status: ['high', 'medium', 'low'].includes(result.status?.toLowerCase()) ? result.status.toLowerCase() : 'medium',
      description: result.description || subject
    };
  } catch (error) {
    console.error("Error analyzing email with OpenAI:", error);
    return { status: 'medium', description: subject }; // Fallback
  }
};

// Hàm helper để parse nội dung email từ payload
const getEmailBody = (payload) => {
  let body = "";

  if (payload.body && payload.body.data) {
    // Nếu có body.data, decode base64
    body = Buffer.from(payload.body.data, "base64").toString("utf-8");
  } else if (payload.parts) {
    // Nếu có nhiều parts, tìm text/plain hoặc text/html
    for (const part of payload.parts) {
      if (part.mimeType === "text/plain" && part.body && part.body.data) {
        body = Buffer.from(part.body.data, "base64").toString("utf-8");
        break;
      } else if (part.mimeType === "text/html" && part.body && part.body.data) {
        // Nếu không có text/plain, dùng text/html
        if (!body) {
          body = Buffer.from(part.body.data, "base64").toString("utf-8");
        }
      } else if (part.parts) {
        // Đệ quy nếu có nested parts
        const nestedBody = getEmailBody(part);
        if (nestedBody && !body) {
          body = nestedBody;
        }
      }
    }
  }

  return body;
};

export const getAuthUrl = async (req, res) => {
  try {
    const { userId } = req.query;
    if (!userId) {
      return res.status(400).json({ error: "userId is required" });
    }

    const state = `${randomUUID()}_${userId}`;
    await db.query(
      "INSERT INTO oauth_states (state, user_id, created_at) VALUES ($1, $2, NOW())",
      [state, userId]
    );

    const authUrl = oauth2Client.generateAuthUrl({
      access_type: "offline",
      scope: GMAIL_SCOPES,
      state: state,
    });

    res.json({
      authUrl,
      state,
    });
  } catch (error) {
    console.error("Error generating auth URL:", error);
    res.status(500).json({ error: "Internal server error" });
  }
};

export const handleCallback = async (req, res) => {
  try {
    const { authorizationCode, state, userId } = req.body;

    const stateCheck = await db.query(
      "SELECT user_id FROM oauth_states WHERE state = $1 AND user_id = $2 AND created_at > NOW() - INTERVAL '10 minutes'",
      [state, userId]
    );

    if (stateCheck.rows.length === 0) {
      return res.status(400).json({ error: "Invalid or expired state token" });
    }

    const { tokens } = await oauth2Client.getToken(authorizationCode);
    oauth2Client.setCredentials(tokens);

    const gmail = google.gmail({ version: "v1", auth: oauth2Client });
    const profile = await gmail.users.getProfile({ userId: "me" });
    const email = profile.data.emailAddress;

    await db.query(
      `INSERT INTO gmail_tokens (user_id, access_token, refresh_token, expiry_date, email)
       VALUES ($1, $2, $3, $4, $5)
       ON CONFLICT (user_id) DO UPDATE
       SET access_token = $2, refresh_token = $3, expiry_date = $4, email = $5`,
      [
        userId,
        tokens.access_token,
        tokens.refresh_token,
        new Date(tokens.expiry_date),
        email,
      ]
    );

    await db.query("DELETE FROM oauth_states WHERE state = $1", [state]);

    res.json({
      message: "Gmail connected successfully",
      email: email,
      scopes: tokens.scope.split(" "),
      tokenExpiry: new Date(tokens.expiry_date).toISOString(),
    });
  } catch (error) {
    console.error("Error in Gmail callback:", error);
    res.status(500).json({ error: "Internal server error" });
  }
};



export const saveEmails = async (req, res) => {
  try {
    const { userId, emails } = req.body;

    if (!userId || !emails || !Array.isArray(emails)) {
      return res.status(400).json({
        error: "userId và emails (array) là bắt buộc",
      });
    }

    for (const email of emails) {
      if (!email.email_id || !email.status) {
        return res.status(400).json({
          error: "Mỗi email phải có email_id và status",
        });
      }
    }

    const userCheck = await db.query("SELECT id FROM users WHERE id = $1", [
      userId,
    ]);

    if (userCheck.rows.length === 0) {
      return res.status(400).json({
        error: "User không tồn tại",
      });
    }

    const savedEmails = await Promise.all(
      emails.map(async (email) => {
        const existingEmail = await db.query(
          "SELECT id FROM emails WHERE email_id = $1 AND user_id = $2",
          [email.email_id, userId]
        );

        if (existingEmail.rows.length > 0) {
          await db.query(
            `UPDATE emails 
             SET status = $1, updated_at = NOW()
             WHERE email_id = $2 AND user_id = $3`,
            [email.status, email.email_id, userId]
          );
        } else {
          await db.query(
            `INSERT INTO emails (id, email_id, user_id, status, is_seen)
             VALUES ($1, $2, $3, $4, $5)`,
            [randomUUID(), email.email_id, userId, email.status, false]
          );
        }
        return email;
      })
    );

    // Xóa cache dashboard
    invalidateDashboardCache(userId);

    res.json({
      message: "Lưu danh sách Gmail thành công",
      saved_count: savedEmails.length,
    });
  } catch (error) {
    console.error("Error saving emails:", error);
    res.status(500).json({
      error: "Lỗi khi lưu emails vào database",
    });
  }
};

export const listEmails = async (req, res) => {
  try {
    const userId = req.user?.id;
    if (!userId) {
      return res.status(401).json({ error: "Unauthorized" });
    }

    const page = parseInt(req.query.page) || 1;
    const limit = parseInt(req.query.limit) || 10;
    const offset = (page - 1) * limit;
    const status = req.query.status;
    const date = req.query.date;

    let query = `
      SELECT id, email_id, user_id, description, is_seen, status, created_at, updated_at, received_at, sender, subject, link
      FROM emails
      WHERE user_id = $1
    `;
    const params = [userId];
    let paramCount = 1;

    if (status && status !== 'all') {
      paramCount++;
      query += ` AND status = $${paramCount}`;
      params.push(status);
    }

    if (date) {
      paramCount++;
      // Assuming date is YYYY-MM-DD. We check if received_at or created_at matches the date.
      // Casting to date for comparison.
      query += ` AND (DATE(received_at) = $${paramCount} OR DATE(created_at) = $${paramCount})`;
      params.push(date);
    }

    // Count total
    const countQuery = `SELECT COUNT(*) FROM (${query}) as subquery`;
    const countResult = await db.query(countQuery, params);
    const total = parseInt(countResult.rows[0].count);

    // Add pagination
    query += ` ORDER BY received_at DESC NULLS LAST, created_at DESC LIMIT $${paramCount + 1} OFFSET $${paramCount + 2}`;
    params.push(limit, offset);

    const result = await db.query(query, params);

    res.json({
      status: "success",
      data: result.rows,
      pagination: {
        total,
        page,
        limit,
        totalPages: Math.ceil(total / limit)
      }
    });
  } catch (error) {
    console.error("Error fetching emails from database:", error);
    res.status(500).json({ error: "Internal server error" });
  }
};

export const updateSeenStatus = async (req, res) => {
  try {
    const userId = req.user?.id;
    if (!userId) {
      return res.status(401).json({ error: "Unauthorized" });
    }

    const { emailId, isSeen } = req.body;

    if (!emailId || typeof isSeen !== "boolean") {
      return res.status(400).json({
        error: "emailId và isSeen (boolean) là bắt buộc",
      });
    }

    // Kiểm tra email có thuộc về user này không
    const checkResult = await db.query(
      "SELECT id FROM emails WHERE id = $1 AND user_id = $2",
      [emailId, userId]
    );

    if (checkResult.rows.length === 0) {
      return res.status(404).json({ error: "Email không tồn tại" });
    }

    await db.query(
      `UPDATE emails 
       SET is_seen = $1, updated_at = NOW()
       WHERE id = $2 AND user_id = $3`,
      [isSeen, emailId, userId]
    );

    res.json({
      status: "success",
      message: "Email updated successfully",
    });
  } catch (error) {
    console.error("Error updating email seen status:", error);
    res.status(500).json({ error: "Internal server error" });
  }
};

export const fetchFullEmails = async (req, res) => {
  try {
    const { userId } = req.body;

    if (!userId) {
      return res.status(400).json({ error: "userId is required" });
    }

    // Lấy access_token từ bảng google_tokens
    const tokenResult = await db.query(
      "SELECT access_token, refresh_token, expires_at, client_id, client_secret FROM google_tokens WHERE user_id = $1",
      [userId]
    );

    if (tokenResult.rows.length === 0) {
      return res.status(400).json({ error: "User chưa kết nối Gmail" });
    }

    const { access_token, refresh_token, expires_at, client_id, client_secret } = tokenResult.rows[0];

    // Tạo OAuth2 client mới với credentials từ DB
    const localAuthClient = new google.auth.OAuth2(
      client_id,
      client_secret,
      process.env.GMAIL_REDIRECT_URI
    );

    // Set credentials cho OAuth2 client
    localAuthClient.setCredentials({
      access_token,
      refresh_token,
      expiry_date: expires_at ? new Date(expires_at).getTime() : null,
    });

    const gmail = google.gmail({ version: "v1", auth: localAuthClient });

    // Lấy danh sách 30 email
    const response = await gmail.users.messages.list({
      userId: "me",
      maxResults: 30,
      q: "in:inbox",
    });

    if (!response.data.messages || response.data.messages.length === 0) {
      return res.json({
        emails: [],
        saved_count: 0,
        saved_emails: [],
      });
    }

    // Lấy chi tiết đầy đủ của từng email
    const emails = await Promise.all(
      response.data.messages.map(async (message) => {
        try {
          const emailDetail = await gmail.users.messages.get({
            userId: "me",
            id: message.id,
            format: "full", // Lấy nội dung đầy đủ
          });

          const headers = emailDetail.data.payload.headers;
          const subject =
            headers.find((h) => h.name === "Subject")?.value || "No Subject";
          const from = headers.find((h) => h.name === "From")?.value || "";
          const to = headers.find((h) => h.name === "To")?.value || "";
          const date = headers.find((h) => h.name === "Date")?.value || "";

          // Parse nội dung email
          const payload = emailDetail.data.payload;
          let body = "";
          let bodyHtml = "";

          if (payload.parts) {
            // Tìm text/plain và text/html trong các parts
            for (const part of payload.parts) {
              if (part.mimeType === "text/plain" && part.body && part.body.data) {
                body = Buffer.from(part.body.data, "base64").toString("utf-8");
              } else if (
                part.mimeType === "text/html" &&
                part.body &&
                part.body.data
              ) {
                bodyHtml = Buffer.from(part.body.data, "base64").toString("utf-8");
              } else if (part.parts) {
                // Xử lý nested parts
                for (const nestedPart of part.parts) {
                  if (
                    nestedPart.mimeType === "text/plain" &&
                    nestedPart.body &&
                    nestedPart.body.data
                  ) {
                    body = Buffer.from(nestedPart.body.data, "base64").toString(
                      "utf-8"
                    );
                  } else if (
                    nestedPart.mimeType === "text/html" &&
                    nestedPart.body &&
                    nestedPart.body.data
                  ) {
                    bodyHtml = Buffer.from(
                      nestedPart.body.data,
                      "base64"
                    ).toString("utf-8");
                  }
                }
              }
            }
          } else if (payload.body && payload.body.data) {
            // Nếu không có parts, lấy trực tiếp từ body
            if (payload.mimeType === "text/plain") {
              body = Buffer.from(payload.body.data, "base64").toString("utf-8");
            } else if (payload.mimeType === "text/html") {
              bodyHtml = Buffer.from(payload.body.data, "base64").toString("utf-8");
            }
          }

          // Nếu không có body, dùng hàm helper
          if (!body && !bodyHtml) {
            body = getEmailBody(payload);
          }

          // Clean up sender name: "Name <email>" -> "Name"
          let cleanSender = from;
          if (from.includes("<")) {
            cleanSender = from.split("<")[0].trim();
          }
          // If sender is empty after split (e.g. "<email@domain.com>"), use the email part
          if (!cleanSender && from.includes("<")) {
            cleanSender = from.match(/<([^>]+)>/)?.[1] || from;
          }

          const extractedData = {
            email_id: message.id,
            subject: subject.trim(),
            from: cleanSender,
            original_from: from,
            to,
            date: date ? new Date(date).toISOString() : null,
            snippet: emailDetail.data.snippet || "",
            body: body || "",
            body_html: bodyHtml || "",
          };

          return extractedData;
        } catch (error) {
          console.error(`Error fetching email ${message.id}:`, error);
          return {
            email_id: message.id,
            subject: "Error loading email",
            from: "",
            to: "",
            date: null,
            snippet: "",
            body: "",
            body_html: "",
            error: error.message,
          };
        }
      })
    );

    // Refresh token nếu cần
    if (localAuthClient.isTokenExpiring()) {
      try {
        const { credentials } = await localAuthClient.refreshAccessToken();
        await db.query(
          `UPDATE google_tokens 
           SET access_token = $1, refresh_token = $2, expires_at = $3, updated_at = NOW()
           WHERE user_id = $4`,
          [
            credentials.access_token,
            credentials.refresh_token || refresh_token,
            credentials.expiry_date
              ? new Date(credentials.expiry_date)
              : expires_at,
            userId,
          ]
        );
      } catch (refreshError) {
        console.error("Error refreshing token:", refreshError);
      }
    }

    // Lưu tất cả email vào bảng emails
    const savedEmails = [];
    for (const email of emails) {
      try {
        // Kiểm tra xem email đã tồn tại chưa
        const existingEmail = await db.query(
          "SELECT id FROM emails WHERE email_id = $1 AND user_id = $2",
          [email.email_id, userId]
        );

        if (existingEmail.rows.length > 0) {
          // Email đã tồn tại -> Bỏ qua, không làm gì cả
          savedEmails.push({
            ...email,
            id: existingEmail.rows[0].id,
            saved: "skipped",
            status: "existing_skipped"
          });
        } else {
          // Insert email mới
          const emailId = randomUUID();
          const analysis = await analyzeEmailContent(email.subject, email.snippet, email.body);

          await db.query(
            `INSERT INTO emails (id, email_id, user_id, description, is_seen, status, created_at, updated_at, subject, sender, received_at, link)
             VALUES ($1, $2, $3, $4, $5, $6, NOW(), NOW(), $7, $8, $9, $10)`,
            [
              emailId,
              email.email_id,
              userId,
              analysis.description,
              false,
              analysis.status,
              email.subject,
              email.from,
              email.date ? new Date(email.date) : null,
              `https://mail.google.com/mail/u/0/#inbox/${email.email_id}`,
            ]
          );
          savedEmails.push({
            ...email,
            id: emailId,
            saved: "created",
            status: analysis.status,
            description: analysis.description
          });
        }
      } catch (saveError) {
        console.error(`Error saving email ${email.email_id}:`, saveError);
        savedEmails.push({
          ...email,
          saved: "error",
          error: saveError.message,
        });
      }
    }

    res.json({
      emails,
      saved_count: savedEmails.filter(
        (e) => e.saved === "created" || e.saved === "updated"
      ).length,
      saved_emails: savedEmails,
    });
  } catch (error) {
    console.error("Error fetching emails:", error);
    if (error.code === 401) {
      return res.status(401).json({ error: "Token Gmail hết hạn" });
    }
    res.status(500).json({
      error: "Internal server error",
      details: error.message,
    });
  }
};


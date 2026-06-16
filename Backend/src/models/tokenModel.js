import pool from "../config/db.js";

// ✅ Tạo hoặc cập nhật token Google cho user (1-1)
export const createToken = async (
  userId,
  accessToken,
  refreshToken,
  expiresAt,
  clientId,
  clientSecret
) => {
  const result = await pool.query(
    `
      INSERT INTO google_tokens (user_id, access_token, refresh_token, expires_at, client_id, client_secret)
      VALUES ($1, $2, $3, $4, $5, $6)
      ON CONFLICT (user_id)
      DO UPDATE SET
        access_token = EXCLUDED.access_token,
        refresh_token = COALESCE(EXCLUDED.refresh_token, google_tokens.refresh_token),
        expires_at = EXCLUDED.expires_at,
        client_id = EXCLUDED.client_id,
        client_secret = EXCLUDED.client_secret,
        updated_at = NOW()
      RETURNING *;
      `,
    [userId, accessToken, refreshToken, expiresAt, clientId, clientSecret]
  );

  return result.rows[0];
};

// ✅ Tìm token theo user_id
export const findTokenByUserId = async (userId) => {
  const result = await pool.query(
    "SELECT * FROM google_tokens WHERE user_id = $1",
    [userId]
  );
  return result.rows[0] || null;
};

// ✅ Xóa token khi user unlink tài khoản Google (nếu cần)
export const deleteTokenByUserId = async (userId) => {
  await pool.query("DELETE FROM google_tokens WHERE user_id = $1", [userId]);
  return true;
};
export const updateToken = async (
  userId,
  accessToken,
  refreshToken,
  expiresAt
) => {
  const result = await pool.query(
    `
    UPDATE google_tokens SET access_token = $1, refresh_token = $2, expires_at = $3, updated_at = NOW() WHERE user_id = $4 RETURNING *;
    `,
    [accessToken, refreshToken, expiresAt, userId]
  );
  return result.rows[0] || null;
};

// ✅ Tìm token theo client_id và client_secret (để tránh trùng cấu hình OAuth)
export const findTokenByClientCredentials = async (clientId, clientSecret) => {
  const result = await pool.query(
    "SELECT * FROM google_tokens WHERE client_id = $1 AND client_secret = $2 LIMIT 1",
    [clientId, clientSecret]
  );
  return result.rows[0] || null;
};

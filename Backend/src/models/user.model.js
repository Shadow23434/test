import pool from "../config/db.js";

// ✅ Tạo user mới
export const createUser = async (
  gmail,
  hashedPassword,
  fullName,
  phone,
  date
) => {
  const result = await pool.query(
    `INSERT INTO users (gmail, password, name, phone_number, date_of_birth)
     VALUES ($1, $2, $3, $4, $5)
     RETURNING id, gmail, name, phone_number, date_of_birth, created_at`,
    [gmail, hashedPassword, fullName, phone, date]
  );
  return result.rows[0];
};
export const findUserByGmail = async (gmail) => {
  const result = await pool.query("SELECT * FROM users WHERE gmail = $1", [
    gmail,
  ]);
  return result.rows[0];
};
export const findUserByPhone = async (phone) => {
  const result = await pool.query(
    "SELECT * FROM users WHERE phone_number = $1",
    [phone]
  );
  return result.rows[0];
};
export const findUserById = async (id) => {
  const result = await pool.query("SELECT * FROM users WHERE id = $1", [id]);
  return result.rows[0];
};
export const updateUserById = async (id, { username, date, phone }) => {
  const result = await pool.query(
    `UPDATE users 
     SET 
       name = COALESCE($1, name),
       date_of_birth = COALESCE($2, date_of_birth),
       phone_number = COALESCE($3, phone_number)
     WHERE id = $4
     RETURNING id, gmail, name, phone_number, date_of_birth`,
    [username, date, phone, id]
  );

  return result.rows[0] || null;
};
export const updateUserPasswordById = async (id, { password }) => {
  const result = await pool.query(
    "UPDATE users SET password = $1 WHERE id = $2",
    [password, id]
  );
  return result.rows[0] || null;
};
export const createToken = async (
  userId,
  accessToken,
  refreshToken,
  expiresAt
) => {
  const result = await pool.query(
    `
    INSERT INTO google_tokens (user_id, access_token, refresh_token, expires_at)
    VALUES ($1, $2, $3, $4)
    ON CONFLICT (user_id)
    DO UPDATE SET
      access_token = EXCLUDED.access_token,
      refresh_token = COALESCE(EXCLUDED.refresh_token, google_tokens.refresh_token),
      expires_at = EXCLUDED.expires_at,
      updated_at = NOW()
    RETURNING *;
    `,
    [userId, accessToken, refreshToken, expiresAt]
  );

  return result.rows[0];
};
export const updateUserEmail = async (userId, newEmail) => {
  const result = await pool.query(
    `
    UPDATE users 
    SET gmail = $1, updated_at = NOW()
    WHERE id = $2
    RETURNING id, gmail, name, phone_number, date_of_birth, created_at, updated_at;
    `,
    [newEmail, userId]
  );

  return result.rows[0] || null;
};

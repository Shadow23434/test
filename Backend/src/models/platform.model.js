import pool from "../config/db.js";
import crypto from "crypto";

/**
 * Tạo hoặc cập nhật kết nối platform cho user
 * @param {string} userId - ID của user
 * @param {string} platformType - Loại platform: 'clickup', 'jira', 'trello', etc.
 * @param {object} data - Dữ liệu kết nối
 * @param {string} data.clientId - Client ID (optional)
 * @param {string} data.clientSecret - Client Secret (optional)
 * @param {string} data.accessToken - Access token
 * @param {string} data.refreshToken - Refresh token (optional)
 * @param {string} data.workspaceId - Workspace ID (optional)
 * @param {string} data.workspaceName - Workspace name (optional)
 * @param {object} data.metadata - Metadata riêng của platform (optional)
 * @param {Date} data.expiresAt - Thời gian hết hạn token (optional)
 * @returns {Promise<object>} - Platform connection record
 */
export const createOrUpdatePlatformConnection = async (
  userId,
  platformType,
  data
) => {
  const {
    clientId = null,
    clientSecret = null,
    accessToken,
    refreshToken = null,
    workspaceId = null,
    workspaceName = null,
    metadata = null,
    expiresAt = null,
  } = data;

  const id = crypto.randomUUID();

  const result = await pool.query(
    `
    INSERT INTO platform_connections (
      id, user_id, platform_type, client_id, client_secret, 
      access_token, refresh_token, workspace_id, workspace_name, 
      platform_metadata, expires_at
    )
    VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11)
    ON CONFLICT (user_id, platform_type)
    DO UPDATE SET
      client_id = COALESCE(EXCLUDED.client_id, platform_connections.client_id),
      client_secret = COALESCE(EXCLUDED.client_secret, platform_connections.client_secret),
      access_token = EXCLUDED.access_token,
      refresh_token = COALESCE(EXCLUDED.refresh_token, platform_connections.refresh_token),
      workspace_id = EXCLUDED.workspace_id,
      workspace_name = EXCLUDED.workspace_name,
      platform_metadata = EXCLUDED.platform_metadata,
      expires_at = EXCLUDED.expires_at,
      updated_at = NOW()
    RETURNING *;
    `,
    [
      id,
      userId,
      platformType,
      clientId,
      clientSecret,
      accessToken,
      refreshToken,
      workspaceId,
      workspaceName,
      metadata ? JSON.stringify(metadata) : null,
      expiresAt,
    ]
  );

  return result.rows[0];
};

/**
 * Tìm kết nối platform theo user và platform type
 * @param {string} userId - ID của user
 * @param {string} platformType - Loại platform
 * @returns {Promise<object|null>} - Platform connection hoặc null
 */
export const findPlatformConnection = async (userId, platformType) => {
  const result = await pool.query(
    `SELECT * FROM platform_connections 
     WHERE user_id = $1 AND platform_type = $2`,
    [userId, platformType]
  );

  return result.rows[0] || null;
};

/**
 * Lấy tất cả kết nối platform của một user
 * @param {string} userId - ID của user
 * @returns {Promise<Array>} - Danh sách platform connections
 */
export const findAllPlatformConnections = async (userId) => {
  const result = await pool.query(
    `SELECT * FROM platform_connections 
     WHERE user_id = $1 
     ORDER BY created_at DESC`,
    [userId]
  );

  return result.rows;
};

/**
 * Xóa kết nối platform
 * @param {string} userId - ID của user
 * @param {string} platformType - Loại platform
 * @returns {Promise<boolean>} - true nếu xóa thành công
 */
export const deletePlatformConnection = async (userId, platformType) => {
  await pool.query(
    `DELETE FROM platform_connections 
     WHERE user_id = $1 AND platform_type = $2`,
    [userId, platformType]
  );

  return true;
};

/**
 * Cập nhật access token (dùng khi refresh token)
 * @param {string} userId - ID của user
 * @param {string} platformType - Loại platform
 * @param {string} accessToken - Access token mới
 * @param {Date} expiresAt - Thời gian hết hạn mới
 * @returns {Promise<object|null>} - Platform connection đã cập nhật
 */
export const updateAccessToken = async (
  userId,
  platformType,
  accessToken,
  expiresAt = null
) => {
  const result = await pool.query(
    `UPDATE platform_connections 
     SET access_token = $1, expires_at = $2, updated_at = NOW() 
     WHERE user_id = $3 AND platform_type = $4 
     RETURNING *`,
    [accessToken, expiresAt, userId, platformType]
  );

  return result.rows[0] || null;
};


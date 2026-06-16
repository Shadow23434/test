import pool from "../config/db.js";

export const listMeetings = async (
  userId,
  {
    page,
    pageSize,
    q,
  }
) => {
  const pageNum = Math.max(1, parseInt(page, 10) || 1);
  const sizeNum = Math.max(1, Math.min(100, parseInt(pageSize, 10) || 20));
  const offset = (pageNum - 1) * sizeNum;

  const params = [userId];
  let where = "WHERE user_id = $1";
  if (q) {
    params.push(`%${String(q).toLowerCase()}%`);
    where += ` AND (LOWER(title) LIKE $${params.length} OR LOWER(description) LIKE $${params.length})`;
  }

  const query = `
    SELECT meeting_id, user_id, meeting_date, file_path, description, created_at, updated_at, title
    FROM meetings
    ${where}
    ORDER BY created_at DESC
    LIMIT ${sizeNum} OFFSET ${offset}
  `;

  const countQuery = `SELECT COUNT(*)::int AS total FROM meetings ${where}`;

  const [dataResult, countResult] = await Promise.all([
    pool.query(query, params),
    pool.query(countQuery, params),
  ]);

  return { rows: dataResult.rows, total: countResult.rows[0]?.total ?? 0, page: pageNum, pageSize: sizeNum };
};

export const getMeetingById = async (meetingId, userId) => {
  const result = await pool.query(
    `SELECT meeting_id, user_id, meeting_date, file_path, description, created_at, updated_at, title
     FROM meetings WHERE meeting_id = $1 AND user_id = $2`,
    [meetingId, userId]
  );
  return result.rows[0] || null;
};

export const createMeeting = async (
  userId,
  { meeting_date, file_path, description, title }
) => {
  const result = await pool.query(
    `INSERT INTO meetings (user_id, meeting_date, file_path, description, title)
     VALUES ($1, $2, $3, $4, $5)
     RETURNING meeting_id, user_id, meeting_date, file_path, description, created_at, updated_at, title`,
    [userId, meeting_date || null, file_path || null, description || null, title || null]
  );
  return result.rows[0];
};

export const updateMeeting = async (
  meetingId,
  userId,
  { meeting_date, file_path, description, title }
) => {
  const result = await pool.query(
    `UPDATE meetings
     SET
       meeting_date = COALESCE($1, meeting_date),
       file_path = COALESCE($2, file_path),
       description = COALESCE($3, description),
       title = COALESCE($4, title),
       updated_at = NOW()
     WHERE meeting_id = $5 AND user_id = $6
     RETURNING meeting_id, user_id, meeting_date, file_path, description, created_at, updated_at, title`,
    [meeting_date ?? null, file_path ?? null, description ?? null, title ?? null, meetingId, userId]
  );
  return result.rows[0] || null;
};

export const deleteMeeting = async (meetingId, userId) => {
  const result = await pool.query(
    `DELETE FROM meetings WHERE meeting_id = $1 AND user_id = $2 RETURNING meeting_id, user_id, meeting_date, file_path, description, created_at, updated_at, title`,
    [meetingId, userId]
  );
  return result.rows[0] || null;
};



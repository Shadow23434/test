import pool from "../config/db.js";
import { randomUUID } from "crypto";

// ✅ Tạo record mới trong data_analyst
export const createDataAnalyst = async (data) => {
  const {
    user_id,
    filename,
    file_path,
    source,
    status,
    chart_type,
    chart_title,
    chart_data,
    chart_image,
    description,
  } = data;

  const data_id = randomUUID();
  const now = new Date();

  // Retry mechanism for connection issues
  let retries = 3;
  let lastError;

  while (retries > 0) {
    try {
      const result = await pool.query(
        `INSERT INTO data_analyst (
          data_id, user_id, filename, file_path, source, status, 
          chart_type, chart_title, chart_data, chart_image, description, 
          created_at, updated_at
        ) VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11, $12, $13)
        RETURNING *`,
        [
          data_id,
          user_id,
          filename,
          file_path,
          source,
          status,
          chart_type,
          chart_title,
          typeof chart_data === "string"
            ? chart_data
            : JSON.stringify(chart_data),
          chart_image,
          description,
          now,
          now,
        ]
      );

      if (!result.rows || result.rows.length === 0) {
        throw new Error("Insert query returned no rows");
      }

      return result.rows[0];
    } catch (error) {
      console.error(
        `❌ createDataAnalyst error (attempt ${4 - retries}):`,
        error.message
      );
      lastError = error;
      retries--;
      if (retries > 0) {
        console.log(`⚠️ Retry createDataAnalyst, attempts left: ${retries}`);
        await new Promise((resolve) => setTimeout(resolve, 1000));
      }
    }
  }

  console.error("❌ All retries failed for createDataAnalyst");
  throw lastError;
};

// ✅ Tìm record theo data_id
export const findDataAnalystById = async (data_id) => {
  const result = await pool.query(
    "SELECT * FROM data_analyst WHERE data_id = $1",
    [data_id]
  );
  return result.rows[0] || null;
};

// ✅ Tìm tất cả records theo user_id
export const findDataAnalystByUserId = async (user_id) => {
  const result = await pool.query(
    "SELECT * FROM data_analyst WHERE user_id = $1 ORDER BY created_at DESC",
    [user_id]
  );
  return result.rows;
};

// ✅ Tìm theo user_id và ngày (YYYY-MM-DD)
export const findAllByUserAndDate = async (user_id, date) => {
  const result = await pool.query(
    `SELECT data_id, filename, chart_title, created_at
     FROM data_analyst
     WHERE user_id = $1 AND DATE(created_at) = $2
     ORDER BY created_at DESC`,
    [user_id, date]
  );
  return result.rows;
};

// ✅ Cập nhật record
export const updateDataAnalyst = async (data_id, updateData) => {
  const {
    filename,
    file_path,
    source,
    status,
    chart_type,
    chart_title,
    chart_data,
    chart_image,
    description,
  } = updateData;

  const setClause = [];
  const values = [];
  let paramCount = 1;

  if (filename !== undefined) {
    setClause.push(`filename = $${paramCount++}`);
    values.push(filename);
  }
  if (file_path !== undefined) {
    setClause.push(`file_path = $${paramCount++}`);
    values.push(file_path);
  }
  if (source !== undefined) {
    setClause.push(`source = $${paramCount++}`);
    values.push(source);
  }
  if (status !== undefined) {
    setClause.push(`status = $${paramCount++}`);
    values.push(status);
  }
  if (chart_type !== undefined) {
    setClause.push(`chart_type = $${paramCount++}`);
    values.push(chart_type);
  }
  if (chart_title !== undefined) {
    setClause.push(`chart_title = $${paramCount++}`);
    values.push(chart_title);
  }
  if (chart_data !== undefined) {
    setClause.push(`chart_data = $${paramCount++}`);
    values.push(chart_data);
  }
  if (chart_image !== undefined) {
    setClause.push(`chart_image = $${paramCount++}`);
    values.push(chart_image);
  }
  if (description !== undefined) {
    setClause.push(`description = $${paramCount++}`);
    values.push(description);
  }

  if (setClause.length === 0) {
    return null;
  }

  setClause.push(`updated_at = $${paramCount++}`);
  values.push(new Date());
  values.push(data_id);

  const result = await pool.query(
    `UPDATE data_analyst SET ${setClause.join(
      ", "
    )} WHERE data_id = $${paramCount} RETURNING *`,
    values
  );

  return result.rows[0] || null;
};

// ✅ Xóa record
export const deleteDataAnalyst = async (data_id) => {
  const result = await pool.query(
    "DELETE FROM data_analyst WHERE data_id = $1 RETURNING *",
    [data_id]
  );
  return result.rows[0] || null;
};

// ✅ Lấy tất cả records (có phân trang)
export const getAllDataAnalyst = async (limit = 10, offset = 0) => {
  const result = await pool.query(
    "SELECT * FROM data_analyst ORDER BY created_at DESC LIMIT $1 OFFSET $2",
    [limit, offset]
  );
  return result.rows;
};

// Export default object để tương thích với code hiện tại
const DataAnalyst = {
  create: createDataAnalyst,
  findById: findDataAnalystById,
  findByPk: findDataAnalystById,
  findOne: findDataAnalystById,
  findAll: getAllDataAnalyst,
  update: updateDataAnalyst,
  destroy: deleteDataAnalyst,
  findAllByUserAndDate,
  findByUserId: findDataAnalystByUserId,
};

export default DataAnalyst;

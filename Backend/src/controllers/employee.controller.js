import db from "../config/db.js";
import { validationResult } from "express-validator";
import { v4 as uuidv4 } from "uuid";

/**
 * Lấy danh sách employees của user hiện tại
 */
export const getEmployees = async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const userId = req.user?.id;
    if (!userId) {
      return res.status(401).json({ 
        status: "error", 
        message: "Unauthorized" 
      });
    }

    const result = await db.query(
      `SELECT 
        id,
        name,
        date_of_birth,
        platform,
        uid_platform,
        user_id,
        created_at,
        updated_at
       FROM employees 
       WHERE user_id = $1
       ORDER BY created_at DESC`,
      [userId]
    );

    res.status(200).json({
      status: "success",
      data: result.rows,
    });
  } catch (error) {
    console.error("Error in getEmployees:", error);
    res.status(500).json({
      status: "error",
      message: "Lỗi server khi lấy danh sách employees",
    });
  }
};

/**
 * Lấy thông tin chi tiết một employee
 */
export const getEmployeeById = async (req, res) => {
  try {
    const { id } = req.params;
    const userId = req.user?.id;

    if (!userId) {
      return res.status(401).json({ 
        status: "error", 
        message: "Unauthorized" 
      });
    }

    const result = await db.query(
      `SELECT 
        id,
        name,
        date_of_birth,
        platform,
        uid_platform,
        user_id,
        created_at,
        updated_at
       FROM employees 
       WHERE id = $1 AND user_id = $2`,
      [id, userId]
    );

    if (result.rows.length === 0) {
      return res.status(404).json({
        status: "error",
        message: "Employee không tồn tại hoặc bạn không có quyền truy cập",
      });
    }

    res.status(200).json({
      status: "success",
      data: result.rows[0],
    });
  } catch (error) {
    console.error("Error in getEmployeeById:", error);
    res.status(500).json({
      status: "error",
      message: "Lỗi server khi lấy thông tin employee",
    });
  }
};

/**
 * Tạo employee mới
 */
export const createEmployee = async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const userId = req.user?.id;
    if (!userId) {
      return res.status(401).json({ 
        status: "error", 
        message: "Unauthorized" 
      });
    }

    const { name, date_of_birth, platform, uid_platform } = req.body;
    const employeeId = uuidv4();

    // Kiểm tra xem uid_platform đã tồn tại cho user này chưa
    const existingCheck = await db.query(
      `SELECT id FROM employees WHERE user_id = $1 AND uid_platform = $2`,
      [userId, uid_platform]
    );

    if (existingCheck.rows.length > 0) {
      return res.status(400).json({
        status: "error",
        message: "Employee với UID platform này đã tồn tại",
      });
    }

    const result = await db.query(
      `INSERT INTO employees (id, name, date_of_birth, platform, uid_platform, user_id, created_at, updated_at)
       VALUES ($1, $2, $3, $4, $5, $6, NOW(), NOW())
       RETURNING id, name, date_of_birth, platform, uid_platform, user_id, created_at, updated_at`,
      [employeeId, name, date_of_birth || null, platform, uid_platform, userId]
    );

    res.status(201).json({
      status: "success",
      message: "Employee được tạo thành công",
      data: result.rows[0],
    });
  } catch (error) {
    console.error("Error in createEmployee:", error);
    
    // Handle unique constraint violation
    if (error.code === '23505') {
      return res.status(400).json({
        status: "error",
        message: "Employee với UID platform này đã tồn tại",
      });
    }

    res.status(500).json({
      status: "error",
      message: "Lỗi server khi tạo employee",
    });
  }
};

/**
 * Cập nhật thông tin employee
 */
export const updateEmployee = async (req, res) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }

    const { id } = req.params;
    const userId = req.user?.id;

    if (!userId) {
      return res.status(401).json({ 
        status: "error", 
        message: "Unauthorized" 
      });
    }

    const { name, date_of_birth, platform, uid_platform } = req.body;

    // Kiểm tra employee tồn tại và thuộc về user
    const employeeCheck = await db.query(
      `SELECT id, user_id FROM employees WHERE id = $1`,
      [id]
    );

    if (employeeCheck.rows.length === 0) {
      return res.status(404).json({
        status: "error",
        message: "Employee không tồn tại",
      });
    }

    if (employeeCheck.rows[0].user_id !== userId) {
      return res.status(403).json({
        status: "error",
        message: "Bạn không có quyền cập nhật employee này",
      });
    }

    // Nếu update uid_platform, kiểm tra không trùng với employee khác
    if (uid_platform) {
      const duplicateCheck = await db.query(
        `SELECT id FROM employees WHERE user_id = $1 AND uid_platform = $2 AND id != $3`,
        [userId, uid_platform, id]
      );

      if (duplicateCheck.rows.length > 0) {
        return res.status(400).json({
          status: "error",
          message: "Employee với UID platform này đã tồn tại",
        });
      }
    }

    const result = await db.query(
      `UPDATE employees 
       SET name = COALESCE($1, name),
           date_of_birth = COALESCE($2, date_of_birth),
           platform = COALESCE($3, platform),
           uid_platform = COALESCE($4, uid_platform),
           updated_at = NOW()
       WHERE id = $5 AND user_id = $6
       RETURNING id, name, date_of_birth, platform, uid_platform, user_id, created_at, updated_at`,
      [name, date_of_birth, platform, uid_platform, id, userId]
    );

    res.status(200).json({
      status: "success",
      message: "Employee được cập nhật thành công",
      data: result.rows[0],
    });
  } catch (error) {
    console.error("Error in updateEmployee:", error);
    
    // Handle unique constraint violation
    if (error.code === '23505') {
      return res.status(400).json({
        status: "error",
        message: "Employee với UID platform này đã tồn tại",
      });
    }

    res.status(500).json({
      status: "error",
      message: "Lỗi server khi cập nhật employee",
    });
  }
};

/**
 * Xóa employee
 */
export const deleteEmployee = async (req, res) => {
  try {
    const { id } = req.params;
    const userId = req.user?.id;

    if (!userId) {
      return res.status(401).json({ 
        status: "error", 
        message: "Unauthorized" 
      });
    }

    // Kiểm tra employee tồn tại và thuộc về user
    const employeeCheck = await db.query(
      `SELECT id, user_id FROM employees WHERE id = $1`,
      [id]
    );

    if (employeeCheck.rows.length === 0) {
      return res.status(404).json({
        status: "error",
        message: "Employee không tồn tại",
      });
    }

    if (employeeCheck.rows[0].user_id !== userId) {
      return res.status(403).json({
        status: "error",
        message: "Bạn không có quyền xóa employee này",
      });
    }

    await db.query(
      `DELETE FROM employees WHERE id = $1 AND user_id = $2`,
      [id, userId]
    );

    res.status(200).json({
      status: "success",
      message: "Employee đã được xóa thành công",
    });
  } catch (error) {
    console.error("Error in deleteEmployee:", error);
    res.status(500).json({
      status: "error",
      message: "Lỗi server khi xóa employee",
    });
  }
};


import db from "../config/db.js";

export const getResponses = async (req, res) => {
  try {
    const userId = req.user.id;
    const page = parseInt(req.query.page) || 1;
    const limit = parseInt(req.query.limit) || 10;
    const offset = (page - 1) * limit;

    const employeeId = req.query.employeeId;
    const date = req.query.date;

    let query = `
      SELECT 
        res.id,
        res.request_id,
        res.employee_id,
        res.description,
        res.platform,
        res.created_at,
        e.name as employee_name,
        t.description as task_description
       FROM responses res
       LEFT JOIN employees e ON res.employee_id = e.id
       LEFT JOIN requests req ON res.request_id = req.id
       LEFT JOIN tasks t ON req.task_id = t.task_id
       WHERE res.user_id = $1
    `;
    const params = [userId];
    let paramCount = 1;

    if (employeeId && employeeId !== 'all') {
      paramCount++;
      query += ` AND res.employee_id = $${paramCount}`;
      params.push(employeeId);
    }

    if (date) {
      paramCount++;
      query += ` AND DATE(res.created_at) = $${paramCount}`;
      params.push(date);
    }

    // Count total
    const countQuery = `SELECT COUNT(*) FROM (${query}) as subquery`;
    const countResult = await db.query(countQuery, params);
    const total = parseInt(countResult.rows[0].count);

    // Add pagination
    query += ` ORDER BY res.created_at DESC LIMIT $${paramCount + 1} OFFSET $${paramCount + 2}`;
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
    console.error("Error getting responses:", error);
    res.status(500).json({ message: "Internal Server Error" });
  }
};

export const getResponsesByRequest = async (req, res) => {
  try {
    const { requestId } = req.params;
    const userId = req.user.id;

    // Verify request belongs to user
    const requestCheck = await db.query(
      "SELECT id FROM requests WHERE id = $1 AND user_id = $2",
      [requestId, userId]
    );

    if (requestCheck.rows.length === 0) {
      return res.status(404).json({ message: "Request not found" });
    }

    const result = await db.query(
      `SELECT 
        res.*,
        e.name as employee_name
       FROM responses res
       LEFT JOIN employees e ON res.employee_id = e.id
       WHERE res.request_id = $1
       ORDER BY res.created_at DESC`,
      [requestId]
    );

    res.json({
      status: "success",
      data: result.rows
    });
  } catch (error) {
    console.error("Error getting responses by request:", error);
    res.status(500).json({ message: "Internal Server Error" });
  }
};

import db from "../config/db.js";

export const getRequests = async (req, res) => {
    try {
        const userId = req.user.id;
        const page = parseInt(req.query.page) || 1;
        const limit = parseInt(req.query.limit) || 10;
        const offset = (page - 1) * limit;

        const employeeId = req.query.employeeId;
        const date = req.query.date;

        let query = `
            SELECT 
                r.id, 
                r.user_id, 
                r.task_id, 
                r.description, 
                r.created_at,
                t.description as task_description,
                e.name as employee_name,
                e.id as employee_id,
                e.platform
            FROM requests r
            LEFT JOIN tasks t ON r.task_id = t.task_id
            LEFT JOIN employees e ON t.assignee = e.id
            WHERE r.user_id = $1
        `;
        const params = [userId];
        let paramCount = 1;

        if (employeeId && employeeId !== 'all') {
            paramCount++;
            query += ` AND e.id = $${paramCount}`;
            params.push(employeeId);
        }

        if (date) {
            paramCount++;
            query += ` AND DATE(r.created_at) = $${paramCount}`;
            params.push(date);
        }

        // Count total
        const countQuery = `SELECT COUNT(*) FROM (${query}) as subquery`;
        const countResult = await db.query(countQuery, params);
        const total = parseInt(countResult.rows[0].count);

        // Add pagination
        query += ` ORDER BY r.created_at DESC LIMIT $${paramCount + 1} OFFSET $${paramCount + 2}`;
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
        console.error("Error getting requests:", error);
        res.status(500).json({ message: "Internal Server Error" });
    }
};

export const getRequestById = async (req, res) => {
    try {
        const { id } = req.params;
        const userId = req.user.id;

        const result = await db.query(
            `SELECT * FROM requests WHERE id = $1 AND user_id = $2`,
            [id, userId]
        );

        if (result.rows.length === 0) {
            return res.status(404).json({ message: "Request not found" });
        }

        res.json({
            status: "success",
            data: result.rows[0]
        });
    } catch (error) {
        console.error("Error getting request:", error);
        res.status(500).json({ message: "Internal Server Error" });
    }
};

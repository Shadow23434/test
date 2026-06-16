import express from "express";
import { body, param } from "express-validator";
import {
  getEmployees,
  getEmployeeById,
  createEmployee,
  updateEmployee,
  deleteEmployee,
} from "../controllers/employee.controller.js";
import { verifyToken } from "../middleware/auth.middleware.js";

const router = express.Router();

/**
 * @swagger
 * tags:
 *   name: Employees
 *   description: Quản lý employees (nhân viên)
 */

/**
 * @swagger
 * /api/employees:
 *   get:
 *     summary: Lấy danh sách employees
 *     description: Lấy danh sách employees của user hiện tại
 *     tags: [Employees]
 *     security:
 *       - bearerAuth: []
 *     responses:
 *       200:
 *         description: Danh sách employees được trả về thành công
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 status:
 *                   type: string
 *                   example: success
 *                 data:
 *                   type: array
 *                   items:
 *                     type: object
 *                     properties:
 *                       id:
 *                         type: string
 *                         example: "uuid-123"
 *                       name:
 *                         type: string
 *                         example: "John Smith"
 *                       date_of_birth:
 *                         type: string
 *                         format: date-time
 *                         example: "1990-01-15T00:00:00Z"
 *                       platform:
 *                         type: integer
 *                         example: 1
 *                         description: "1=Telegram, 2=Zalo"
 *                       uid_platform:
 *                         type: string
 *                         example: "123456789"
 *                       user_id:
 *                         type: string
 *                         example: "U001"
 *                       created_at:
 *                         type: string
 *                         format: date-time
 *                       updated_at:
 *                         type: string
 *                         format: date-time
 *       401:
 *         description: Unauthorized
 *       500:
 *         description: Lỗi server
 */
router.get("/", verifyToken, getEmployees);

/**
 * @swagger
 * /api/employees/{id}:
 *   get:
 *     summary: Lấy thông tin chi tiết employee
 *     description: Lấy thông tin chi tiết một employee theo ID
 *     tags: [Employees]
 *     security:
 *       - bearerAuth: []
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: string
 *         description: ID của employee
 *     responses:
 *       200:
 *         description: Thông tin employee
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 status:
 *                   type: string
 *                   example: success
 *                 data:
 *                   type: object
 *       404:
 *         description: Employee không tồn tại
 *       401:
 *         description: Unauthorized
 *       500:
 *         description: Lỗi server
 */
router.get(
  "/:id",
  verifyToken,
  [param("id").notEmpty().withMessage("Employee ID is required")],
  getEmployeeById
);

/**
 * @swagger
 * /api/employees:
 *   post:
 *     summary: Tạo employee mới
 *     description: Tạo một employee mới cho user hiện tại
 *     tags: [Employees]
 *     security:
 *       - bearerAuth: []
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - name
 *               - platform
 *               - uid_platform
 *             properties:
 *               name:
 *                 type: string
 *                 example: "John Smith"
 *               date_of_birth:
 *                 type: string
 *                 format: date
 *                 example: "1990-01-15"
 *               platform:
 *                 type: integer
 *                 example: 1
 *                 description: "1=Telegram, 2=Zalo"
 *               uid_platform:
 *                 type: string
 *                 example: "123456789"
 *     responses:
 *       201:
 *         description: Employee được tạo thành công
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 status:
 *                   type: string
 *                   example: success
 *                 message:
 *                   type: string
 *                   example: "Employee được tạo thành công"
 *                 data:
 *                   type: object
 *       400:
 *         description: Dữ liệu không hợp lệ
 *       401:
 *         description: Unauthorized
 *       500:
 *         description: Lỗi server
 */
router.post(
  "/",
  verifyToken,
  [
    body("name")
      .notEmpty()
      .withMessage("Name is required")
      .isString()
      .withMessage("Name must be a string"),
    body("date_of_birth")
      .optional()
      .isISO8601()
      .withMessage("Date of birth must be a valid date (ISO 8601 format)"),
    body("platform")
      .notEmpty()
      .withMessage("Platform is required")
      .isInt({ min: 1, max: 2 })
      .withMessage("Platform must be 1 (Telegram) or 2 (Zalo)"),
    body("uid_platform")
      .notEmpty()
      .withMessage("Platform UID is required")
      .isString()
      .withMessage("Platform UID must be a string"),
  ],
  createEmployee
);

/**
 * @swagger
 * /api/employees/{id}:
 *   put:
 *     summary: Cập nhật thông tin employee
 *     description: Cập nhật thông tin một employee
 *     tags: [Employees]
 *     security:
 *       - bearerAuth: []
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: string
 *         description: ID của employee
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             properties:
 *               name:
 *                 type: string
 *                 example: "John Smith"
 *               date_of_birth:
 *                 type: string
 *                 format: date
 *                 example: "1990-01-15"
 *               platform:
 *                 type: integer
 *                 example: 1
 *                 description: "1=Telegram, 2=Zalo"
 *               uid_platform:
 *                 type: string
 *                 example: "123456789"
 *     responses:
 *       200:
 *         description: Employee được cập nhật thành công
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 status:
 *                   type: string
 *                   example: success
 *                 message:
 *                   type: string
 *                   example: "Employee được cập nhật thành công"
 *                 data:
 *                   type: object
 *       400:
 *         description: Dữ liệu không hợp lệ
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Không có quyền cập nhật
 *       404:
 *         description: Employee không tồn tại
 *       500:
 *         description: Lỗi server
 */
router.put(
  "/:id",
  verifyToken,
  [
    param("id").notEmpty().withMessage("Employee ID is required"),
    body("name")
      .optional()
      .isString()
      .withMessage("Name must be a string"),
    body("date_of_birth")
      .optional()
      .isISO8601()
      .withMessage("Date of birth must be a valid date (ISO 8601 format)"),
    body("platform")
      .optional()
      .isInt({ min: 1, max: 2 })
      .withMessage("Platform must be 1 (Telegram) or 2 (Zalo)"),
    body("uid_platform")
      .optional()
      .isString()
      .withMessage("Platform UID must be a string"),
  ],
  updateEmployee
);

/**
 * @swagger
 * /api/employees/{id}:
 *   delete:
 *     summary: Xóa employee
 *     description: Xóa một employee
 *     tags: [Employees]
 *     security:
 *       - bearerAuth: []
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: string
 *         description: ID của employee
 *     responses:
 *       200:
 *         description: Employee đã được xóa thành công
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 status:
 *                   type: string
 *                   example: success
 *                 message:
 *                   type: string
 *                   example: "Employee đã được xóa thành công"
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Không có quyền xóa
 *       404:
 *         description: Employee không tồn tại
 *       500:
 *         description: Lỗi server
 */
router.delete(
  "/:id",
  verifyToken,
  [param("id").notEmpty().withMessage("Employee ID is required")],
  deleteEmployee
);

export default router;


import express from "express";
import { getRequests, getRequestById } from "../controllers/request.controller.js";
import { verifyToken } from "../middleware/auth.middleware.js";

const router = express.Router();

router.use(verifyToken);

router.get("/", getRequests);
router.get("/:id", getRequestById);

export default router;

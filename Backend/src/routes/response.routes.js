import express from "express";
import { getResponses, getResponsesByRequest } from "../controllers/response.controller.js";
import { verifyToken } from "../middleware/auth.middleware.js";

const router = express.Router();

router.use(verifyToken);

router.get("/", getResponses);
router.get("/request/:requestId", getResponsesByRequest);

export default router;
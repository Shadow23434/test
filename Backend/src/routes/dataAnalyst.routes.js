import express from "express";
import {
  askAIAboutData,
  getAnalyzedData,
  uploadCleanAndAnalyze,
  listUserDataByDate,
  getAllUserAnalyses,
} from "../controllers/dataAnalyst.controller.js";
import { verifyToken } from "../middleware/auth.middleware.js";

const router = express.Router();

router.post("/upload", verifyToken, uploadCleanAndAnalyze);
router.get("/data/:data_id", getAnalyzedData);
router.post("/ask/:data_id", askAIAboutData);
router.get("/list", verifyToken, listUserDataByDate);
router.get("/my-analyses", verifyToken, getAllUserAnalyses); // API mới
export default router;

import express from "express";
import multer from "multer";
import { verifyToken } from "../middleware/auth.middleware.js";
import {
  listMeetings,
  getMeetingById,
  createMeeting,
  updateMeeting,
  deleteMeeting,
  transcribeMeetingAudio,
} from "../controllers/meetings.controller.js";
import { getMarketInsights, analyzeAndSummarizeMeeting } from "../controllers/meetings.controller.js";

const router = express.Router();

// Configure multer for audio file uploads with proper file extension
const storage = multer.diskStorage({
  destination: (req, file, cb) => {
    cb(null, "uploads/");
  },
  filename: (req, file, cb) => {
    // Preserve original extension
    const uniqueSuffix = Date.now() + "-" + Math.round(Math.random() * 1e9);
    const ext = file.originalname.split(".").pop();
    cb(null, `audio-${uniqueSuffix}.${ext}`);
  },
});

const upload = multer({
  storage: storage,
  fileFilter: (req, file, cb) => {
    // Accept only audio files
    const allowedMimes = [
      "audio/mpeg",
      "audio/mp3",
      "audio/mp4",
      "audio/wav",
      "audio/m4a",
      "audio/webm",
      "audio/ogg",
    ];
    if (
      allowedMimes.includes(file.mimetype) ||
      file.originalname.match(/\.(mp3|mp4|mpeg|mpga|m4a|wav|webm)$/)
    ) {
      cb(null, true);
    } else {
      cb(new Error("Only audio files are allowed"));
    }
  },
  limits: {
    fileSize: 25 * 1024 * 1024, // 25MB limit (OpenAI Whisper limit)
  },
});

router.get("/", verifyToken, listMeetings);
router.get("/:id", verifyToken, getMeetingById);
router.post("/", verifyToken, createMeeting);
router.put("/:id", verifyToken, updateMeeting);
router.delete("/:id", verifyToken, deleteMeeting);
router.post("/:id/insights", verifyToken, getMarketInsights);
router.post("/:id/analyze", verifyToken, analyzeAndSummarizeMeeting);
router.post("/:id/transcribe", verifyToken, upload.single("audio"), transcribeMeetingAudio);

export default router;


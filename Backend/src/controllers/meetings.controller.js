import {
  listMeetings as listMeetingsDb,
  getMeetingById as getMeetingByIdDb,
  createMeeting as createMeetingDb,
  updateMeeting as updateMeetingDb,
  deleteMeeting as deleteMeetingDb,
} from "../models/meetings.model.js";
import { invalidateDashboardCache } from "./dashboard.controller.js";
import axios from "axios";
import { GoogleGenerativeAI } from "@google/generative-ai";
import { askOpenAI } from "../utils/openaiHelper.js";

const toApiMeeting = (row) => (row ? { ...row } : null);

export const listMeetings = async (req, res) => {
  try {
    const userId = req.user?.id;
    if (!userId) return res.status(401).json({ message: "Unauthorized" });

    const { page = 1, pageSize = 20, q } = req.query;
    const {
      rows,
      total,
      page: pageNum,
      pageSize: sizeNum,
    } = await listMeetingsDb(userId, { page, pageSize, q });

    return res.status(200).json({
      status: "success",
      data: rows.map(toApiMeeting),
      pagination: { page: pageNum, pageSize: sizeNum, total },
    });
  } catch (err) {
    console.error(err);
    return res.status(500).json({ status: "error", message: "Server error" });
  }
};

export const getMeetingById = async (req, res) => {
  try {
    const { id } = req.params;
    const userId = req.user?.id;
    if (!userId) return res.status(401).json({ message: "Unauthorized" });

    const meeting = await getMeetingByIdDb(id, userId);
    if (!meeting) return res.status(404).json({ message: "Meeting not found" });

    return res
      .status(200)
      .json({ status: "success", data: toApiMeeting(meeting) });
  } catch (err) {
    console.error(err);
    return res.status(500).json({ status: "error", message: "Server error" });
  }
};

export const createMeeting = async (req, res) => {
  try {
    console.log("📝 Create meeting - userId:", req.user?.id, "body:", req.body);
    const userId = req.user?.id;
    if (!userId) return res.status(401).json({ message: "Unauthorized" });

    const { meeting_date, file_path, description, title } = req.body;
    const created = await createMeetingDb(userId, {
      meeting_date: meeting_date ?? null,
      file_path: file_path ?? null,
      description: description ?? null,
      title: title ?? null,
    });

    // Xóa cache dashboard
    invalidateDashboardCache(userId);

    return res.status(201).json({
      status: "success",
      message: "Created",
      data: toApiMeeting(created),
    });
  } catch (err) {
    console.error("❌ Create meeting error:", err);
    return res
      .status(500)
      .json({ status: "error", message: "Server error", error: err.message });
  }
};

export const updateMeeting = async (req, res) => {
  try {
    const { id } = req.params;
    const userId = req.user?.id;
    if (!userId) return res.status(401).json({ message: "Unauthorized" });

    const { meeting_date, file_path, description, title } = req.body;
    const updated = await updateMeetingDb(id, userId, {
      meeting_date: meeting_date ?? null,
      file_path: file_path ?? null,
      description: description ?? null,
      title: title ?? null,
    });

    if (!updated) return res.status(404).json({ message: "Not found" });

    // Xóa cache dashboard
    invalidateDashboardCache(userId);

    return res
      .status(200)
      .json({ status: "success", data: toApiMeeting(updated) });
  } catch (err) {
    console.error(err);
    return res.status(500).json({ status: "error", message: "Server error" });
  }
};

export const deleteMeeting = async (req, res) => {
  try {
    const { id } = req.params;
    const userId = req.user?.id;
    if (!userId) return res.status(401).json({ message: "Unauthorized" });

    const deleted = await deleteMeetingDb(id, userId);
    if (!deleted) return res.status(404).json({ message: "Not found" });

    // Xóa cache dashboard
    invalidateDashboardCache(userId);

    return res
      .status(200)
      .json({ status: "success", data: toApiMeeting(deleted) });
  } catch (err) {
    console.error(err);
    return res.status(500).json({ status: "error", message: "Server error" });
  }
};

export const getMarketInsights = async (req, res) => {
  try {
    const userId = req.user?.id;
    const { id } = req.params; // meeting id for context
    if (!userId) return res.status(401).json({ message: "Unauthorized" });

    console.log(`📊 Market Insights Request for Meeting ID: ${id}`);
    console.log("📊 Request Body:", JSON.stringify(req.body, null, 2));

    // Ensure meeting belongs to user
    const meeting = await getMeetingByIdDb(id, userId);
    if (!meeting) return res.status(404).json({ message: "Meeting not found" });

    // Get market query from user
    const { query, marketInfo } = req.body || {};
    const userQuery = query || marketInfo;

    if (!userQuery || typeof userQuery !== "string" || userQuery.trim().length === 0) {
      return res.status(400).json({
        status: "error",
        message: "Missing market query. Please provide 'query' or 'marketInfo' in request body"
      });
    }

    // Create a detailed prompt for market insights
    const prompt = `You are a professional market analyst. A user wants market insights based on the following information:

${userQuery}

Please provide comprehensive market insights including:
1. Market Overview: Current state and trends
2. Key Opportunities: Potential areas for growth
3. Challenges: Main obstacles and risks
4. Recommendations: Actionable strategies and next steps

Format your response in a clear, professional manner with proper sections and bullet points where appropriate.`;

    const systemPrompt = "You are an expert market analyst with deep knowledge across multiple industries. Provide detailed, data-driven insights that are actionable and valuable for business decision-making.";

    let insights = null;

    try {
      insights = await askOpenAI(prompt, systemPrompt);
      console.log("✅ Market insights generated successfully");
    } catch (openAiErr) {
      console.error("❌ OpenAI failed:", openAiErr.message);
      return res.status(500).json({
        status: "error",
        message: "Failed to generate market insights",
        error: openAiErr.message
      });
    }

    if (!insights) {
      return res.status(500).json({
        status: "error",
        message: "Failed to generate market insights"
      });
    }

    // Return insights without persisting to database
    return res.status(200).json({
      status: "success",
      data: {
        query: userQuery,
        insights: insights,
        meetingId: id,
        generatedAt: new Date().toISOString()
      }
    });
  } catch (err) {
    console.error("❌ Market Insights Error:", err);
    return res.status(500).json({
      status: "error",
      message: "Server error",
      error: err.message
    });
  }
};

export const analyzeAndSummarizeMeeting = async (req, res) => {
  try {
    const userId = req.user?.id;
    const { id } = req.params; // meeting id
    if (!userId) return res.status(401).json({ message: "Unauthorized" });

    console.log(`📝 Analyze Request for Meeting ID: ${id}`);
    console.log("📝 Request Body:", JSON.stringify(req.body, null, 2));

    const { text, transcript, languageCode } = req.body || {};
    const contentToSummarize = text || transcript;

    if (
      !contentToSummarize ||
      typeof contentToSummarize !== "string" ||
      contentToSummarize.trim().length === 0
    ) {
      return res.status(400).json({ message: "Missing text to summarize" });
    }

    // Ensure meeting exists and belongs to user
    const meeting = await getMeetingByIdDb(id, userId);
    if (!meeting) return res.status(404).json({ message: "Meeting not found" });

    const prompt = `Summarize the following text in ${languageCode || "English"
      }. Return ONLY the summary text, no extra conversational filler.\n\nText:\n${contentToSummarize}`;

    let summary = null;

    // 1. Try Gemini
    try {
      const genAI = new GoogleGenerativeAI(process.env.GEMINI_API_KEY);
      const model = genAI.getGenerativeModel({ model: "gemini-2.5-flash" });
      const result = await model.generateContent(prompt);
      summary = result.response.text();
      console.log("✅ Gemini summary success");
    } catch (geminiErr) {
      console.warn(
        "⚠️ Gemini failed, switching to OpenAI...",
        geminiErr.message
      );
      // 2. Fallback to OpenAI
      try {
        summary = await askOpenAI(
          prompt,
          "You are a helpful assistant that summarizes text."
        );
        console.log("✅ OpenAI summary success");
      } catch (openAiErr) {
        console.error("❌ OpenAI also failed:", openAiErr.message);
        return res
          .status(500)
          .json({ message: "Failed to summarize text with both AI providers" });
      }
    }

    if (!summary) {
      return res.status(500).json({ message: "Failed to generate summary" });
    }

    const updated = await updateMeetingDb(id, userId, {
      description: summary,
    });
    if (!updated) return res.status(404).json({ message: "Not found" });

    return res.status(200).json({
      status: "success",
      message: "Analyzed and updated meeting",
      data: {
        analysis: {
          summary: summary,
          title: null // derivedTitle is not generated yet, can be null
        },
        meeting: toApiMeeting(updated),
      },
    });
  } catch (err) {
    console.error(err);
    return res.status(500).json({ status: "error", message: "Server error" });
  }
};

export const transcribeMeetingAudio = async (req, res) => {
  try {
    const userId = req.user?.id;
    const { id } = req.params;
    if (!userId) return res.status(401).json({ message: "Unauthorized" });

    console.log(`🎤 Transcribe Audio Request for Meeting ID: ${id}`);

    const meeting = await getMeetingByIdDb(id, userId);
    if (!meeting) return res.status(404).json({ message: "Meeting not found" });

    if (!req.file) {
      return res.status(400).json({ message: "No audio file provided" });
    }

    const audioFilePath = req.file.path;
    console.log(`📁 Audio file path: ${audioFilePath}`);

    const { transcribeAudio } = await import("../utils/openaiHelper.js");

    let transcript;
    try {
      transcript = await transcribeAudio(audioFilePath, "vi");
      console.log(`✅ Transcription success, length: ${transcript.length} chars`);
    } catch (transcribeErr) {
      console.error("❌ Transcription failed:", transcribeErr.message);

      const fs = await import("fs");
      fs.unlinkSync(audioFilePath);

      return res.status(500).json({
        status: "error",
        message: "Failed to transcribe audio",
        error: transcribeErr.message
      });
    }

    const updated = await updateMeetingDb(id, userId, {
      file_path: transcript,
    });

    const fs = await import("fs");
    fs.unlinkSync(audioFilePath);

    if (!updated) return res.status(404).json({ message: "Not found" });

    invalidateDashboardCache(userId);

    return res.status(200).json({
      status: "success",
      message: "Audio transcribed successfully",
      data: {
        transcript: transcript,
        meeting: toApiMeeting(updated),
      },
    });
  } catch (err) {
    console.error("❌ Transcribe error:", err);

    if (req.file?.path) {
      try {
        const fs = await import("fs");
        fs.unlinkSync(req.file.path);
      } catch (cleanupErr) {
        console.error("Failed to clean up file:", cleanupErr.message);
      }
    }

    return res.status(500).json({ status: "error", message: "Server error" });
  }
};

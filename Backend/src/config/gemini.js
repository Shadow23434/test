// import dotenv from "dotenv";
import { GoogleGenerativeAI } from "@google/generative-ai";
// dotenv.config();

export const genAI = new GoogleGenerativeAI({
  apiKey: process.env.GEMINI_API_KEY, // bạn cần khai báo trong .env
});

import { GoogleGenerativeAI } from "@google/generative-ai";

// ✅ Lấy API key
const genAI = new GoogleGenerativeAI("AIzaSyD81pGV2L9LSAZtT7FQEqdFsGLjt9G5EYg");

// ✅ Khởi tạo model
const model = genAI.getGenerativeModel({ model: "gemini-2.5-flash" });

// ✅ Hàm làm sạch JSON (dùng khi cần)
function cleanGeminiResponse(text) {
  if (!text || typeof text !== "string") return text;
  let cleaned = text.trim();
  cleaned = cleaned
    .replace(/^```json/, "")
    .replace(/^```/, "")
    .replace(/```$/, "");
  cleaned = cleaned.replace(/^`|`$/g, "");
  const start = cleaned.indexOf("{");
  const end = cleaned.lastIndexOf("}");
  if (start !== -1 && end !== -1) cleaned = cleaned.slice(start, end + 1);
  return cleaned.trim();
}

// ✅ Hàm test
async function testGemini() {
  try {
    console.log("🚀 Đang gọi Gemini...");
    const prompt = "Hãy viết một câu chào đơn giản bằng tiếng Việt.";
    const result = await model.generateContent(prompt);
    const text = result.response.text();

    console.log("✅ Phản hồi từ Gemini:");
    console.log(text);

    // 🧪 Nếu bạn muốn test JSON, hãy bật khối này:

    const jsonPrompt = 'Hãy trả về JSON dạng {"hello": "xin chào"}';
    const jsonResult = await model.generateContent(jsonPrompt);
    const jsonText = cleanGeminiResponse(jsonResult.response.text());
    console.log("✅ JSON parse thành công:", JSON.parse(jsonText));
  } catch (error) {
    console.error("❌ Lỗi khi gọi Gemini:", error);
  }
}

// ✅ Chạy thử
testGemini();

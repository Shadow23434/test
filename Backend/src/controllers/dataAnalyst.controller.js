import multer from "multer";
import fs from "fs";
import XLSX from "xlsx";
// ========== AWS IMPORTS (COMMENTED OUT - Đang hết AWS quota) ==========
import { uploadToS3 } from "../utils/s3Upload.js";
import {
  cleanDataWithAWS,
  getCleanedOutputFromS3,
} from "../utils/dataCleaner.js";
import { ListObjectsV2Command, S3Client } from "@aws-sdk/client-s3";
import { DescribeJobRunCommand } from "@aws-sdk/client-databrew";
import { dataBrewClient } from "../config/aws.js";
// ========== END AWS IMPORTS ==========
import DataAnalyst from "../models/dataAnalyst.model.js";
import { GoogleGenerativeAI } from "@google/generative-ai";
import { askOpenAI } from "../utils/openaiHelper.js";

const upload = multer({ dest: "uploads/" });

// 🧩 Hàm tiện ích
function cleanGeminiResponse(text) {
  if (!text || typeof text !== "string") return text;
  let cleaned = text.trim();

  // Remove markdown code blocks
  cleaned = cleaned
    .replace(/^```json\n?/, "")
    .replace(/^```\n?/, "")
    .replace(/\n?```$/, "");

  // Remove backticks
  cleaned = cleaned.replace(/^`+|`+$/g, "");

  // Extract JSON object
  const start = cleaned.indexOf("{");
  const end = cleaned.lastIndexOf("}");
  if (start !== -1 && end !== -1) {
    cleaned = cleaned.slice(start, end + 1);
  }

  // Fix newlines inside JSON strings (chuyển \n thành \\n)
  // Tìm tất cả string values và escape newlines
  cleaned = cleaned.replace(
    /"([^"]*)"(\s*:\s*)"([^"]*)"/g,
    (match, key, colon, value) => {
      // Escape newlines trong value
      const escapedValue = value.replace(/\n/g, "\\n").replace(/\r/g, "");
      return `"${key}"${colon}"${escapedValue}"`;
    }
  );

  // Remove trailing commas before closing brackets (invalid JSON)
  cleaned = cleaned.replace(/,(\s*[}\]])/g, "$1");

  // Remove any remaining literal newlines that might break JSON
  cleaned = cleaned.replace(/\n/g, " ").replace(/\r/g, "");

  return cleaned.trim();
}

async function waitForDataBrewJob(jobName, runId) {
  while (true) {
    const res = await dataBrewClient.send(
      new DescribeJobRunCommand({ Name: jobName, RunId: runId })
    );
    const state = res?.State;
    console.log("📊 Job status:", state);

    if (state === "SUCCEEDED") return res;
    if (state === "FAILED" || state === "STOPPED")
      throw new Error(`❌ Job thất bại: ${state}`);

    await new Promise((resolve) => setTimeout(resolve, 10000)); // chờ 10s
  }
}

// ========== AWS FUNCTION (COMMENTED OUT - Đang hết AWS quota) ==========

async function getLatestCleanedFile(bucket, prefix = "datn-jobs_") {
  const s3 = new S3Client({
    region: process.env.AWS_REGION,
    credentials: {
      accessKeyId: process.env.AWS_ACCESS_KEY_ID,
      secretAccessKey: process.env.AWS_SECRET_ACCESS_KEY,
    },
  });

  const command = new ListObjectsV2Command({ Bucket: bucket, Prefix: prefix });
  const res = await s3.send(command);
  if (!res.Contents?.length)
    throw new Error("Không tìm thấy file sạch trong S3");
  const latest = res.Contents.sort(
    (a, b) => b.LastModified - a.LastModified
  )[0];
  console.log("📄 Latest cleaned file:", latest.Key);
  return latest.Key;
}

// ========== END AWS FUNCTION ==========

export const uploadCleanAndAnalyze = [
  upload.single("file"),
  async (req, res) => {
    try {
      if (!req.file)
        return res.status(400).json({ message: "File Excel là bắt buộc" });

      const userId = req.user?.id || "anonymous";
      console.log("📂 Bắt đầu xử lý:", req.file.originalname);

      // � 1️⃣ Đọc file trực tiếp (bỏ qua AWS cleaning)
      console.log("📖 Reading file directly...");
      const workbook = XLSX.readFile(req.file.path);
      const sheet = workbook.Sheets[workbook.SheetNames[0]];
      const rows = XLSX.utils.sheet_to_json(sheet, { defval: null });

      if (!rows.length) {
        fs.unlinkSync(req.file.path);
        return res
          .status(400)
          .json({ message: "File trống hoặc lỗi định dạng" });
      }

      console.log(`✅ Đọc được ${rows.length} rows`);
      // const cleanedFilePath = req.file.path; // Dùng file gốc làm "cleaned file"
      const s3Path = await uploadToS3(req.file);
      console.log("📤 Uploaded file to S3:", s3Path);
      // ========== AWS MODE (COMMENTED OUT - Đang hết AWS quota) ==========
      const jobName = process.env.AWS_DATABREW_JOB;
      const jobRun = await cleanDataWithAWS(jobName);
      await waitForDataBrewJob(jobName, jobRun.RunId);

      const bucket = process.env.AWS_S3_BUCKET;
      const cleanedKey = await getLatestCleanedFile(bucket);
      const cleanedData = await getCleanedOutputFromS3(bucket, cleanedKey);

      // 💾 Lưu file sạch về local
      const cleanedFilePath = `uploads/${Date.now()}_cleaned.csv`;
      fs.writeFileSync(cleanedFilePath, cleanedData);
      console.log("✅ File sạch local:", cleanedFilePath);

      // 📊 Đọc file sạch
      const workbookCleaned = XLSX.readFile(cleanedFilePath);
      const sheetCleaned =
        workbookCleaned.Sheets[workbookCleaned.SheetNames[0]];
      const rowsCleaned = XLSX.utils.sheet_to_json(sheetCleaned, {
        defval: null,
      });

      if (!rowsCleaned.length)
        return res.status(400).json({ message: "File sạch trống hoặc lỗi." });

      // ========== END AWS MODE ==========

      // 📊 2️⃣ Tính toán summary
      const headers = Object.keys(rows[0]);
      const numericSummary = {};
      for (const key of headers) {
        const nums = rows
          .map((r) => parseFloat(r[key]))
          .filter((v) => !isNaN(v));
        if (nums.length) {
          numericSummary[key] = {
            count: nums.length,
            mean: (nums.reduce((a, b) => a + b, 0) / nums.length).toFixed(2),
            min: Math.min(...nums),
            max: Math.max(...nums),
          };
        }
      }

      // 🧠 5️⃣ Gọi Gemini để phân tích & tạo biểu đồ
      const genAI = new GoogleGenerativeAI(process.env.GEMINI_API_KEY);
      const model = genAI.getGenerativeModel({ model: "gemini-2.5-flash" });

      // Giới hạn data để tránh token limit
      const MAX_ROWS = 100; // Chỉ gửi 100 rows đầu
      const sampleRows = rows.slice(0, MAX_ROWS);
      const dataPreview = {
        total_rows: rows.length,
        sample_rows: sampleRows,
        headers: headers,
        numeric_summary: numericSummary,
      };

      const prompt = `
      Bạn là chuyên gia phân tích dữ liệu chuyên nghiệp. Phân tích dataset CHI TIẾT và TRẢ VỀ JSON HỢP LỆ bằng TIẾNG VIỆT.
      
      Dataset có ${rows.length} rows với các trường:
      ${JSON.stringify(headers)}
      
      Thống kê số liệu CHI TIẾT:
      ${JSON.stringify(numericSummary, null, 2)}
      
      Dữ liệu mẫu (${sampleRows.length} rows đầu tiên):
      ${JSON.stringify(sampleRows.slice(0, 20), null, 2)}
      
      YÊU CẦU PHÂN TÍCH:
      1. Phân tích TẤT CẢ các trường: ${headers.join(", ")}
      2. Xác định trường THỜI GIAN: Tìm trường có tên chứa Date, Time, Ngày, Tháng, Năm, Month, Year, Day, Created, Updated...
      3. Tạo 2 BIỂU ĐỒ:
         - Biểu đồ chính (main_chart): Dùng type "bar" hoặc "pie" để hiển thị phân bố theo danh mục/nhóm
         - Biểu đồ xu hướng (trend_chart): BẮT BUỘC dùng type "line", y_field PHẢI GIỐNG main_chart, x_field ƯU TIÊN TUYỆT ĐỐI chọn trường THỜI GIAN
      4. Mỗi biểu đồ tối đa 15 data points, sắp xếp hợp lý theo thứ tự thời gian
      5. PHÂN TÍCH CHI TIẾT với số liệu CỤ THỂ từ dataset
      6. ĐƯA RA TARGET/MỤC TIÊU CỤ THỂ, KHÔNG CHUNG CHUNG
      
      TRẢ VỀ JSON SAU (text bằng tiếng Việt, KHÔNG xuống dòng trong string):
      {
        "source": "bán hàng hoặc tài chính hoặc marketing hoặc logistics",
        "all_fields": ${JSON.stringify(headers)},
        "selected_y_field": "tên trường quan trọng nhất (thường là doanh thu, số lượng, giá trị...)",
        "reason": "Lý do chọn trường này - nêu rõ độ biến thiên, tầm quan trọng (1 câu)",
        "main_chart": {
          "type": "bar hoặc pie",
          "title": "Phân tích [y_field] theo [danh mục/nhóm]",
          "x_field": "tên_trường_danh_mục (Category, Product, Region...)",
          "y_field": "tên_trường_số_quan_trọng_nhất",
          "x_label": "Nhãn X (Danh mục, Sản phẩm, Khu vực...)",
          "y_label": "Nhãn Y (có đơn vị: VNĐ, %, kg...)",
          "data": [{"x": "A", "y": 100}, {"x": "B", "y": 200}]
        },
        "trend_chart": {
          "has_time_data": true (nếu có trường thời gian) hoặc false,
          "type": "line",
          "title": "Xu hướng biến động [y_field] theo thời gian",
          "x_field": "PHẢI LÀ TRƯỜNG THỜI GIAN (Date, Month, Year, Time...) - TUYỆT ĐỐI KHÔNG ĐƯỢC dùng Order_ID, ID, STT hay số thứ tự",
          "y_field": "PHẢI GIỐNG HOÀN TOÀN y_field của main_chart",
          "x_label": "Thời gian (Ngày, Tháng, Năm...)",
          "y_label": "PHẢI GIỐNG HOÀN TOÀN y_label của main_chart",
          "data": [
            {"x": "2024-01-01", "y": 100},
            {"x": "2024-01-02", "y": 120},
            ...
          ] - SẮP XẾP THEO THỨ TỰ THỜI GIAN TỪ CŨ ĐẾN MỚI
        },
        "insight": "PHÂN TÍCH CHI TIẾT (5-7 câu):\\n\\n1. Tổng quan: Nêu tổng số liệu tổng quan (tổng doanh thu, số lượng records...)\\n\\n2. Điểm nổi bật: GIÁ TRỊ CAO NHẤT và THẤP NHẤT cụ thể (vd: Ngày 15/3 đạt 25.5 triệu, cao nhất; Ngày 8/2 chỉ 8.2 triệu)\\n\\n3. So sánh: Tính PHẦN TRĂM chênh lệch giữa cao nhất và trung bình\\n\\n4. Xu hướng theo THỜI GIAN: Mô tả BIẾN ĐỘNG cụ thể (tăng/giảm bao nhiêu % từ đầu tháng đến cuối tháng, từ tuần này sang tuần khác)\\n\\n5. Nguyên nhân: Phân tích KHẢ NĂNG nguyên nhân dựa trên patterns theo thời gian\\n\\n6. Rủi ro: Chỉ ra ĐIỂM BẤT THƯỜNG hoặc rủi ro tiềm ẩn theo timeline",
        "recommendation": "KHUYẾN NGHỊ CỤ THỂ VÀ KẾ HOẠCH HÀNH ĐỘNG (4-5 điểm):\\n\\n✅ Mục tiêu ngắn hạn (1-2 tháng): Đưa ra MỤC TIÊU SỐ cụ thể với TIMELINE rõ ràng (vd: Tăng doanh thu từ 8.2 triệu/ngày lên 12 triệu/ngày trong 6 tuần tới - tăng 46%)\\n\\n✅ Hành động ưu tiên: Đề xuất HÀNH ĐỘNG chi tiết, CỤ THỂ theo timeline (vd: Tuần 1-2: Tăng ngân sách quảng cáo lên 30%, Tuần 3-4: Ra mắt chương trình khuyến mãi)\\n\\n✅ Xử lý khẩn cấp: Nếu có vấn đề cần giải quyết GẤP, nêu rõ DEADLINE theo ngày/tuần (vd: Trong 2 tuần tới, cần tăng doanh thu tối thiểu 15%)\\n\\n✅ KPI theo dõi: Đề xuất các CHỈ SỐ cần theo dõi HÀNG NGÀY/TUẦN/THÁNG (vd: Theo dõi doanh thu hàng ngày, growth rate hàng tuần)\\n\\n✅ Kế hoạch dài hạn: Chiến lược 3-6 tháng tới với milestone cụ thể theo tháng"
      }
      
      LƯU Ý CỰC KỲ QUAN TRỌNG: 
      ⚠️ trend_chart.x_field PHẢI LÀ TRƯỜNG THỜI GIAN (Date, Time, Month, Year, Ngày, Tháng...)
      ⚠️ TUYỆT ĐỐI KHÔNG ĐƯỢC dùng Order_ID, ID, STT, hay bất kỳ số thứ tự nào cho trend_chart.x_field
      ⚠️ Nếu dataset có nhiều trường thời gian (Date, Month, Year), ưu tiên theo thứ tự: Date > Month > Year (chi tiết hơn càng tốt)
      ⚠️ trend_chart.data phải sắp xếp theo THỨ TỰ THỜI GIAN từ CŨ đến MỚI (tăng dần)
      ⚠️ Nếu dữ liệu thời gian có nhiều records cùng ngày/tháng, hãy TỔNG HỢP (SUM) giá trị y theo từng ngày/tháng
      - trend_chart.y_field và trend_chart.y_label PHẢI GIỐNG HOÀN TOÀN với main_chart
      - trend_chart BẮT BUỘC phải có type: "line" để hiển thị xu hướng biến động theo thời gian
      - Nếu THỰC SỰ KHÔNG có trường thời gian nào, set "has_time_data": false và dùng Region/Category (KHÔNG dùng ID)
      - TẤT CẢ text phải bằng TIẾNG VIỆT
      - PHẢI TRÍCH DẪN số liệu CỤ THỂ từ dataset (giá trị, phần trăm, tên danh mục...)
      - Insight và Recommendation phải SIÊU CHI TIẾT, CỤ THỂ, CÓ SỐ LIỆU
      - Sử dụng \\n\\n để tạo khoảng cách giữa các đoạn
      - Sử dụng ✅ bullet points cho recommendation
      - data phải sắp xếp hợp lý
      - Chỉ trả về JSON, không thêm text nào khác`;

      let aiText = null;
      let ai = null;
      let geminiError = null;
      try {
        // console.warn("Gemini quá tải, chuyển sang OpenAI...");
        aiText = await askOpenAI(prompt);
        console.log("🤖 OpenAI raw response length:", aiText.length);
        console.log(
          "🤖 OpenAI raw response (first 500):",
          aiText.substring(0, 500)
        );
        console.log(
          "🤖 OpenAI raw response (last 500):",
          aiText.substring(Math.max(0, aiText.length - 500))
        );

        // Clean OpenAI response (có thể có markdown code blocks)
        const cleaned = cleanGeminiResponse(aiText);
        console.log("🧹 Cleaned OpenAI response length:", cleaned.length);
        console.log(
          "🧹 Cleaned OpenAI (first 300):",
          cleaned.substring(0, 300)
        );
        console.log(
          "🧹 Cleaned OpenAI (last 300):",
          cleaned.substring(Math.max(0, cleaned.length - 300))
        );

        try {
          ai = JSON.parse(cleaned);
          console.log("✅ OpenAI JSON parsed successfully");
          console.log(
            "📊 Parsed main_chart:",
            JSON.stringify(ai.main_chart, null, 2)
          );
          console.log(
            "📊 Parsed trend_chart:",
            JSON.stringify(ai.trend_chart, null, 2)
          );
        } catch (e) {
          console.error("❌ JSON parse error:", e.message);
          console.error("❌ Problematic text:", aiText);
          throw new Error(
            "OpenAI trả về không phải JSON hợp lệ: " + aiText.substring(0, 500)
          );
        }
      } catch (err) {
        // Nếu lỗi 503 hoặc model quá tải thì chuyển sang OpenAI
        console.error("❌ Lỗi khi gọi Gemini hoặc parse JSON:", err);
      }

      // 🧾 6️⃣ Lưu DB
      console.log("💾 Saving to database...");

      // Tạo description với thông tin đầy đủ
      const fullDescription = [
        `📊 Tất cả các trường: ${(ai.all_fields || headers).join(", ")}`,
        `🎯 Trường được chọn: ${
          ai.selected_y_field || ai.main_chart?.y_field
        } - ${ai.reason || "Độ biến thiên cao"}`,
        ``,
        `💡 Insight: ${ai.insight || ""}`,
        ``,
        `📌 Recommendation: ${ai.recommendation || ""}`,
      ].join("\n");

      // Lưu cả 2 biểu đồ vào chart_data
      const chartData = {
        main_chart: ai.main_chart,
        trend_chart: ai.trend_chart,
      };

      const record = await DataAnalyst.create({
        user_id: userId,
        filename: req.file.originalname,
        file_path: cleanedFilePath,
        source: ai.source || "unknown",
        status: "done",
        chart_type: ai.main_chart?.type || "bar",
        chart_title: ai.main_chart?.title || "Data Analysis",
        chart_data: chartData,
        description: fullDescription,
        created_at: new Date(),
        updated_at: new Date(),
      });

      console.log("✅ Database record created:", record?.data_id);

      if (!record) {
        throw new Error("Không thể lưu dữ liệu vào database");
      }

      // Log response trước khi gửi về frontend
      console.log(
        "📤 Response main_chart:",
        JSON.stringify(ai.main_chart, null, 2)
      );
      console.log(
        "📤 Response trend_chart:",
        JSON.stringify(ai.trend_chart, null, 2)
      );
      console.log("📤 Response data_id:", record.data_id);

      res.json({
        message: "✅ File đã upload, làm sạch và phân tích thành công",
        data_id: record.data_id,
        all_fields: ai.all_fields || headers,
        selected_field: ai.selected_y_field || ai.main_chart?.y_field,
        reason: ai.reason,
        main_chart: ai.main_chart,
        trend_chart: ai.trend_chart,
        insight: ai.insight,
        recommendation: ai.recommendation,
      });

      fs.unlink(req.file.path, () => {});
    } catch (err) {
      console.error("❌ Lỗi tổng hợp:", err);

      // Xóa file upload nếu có lỗi
      if (req.file?.path) {
        fs.unlink(req.file.path, () => {});
      }

      res.status(500).json({
        success: false,
        message: "Phân tích thất bại",
        error: err.message,
      });
    }
  },
];

export const getAnalyzedData = async (req, res) => {
  try {
    const { data_id } = req.params;

    // ✅ Sử dụng function từ model (raw SQL)
    const record = await DataAnalyst.findById(data_id);

    if (!record)
      return res.status(404).json({ message: "Không tìm thấy dataset này" });

    // Parse chart_data nếu nó là string
    let chartData = record.chart_data;
    if (typeof chartData === "string") {
      try {
        chartData = JSON.parse(chartData);
      } catch (e) {
        console.warn("⚠️ chart_data không phải JSON:", e.message);
        chartData = null;
      }
    }

    console.log(
      "📊 getAnalyzedData - chartData:",
      JSON.stringify(chartData, null, 2)
    );

    // Đọc lại dữ liệu sạch local (nếu file còn tồn tại)
    let rows = [];
    let headers = [];
    if (fs.existsSync(record.file_path)) {
      const workbook = XLSX.readFile(record.file_path);
      const sheet = workbook.Sheets[workbook.SheetNames[0]];
      rows = XLSX.utils.sheet_to_json(sheet, { defval: null });
      headers = Object.keys(rows[0] || {});
    }

    // Parse description để lấy insight và recommendation
    const descLines = (record.description || "").split("\n");
    let insight = "";
    let recommendation = "";
    let isInsight = false;
    let isRecommendation = false;

    for (const line of descLines) {
      if (line.includes("💡 Insight:")) {
        isInsight = true;
        isRecommendation = false;
        insight = line.replace("💡 Insight:", "").trim();
      } else if (line.includes("📌 Recommendation:")) {
        isRecommendation = true;
        isInsight = false;
        recommendation = line.replace("📌 Recommendation:", "").trim();
      } else if (isInsight && line.trim()) {
        insight += "\n" + line;
      } else if (isRecommendation && line.trim()) {
        recommendation += "\n" + line;
      }
    }

    res.json({
      message: "✅ Dữ liệu đã được tải lại thành công",
      data_id: record.data_id,
      filename: record.filename,
      source: record.source,
      // Trả về cả 2 charts
      main_chart: chartData?.main_chart,
      trend_chart: chartData?.trend_chart,
      // Backward compatibility
      chart: chartData?.main_chart || chartData,
      insight: insight,
      recommendation: recommendation,
      description: record.description,
      total_rows: rows.length,
      headers: headers,
      preview: rows.slice(0, 10), // chỉ gửi 10 dòng đầu để client hiển thị nhanh
      created_at: record.created_at,
    });
  } catch (err) {
    console.error("❌ Lỗi khi xem lại dataset:", err);
    res.status(500).json({
      message: "Lỗi khi xem lại dataset",
      error: err.message,
    });
  }
};

/**
 * 🤖 API 2: Hỏi AI về dataset đã được xử lý
 * POST /ask/:data_id
 * body: { question: "Câu hỏi của người dùng" }
 */
export const askAIAboutData = async (req, res) => {
  try {
    const { data_id } = req.params;
    const { question } = req.body;

    if (!question)
      return res.status(400).json({ message: "Thiếu câu hỏi từ client." });

    // ✅ Sử dụng function từ model
    const record = await DataAnalyst.findById(data_id);
    if (!record)
      return res.status(404).json({ message: "Không tìm thấy dataset này." });

    if (!fs.existsSync(record.file_path))
      return res
        .status(404)
        .json({ message: "Không tìm thấy file sạch trên máy chủ." });

    // Đọc lại file sạch local
    const workbook = XLSX.readFile(record.file_path);
    const sheet = workbook.Sheets[workbook.SheetNames[0]];
    const rows = XLSX.utils.sheet_to_json(sheet, { defval: null });

    // Giới hạn dữ liệu nếu quá lớn (tối ưu tốc độ, tránh token limit, vẫn giữ mẫu đa dạng)
    const maxRows =
      rows.length > 40 ? [...rows.slice(0, 20), ...rows.slice(-20)] : rows;

    // Prompt: ép trả về đoạn văn hoặc bullet points, không trả về object JSON
    const prompt = `Bạn là chuyên gia phân tích dữ liệu. Dưới đây là một phần dataset (${
      rows.length
    } dòng, ${Object.keys(rows[0] || {}).length} cột):\n${JSON.stringify(
      maxRows,
      null,
      2
    )}\n\nNgười dùng hỏi: "${question}"\n\nYÊU CẦU TRẢ LỜI:\n- Trả lời bằng tiếng Việt, ngắn gọn, súc tích, dễ hiểu.\n- KHÔNG trả về object JSON, KHÔNG trả về chuỗi JSON, chỉ trả về đoạn văn hoặc bullet points trực tiếp.\n- Nếu là khuyến nghị/hành động, hãy trình bày dạng bullet points (dùng ✅, 🔸, hoặc - ), có timeline (Tuần 1-2, Tháng 1...), KPI rõ ràng, số liệu cụ thể, ví dụ thực tế từ dataset.\n- Nếu là nhận định, hãy nêu rõ số liệu, phần trăm, so sánh, highlight điểm nổi bật, bất thường, rủi ro.\n- Nếu có thể, hãy trích dẫn giá trị cụ thể từ dataset (ví dụ: \"Ngày 15/3 đạt 25.5 triệu, cao nhất; Ngày 8/2 chỉ 8.2 triệu\").\n- Nếu câu hỏi không liên quan dữ liệu, hãy trả lời ngắn gọn.\n\nChỉ trả về phần trả lời, không thêm giải thích, không thêm text thừa.`;

    // Gọi OpenAI helper
    let answer = await askOpenAI(prompt);

    // Nếu AI vẫn trả về object JSON hoặc chuỗi JSON, tự động extract giá trị recommendation/answer hoặc chuyển thành đoạn văn
    try {
      if (
        typeof answer === "string" &&
        (answer.trim().startsWith("{") || answer.trim().startsWith("["))
      ) {
        const parsed = JSON.parse(answer);
        if (parsed.recommendation) answer = parsed.recommendation;
        else if (parsed.answer) answer = parsed.answer;
        else answer = JSON.stringify(parsed);
      }
    } catch (e) {
      // Nếu parse lỗi thì giữ nguyên answer
    }

    res.json({
      message: "✅ Câu trả lời từ AI",
      answer,
    });
  } catch (err) {
    console.error("❌ Lỗi hỏi AI:", err);
    res.status(500).json({
      message: "Không thể trả lời câu hỏi",
      error: err.message,
    });
  }
};

// 📃 API 3: Liệt kê dataset theo user và ngày tạo (YYYY-MM-DD)
export const listUserDataByDate = async (req, res) => {
  try {
    const userId = req.user?.id;
    const { date } = req.query;
    if (!userId) return res.status(401).json({ message: "Unauthorized" });
    if (!date)
      return res
        .status(400)
        .json({ message: "Thiếu tham số date (YYYY-MM-DD)" });

    // Truy vấn trực tiếp để lọc theo ngày (bỏ phần giờ phút)
    const result = await DataAnalyst.findAllByUserAndDate(userId, String(date));

    return res.status(200).json({
      status: "success",
      data: result.map((r) => ({
        data_id: r.data_id,
        filename: r.filename,
        created_at: r.created_at,
        chart_title: r.chart_title,
      })),
    });
  } catch (err) {
    console.error("❌ Lỗi listUserDataByDate:", err);
    return res.status(500).json({ message: "Lỗi máy chủ", error: err.message });
  }
};

// 📃 API 4: Lấy tất cả các phân tích của user (để xem lại biểu đồ)
export const getAllUserAnalyses = async (req, res) => {
  try {
    const userId = req.user?.id;
    if (!userId) return res.status(401).json({ message: "Unauthorized" });

    const analyses = await DataAnalyst.findByUserId(userId);

    return res.status(200).json({
      status: "success",
      total: analyses.length,
      data: analyses.map((r) => ({
        data_id: r.data_id,
        filename: r.filename,
        source: r.source,
        chart_type: r.chart_type,
        chart_title: r.chart_title,
        description: r.description,
        created_at: r.created_at,
        // Không trả chart_data ở đây để giảm payload, client gọi GET /data/:data_id để lấy chi tiết
      })),
    });
  } catch (err) {
    console.error("❌ Lỗi getAllUserAnalyses:", err);
    return res.status(500).json({ message: "Lỗi máy chủ", error: err.message });
  }
};

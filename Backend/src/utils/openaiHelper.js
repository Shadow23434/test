import OpenAI from "openai";

const openai = new OpenAI({ apiKey: process.env.OPENAI_API_KEY });

export async function askOpenAI(
  prompt,
  systemPrompt = "Bạn là chuyên gia phân tích dữ liệu, trả lời ngắn gọn, rõ ràng, trả về JSON đúng định dạng yêu cầu.",
  maxTokens = 2000
) {
  const completion = await openai.chat.completions.create({
    model: "gpt-4o",
    messages: [
      {
        role: "system",
        content: systemPrompt,
      },
      { role: "user", content: prompt },
    ],
    temperature: 0.7,
    max_tokens: maxTokens,
  });
  return completion.choices[0].message.content;
}

export async function transcribeAudio(audioFilePath, language = "vi") {
  const fs = await import("fs");
  const audioFile = fs.createReadStream(audioFilePath);

  const transcription = await openai.audio.transcriptions.create({
    file: audioFile,
    model: "whisper-1",
    language: language, // "vi" for Vietnamese, "en" for English
    response_format: "json",
  });

  return transcription.text;
}

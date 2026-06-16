import { StartJobRunCommand } from "@aws-sdk/client-databrew";
import { S3Client, GetObjectCommand } from "@aws-sdk/client-s3";
import { dataBrewClient } from "../config/aws.js";
import dotenv from "dotenv";

dotenv.config();

// 🪣 Khởi tạo S3 Client
const s3 = new S3Client({
  region: process.env.AWS_REGION,
  credentials: {
    accessKeyId: process.env.AWS_ACCESS_KEY_ID,
    secretAccessKey: process.env.AWS_SECRET_ACCESS_KEY,
  },
});

export const cleanDataWithAWS = async (jobName) => {
  const command = new StartJobRunCommand({ Name: jobName });
  const response = await dataBrewClient.send(command);
  return response; // chứa JobRunId
};

export const getCleanedOutputFromS3 = async (bucket, key) => {
  const command = new GetObjectCommand({ Bucket: bucket, Key: key });
  const response = await s3.send(command);
  const data = await streamToString(response.Body);
  return data;
};

const streamToString = (stream) =>
  new Promise((resolve, reject) => {
    const chunks = [];
    stream.on("data", (chunk) => chunks.push(chunk));
    stream.on("error", reject);
    stream.on("end", () => resolve(Buffer.concat(chunks).toString("utf-8")));
  });

import fs from "fs";
import path from "path";
import { PutObjectCommand } from "@aws-sdk/client-s3";
import { s3Client } from "../config/aws.js";

export const uploadToS3 = async (file) => {
  const fileStream = fs.createReadStream(file.path);

  const uploadParams = {
    Bucket: process.env.AWS_S3_BUCKET,
    Key: `uploads/${Date.now()}_${path.basename(file.originalname)}`,
    Body: fileStream,
    ContentType: file.mimetype,
  };

  await s3Client.send(new PutObjectCommand(uploadParams));
  return `s3://${process.env.AWS_S3_BUCKET}/${uploadParams.Key}`;
};

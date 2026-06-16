import fs from "fs";
import path from "path";
import db from "./src/config/db.js";
import { fileURLToPath } from "url";

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const runMigration = async () => {
  try {
    const migrationPath = path.join(
      __dirname,
      "migrations",
      "001_webhook_schema.sql",
    );
    const sql = fs.readFileSync(migrationPath, "utf8");
    console.log("Running migration...");
    await db.query(sql);
    console.log("Migration completed successfully!");
    process.exit(0);
  } catch (error) {
    console.error("Migration failed:", error);
    process.exit(1);
  }
};

runMigration();

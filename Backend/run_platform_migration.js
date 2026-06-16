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
      "add_platform_column.sql"
    );
    const sql = fs.readFileSync(migrationPath, "utf8");
    console.log("Running platform column migration...");
    await db.query(sql);
    console.log("Migration completed successfully!");

    // Verify columns were added
    const result = await db.query(`
      SELECT column_name, data_type
      FROM information_schema.columns
      WHERE table_name = 'employees'
      ORDER BY ordinal_position
    `);
    console.log("\nEmployees table schema:");
    console.table(result.rows);

    process.exit(0);
  } catch (error) {
    console.error("Migration failed:", error);
    process.exit(1);
  }
};

runMigration();
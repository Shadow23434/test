import pool from "../config/db.js";

const updateSchema = async () => {
    try {
        console.log("Updating email schema...");
        await pool.query(`
      ALTER TABLE emails 
      ADD COLUMN IF NOT EXISTS received_at TIMESTAMP,
      ADD COLUMN IF NOT EXISTS sender VARCHAR(255),
      ADD COLUMN IF NOT EXISTS subject TEXT,
      ADD COLUMN IF NOT EXISTS link TEXT;
    `);
        console.log("Schema updated successfully");
    } catch (error) {
        console.error("Error updating schema:", error);
    } finally {
        await pool.end();
        process.exit();
    }
};

updateSchema();

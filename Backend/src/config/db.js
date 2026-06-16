import pkg from "pg";
import dotenv from "dotenv";

dotenv.config();

const { Pool } = pkg;

const pool = new Pool({
  connectionString: process.env.DATABASE_URL,
  max: 20,
  idleTimeoutMillis: 300000, // 5 phút
  connectionTimeoutMillis: 10000, // 10 giây để tạo connection
  query_timeout: 600000, // 10 phút timeout cho query
  statement_timeout: 600000, // 10 phút timeout cho statement
});

// Set timezone to UTC for all connections to ensure consistent timestamp handling
pool.on('connect', (client) => {
  client.query("SET timezone = 'UTC'");
});

export default pool;


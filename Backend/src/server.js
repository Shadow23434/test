import app from "./app.js";

const PORT = process.env.PORT || 5000;

const server = app.listen(PORT, () => {
  console.log(`✅ Server is running on port ${PORT}`);
});

// Tăng timeout lên 10 phút (600 giây) để xử lý AWS DataBrew và AI
// Mặc định Node.js timeout là 2 phút (120 giây)
server.timeout = 600000; // 10 phút = 600,000 ms
server.keepAliveTimeout = 610000; // Cao hơn timeout một chút
server.headersTimeout = 620000; // Cao hơn keepAliveTimeout

console.log(`⏱️  Server timeout set to ${server.timeout / 1000} seconds`);

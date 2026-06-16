import express from "express";
import dotenv from "dotenv";
import cookieParser from "cookie-parser"; // <--- thêm dòng này
import authRoutes from "./routes/auth.routes.js";
import meetingsRoutes from "./routes/meetings.routes.js";
import swaggerUi from "swagger-ui-express";
import swaggerSpec from "./docs/swagger.js";
import dataAnalystRoutes from "./routes/dataAnalyst.routes.js";
import dashboardRoutes from "./routes/dashboard.routes.js";
import gmailRoutes from "./routes/gmail.routes.js";
import platformRoutes from "./routes/platform.routes.js";
import taskRoutes from "./routes/task.routes.js";
import employeeRoutes from "./routes/employee.routes.js";

import webhookRoutes from "./routes/webhook.routes.js";
import requestRoutes from "./routes/request.routes.js";
import responseRoutes from "./routes/response.routes.js";
import botConfigRoutes from "./routes/botConfig.routes.js";

dotenv.config();
const app = express();

app.use(express.json());
app.use(express.urlencoded({ extended: true }));
app.use(cookieParser());

app.use((req, res, next) => {
  const allowedOrigins = [
    "http://localhost:3000",
    "http://localhost:8080",
    "http://localhost:8081",
    "https://datn.tedux.vn",
  ];
  const origin = req.headers.origin;
  if (origin && allowedOrigins.includes(origin)) {
    res.header("Access-Control-Allow-Origin", origin);
  }
  res.header("Vary", "Origin");
  res.header("Access-Control-Allow-Credentials", "true");
  res.header(
    "Access-Control-Allow-Headers",
    "Content-Type, Authorization, X-Requested-With"
  );
  res.header(
    "Access-Control-Allow-Methods",
    "GET,POST,PUT,DELETE,OPTIONS,PATCH"
  );
  if (req.method === "OPTIONS") return res.sendStatus(204);
  next();
});

app.use("/api/auth", authRoutes);
app.use("/api/data-analyst", dataAnalystRoutes);
app.use("/api/meetings", meetingsRoutes);
app.use("/api/dashboard", dashboardRoutes);
app.use("/api/gmail", gmailRoutes);
app.use("/api/platform", platformRoutes);
app.use("/api/tasks", taskRoutes);
app.use("/api/employees", employeeRoutes);
app.use("/api", webhookRoutes);
app.use("/api/requests", requestRoutes);
app.use("/api/responses", responseRoutes);
app.use("/api/bot-config", botConfigRoutes);
app.use("/api/docs", swaggerUi.serve, swaggerUi.setup(swaggerSpec));

export default app;

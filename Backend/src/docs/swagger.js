const swaggerSpec = {
  openapi: "3.0.3",
  info: {
    title: "AutoCEO Backend API",
    version: "1.0.1",
    description: "API documentation for authentication, meetings management and analysis",
  },
  servers: [
    { url: "http://localhost:3000", description: "Local" },
  ],
  components: {
    securitySchemes: {
      cookieAuth: {
        type: "apiKey",
        in: "cookie",
        name: "accessToken",
      },
    },
    schemas: {
      Pagination: {
        type: "object",
        properties: {
          page: { type: "integer", example: 1 },
          pageSize: { type: "integer", example: 20 },
          total: { type: "integer", example: 42 },
        },
      },
      Meeting: {
        type: "object",
        properties: {
          meeting_id: { type: "string", format: "uuid" },
          user_id: { type: "string", format: "uuid" },
          meeting_date: { type: "string", format: "date-time", nullable: true },
          file_path: { type: "string", nullable: true },
          description: { type: "string", nullable: true },
          created_at: { type: "string", format: "date-time" },
          updated_at: { type: "string", format: "date-time" },
          titile: { type: "string", nullable: true, description: "Title (DB column name)" },
        },
      },
      MeetingCreate: {
        type: "object",
        properties: {
          meeting_date: { type: "string", format: "date-time", nullable: true },
          file_path: { type: "string", nullable: true },
          description: { type: "string", nullable: true },
          title: { type: "string", nullable: true },
        },
        required: [],
      },
      MeetingUpdate: {
        type: "object",
        properties: {
          meeting_date: { type: "string", format: "date-time", nullable: true },
          file_path: { type: "string", nullable: true },
          description: { type: "string", nullable: true },
          title: { type: "string", nullable: true },
        },
      },
      InsightsRequest: {
        type: "object",
        properties: {
          topic: { type: "string" },
          industry: { type: "string" },
          timeframe: { type: "string" },
        },
      },
      AnalyzeRequest: {
        type: "object",
        properties: {
          transcript: { type: "string" },
          language: { type: "string", example: "vi" },
          options: { type: "object", additionalProperties: true },
        },
        required: ["transcript"],
      },
      RegisterRequest: {
        type: "object",
        properties: {
          gmail: { type: "string", format: "email" },
          password: { type: "string", minLength: 8 },
          fullName: { type: "string" },
          phone: { type: "string" },
          date: { type: "string", format: "date" },
        },
        required: ["gmail", "password", "fullName"],
      },
      LoginRequest: {
        type: "object",
        properties: {
          gmail: { type: "string", format: "email" },
          password: { type: "string" },
        },
        required: ["gmail", "password"],
      },
      UpdateProfileRequest: {
        type: "object",
        properties: {
          username: { type: "string" },
          date: { type: "string", format: "date" },
          phone: { type: "string" },
        },
      },
      ChangePasswordRequest: {
        type: "object",
        properties: {
          oldPassword: { type: "string" },
          newPassword: { type: "string", minLength: 8 },
          confirmPassword: { type: "string" },
        },
        required: ["oldPassword", "newPassword", "confirmPassword"],
      },
      UpdateEmailRequest: {
        type: "object",
        properties: {
          newEmail: { type: "string", format: "email" },
        },
        required: ["newEmail"],
      },
      VerifyEmailRequest: {
        type: "object",
        properties: {
          client_id: { type: "string" },
          client_secret: { type: "string" },
        },
        required: ["client_id", "client_secret"],
      },
      ForgotPasswordRequest: {
        type: "object",
        properties: {
          gmail: { type: "string", format: "email" },
        },
        required: ["gmail"],
      },
      RefreshTokenRequest: {
        type: "object",
        properties: {
          refreshToken: { type: "string", description: "Refresh token từ response login" },
        },
        required: ["refreshToken"],
      },
    },
  },
  security: [{ cookieAuth: [] }],
  tags: [
    { name: "Auth", description: "Authentication and user management" },
    { name: "Meetings", description: "Meeting management and analysis" },
  ],
  paths: {
    "/api/auth/register": {
      post: {
        tags: ["Auth"],
        summary: "Register new user",
        security: [],
        requestBody: {
          required: true,
          content: {
            "application/json": { schema: { $ref: "#/components/schemas/RegisterRequest" } },
          },
        },
        responses: {
          201: { description: "Created" },
          400: { description: "Bad request" },
        },
      },
    },
    "/api/auth/login": {
      post: {
        tags: ["Auth"],
        summary: "Login user",
        security: [],
        requestBody: {
          required: true,
          content: {
            "application/json": { schema: { $ref: "#/components/schemas/LoginRequest" } },
          },
        },
        responses: {
          200: { description: "OK - sets accessToken and refreshToken cookies" },
          400: { description: "Bad request" },
        },
      },
    },
    "/api/auth/refresh": {
      post: {
        tags: ["Auth"],
        summary: "Refresh access token",
        description: "Support cả Web (dùng cookie) và Mobile (dùng request body). Mobile cần gửi refreshToken trong body.",
        security: [],
        requestBody: {
          required: false,
          description: "Optional - Mobile gửi refreshToken trong body, Web dùng cookie tự động",
          content: {
            "application/json": { schema: { $ref: "#/components/schemas/RefreshTokenRequest" } },
          },
        },
        responses: {
          200: { 
            description: "OK - refreshes accessToken cookie và trả tokens trong data",
            content: {
              "application/json": {
                schema: {
                  type: "object",
                  properties: {
                    status: { type: "string", example: "success" },
                    message: { type: "string", example: "Access token refreshed successfully" },
                    data: {
                      type: "object",
                      properties: {
                        accessToken: { type: "string" },
                        refreshToken: { type: "string" },
                      },
                    },
                  },
                },
              },
            },
          },
          401: { description: "Unauthorized - không tìm thấy refresh token" },
          403: { description: "Forbidden - refresh token không hợp lệ hoặc đã hết hạn" },
        },
      },
    },
    "/api/auth/profile": {
      get: {
        tags: ["Auth"],
        summary: "Get user profile",
        responses: {
          200: { description: "OK" },
          404: { description: "Not found" },
        },
      },
    },
    "/api/auth/updateprofile": {
      post: {
        tags: ["Auth"],
        summary: "Update user profile",
        requestBody: {
          required: true,
          content: {
            "application/json": { schema: { $ref: "#/components/schemas/UpdateProfileRequest" } },
          },
        },
        responses: {
          200: { description: "OK" },
        },
      },
    },
    "/api/auth/changepassword": {
      post: {
        tags: ["Auth"],
        summary: "Change password",
        requestBody: {
          required: true,
          content: {
            "application/json": { schema: { $ref: "#/components/schemas/ChangePasswordRequest" } },
          },
        },
        responses: {
          200: { description: "OK" },
          400: { description: "Bad request" },
        },
      },
    },
    "/api/auth/update-email": {
      post: {
        tags: ["Auth"],
        summary: "Update user email",
        requestBody: {
          required: true,
          content: {
            "application/json": { schema: { $ref: "#/components/schemas/UpdateEmailRequest" } },
          },
        },
        responses: {
          200: { description: "OK" },
          400: { description: "Bad request" },
        },
      },
    },
    "/api/auth/verify-email": {
      post: {
        tags: ["Auth"],
        summary: "Generate Gmail verification URL",
        security: [],
        requestBody: {
          required: true,
          content: {
            "application/json": { schema: { $ref: "#/components/schemas/VerifyEmailRequest" } },
          },
        },
        responses: {
          200: { description: "OK - returns OAuth URL" },
        },
      },
    },
    "/api/auth/verify-email/callback": {
      get: {
        tags: ["Auth"],
        summary: "Gmail OAuth callback (handled by Google redirect)",
        security: [],
        parameters: [
          { name: "code", in: "query", required: true, schema: { type: "string" } },
          { name: "state", in: "query", required: true, schema: { type: "string" } },
        ],
        responses: {
          200: { description: "OK - verification complete" },
        },
      },
    },
    "/api/auth/forgot-password": {
      post: {
        tags: ["Auth"],
        summary: "Reset password via email",
        security: [],
        requestBody: {
          required: true,
          content: {
            "application/json": { schema: { $ref: "#/components/schemas/ForgotPasswordRequest" } },
          },
        },
        responses: {
          200: { description: "OK - email sent" },
          404: { description: "Not found" },
        },
      },
    },
    "/api/auth/google/refresh-token": {
      post: {
        tags: ["Auth"],
        summary: "Refresh Google access token",
        responses: {
          200: { description: "OK" },
          404: { description: "Not found" },
        },
      },
    },
    "/api/meetings": {
      get: {
        tags: ["Meetings"],
        summary: "List meetings",
        parameters: [
          { name: "page", in: "query", schema: { type: "integer", minimum: 1 }, required: false },
          { name: "pageSize", in: "query", schema: { type: "integer", minimum: 1, maximum: 100 }, required: false },
          { name: "q", in: "query", schema: { type: "string" }, required: false },
        ],
        responses: {
          200: {
            description: "OK",
            content: {
              "application/json": {
                schema: {
                  type: "object",
                  properties: {
                    status: { type: "string" },
                    data: { type: "array", items: { $ref: "#/components/schemas/Meeting" } },
                    pagination: { $ref: "#/components/schemas/Pagination" },
                  },
                },
              },
            },
          },
        },
      },
      post: {
        tags: ["Meetings"],
        summary: "Create meeting",
        requestBody: {
          required: true,
          content: {
            "application/json": { schema: { $ref: "#/components/schemas/MeetingCreate" } },
          },
        },
        responses: {
          201: {
            description: "Created",
            content: {
              "application/json": {
                schema: {
                  type: "object",
                  properties: {
                    status: { type: "string" },
                    message: { type: "string" },
                    data: { $ref: "#/components/schemas/Meeting" },
                  },
                },
              },
            },
          },
        },
      },
    },
    "/api/meetings/{id}": {
      get: {
        tags: ["Meetings"],
        summary: "Get meeting by id",
        parameters: [
          { name: "id", in: "path", required: true, schema: { type: "string", format: "uuid" } },
        ],
        responses: {
          200: { description: "OK", content: { "application/json": { schema: { type: "object", properties: { status: { type: "string" }, data: { $ref: "#/components/schemas/Meeting" } } } } } },
          404: { description: "Not found" },
        },
      },
      put: {
        tags: ["Meetings"],
        summary: "Update meeting",
        parameters: [
          { name: "id", in: "path", required: true, schema: { type: "string", format: "uuid" } },
        ],
        requestBody: {
          required: true,
          content: {
            "application/json": { schema: { $ref: "#/components/schemas/MeetingUpdate" } },
          },
        },
        responses: {
          200: { description: "OK", content: { "application/json": { schema: { type: "object", properties: { status: { type: "string" }, data: { $ref: "#/components/schemas/Meeting" } } } } } },
          404: { description: "Not found" },
        },
      },
      delete: {
        tags: ["Meetings"],
        summary: "Delete meeting",
        parameters: [
          { name: "id", in: "path", required: true, schema: { type: "string", format: "uuid" } },
        ],
        responses: {
          200: { description: "OK", content: { "application/json": { schema: { type: "object", properties: { status: { type: "string" }, data: { $ref: "#/components/schemas/Meeting" } } } } } },
          404: { description: "Not found" },
        },
      },
    },
    "/api/meetings/{id}/insights": {
      post: {
        tags: ["Meetings"],
        summary: "Get market insights (proxy)",
        parameters: [
          { name: "id", in: "path", required: true, schema: { type: "string", format: "uuid" } },
        ],
        requestBody: {
          required: false,
          content: {
            "application/json": { schema: { $ref: "#/components/schemas/InsightsRequest" } },
          },
        },
        responses: {
          200: { description: "OK" },
        },
      },
    },
    "/api/meetings/{id}/analyze": {
      post: {
        tags: ["Meetings"],
        summary: "Analyze transcript and update meeting",
        parameters: [
          { name: "id", in: "path", required: true, schema: { type: "string", format: "uuid" } },
        ],
        requestBody: {
          required: true,
          content: {
            "application/json": { schema: { $ref: "#/components/schemas/AnalyzeRequest" } },
          },
        },
        responses: {
          200: { description: "OK" },
        },
      },
    },
  },
};

export default swaggerSpec;



const swaggerJsdoc = require('swagger-jsdoc');

const options = {
  definition: {
    openapi: '3.0.0',
    info: {
      title: 'AutoCEO API Documentation',
      version: '1.0.0',
      description: 'API documentation for AutoCEO project',
    },
    servers: [
      {
        url: 'http://localhost:3000',
        description: 'Development server',
      },
    ],
    components: {
      securitySchemes: {
        bearerAuth: {
          type: 'http',
          scheme: 'bearer',
          bearerFormat: 'JWT'
        }
      },
      schemas: {
        GmailAuthUrl: {
          type: 'object',
          properties: {
            authUrl: {
              type: 'string',
              description: 'URL xác thực Gmail OAuth2',
              example: 'https://accounts.google.com/o/oauth2/auth?client_id=...'
            },
            state: {
              type: 'string',
              description: 'Token state ngẫu nhiên',
              example: 'RANDOM_STATE_U001'
            }
          }
        },
        GmailCallback: {
          type: 'object',
          required: ['authorizationCode', 'state', 'userId'],
          properties: {
            authorizationCode: {
              type: 'string',
              description: 'Authorization code từ Google',
              example: '4/P7q7W91a-oMsCeLvIaQm6bTrgtp7'
            },
            state: {
              type: 'string',
              description: 'Token state đã nhận từ bước trước',
              example: 'RANDOM_STATE_U001'
            },
            userId: {
              type: 'string',
              description: 'ID của user',
              example: 'U001'
            }
          }
        },
        GmailConnection: {
          type: 'object',
          properties: {
            message: {
              type: 'string',
              example: 'Gmail connected successfully'
            },
            email: {
              type: 'string',
              example: 'user@gmail.com'
            },
            scopes: {
              type: 'array',
              items: {
                type: 'string'
              },
              example: ['https://www.googleapis.com/auth/gmail.readonly']
            },
            tokenExpiry: {
              type: 'string',
              format: 'date-time',
              example: '2025-10-27T15:37:00Z'
            }
          }
        },
        Error: {
          type: 'object',
          properties: {
            error: {
              type: 'string',
              example: 'Error message'
            }
          }
        }
      }
    }
  },
  apis: [
    require('path').join(__dirname, '../routes/gmail.routes.js'),
    require('path').join(__dirname, '../routes/task.routes.js'),
    require('path').join(__dirname, '../routes/notification.routes.js'),
    require('path').join(__dirname, '../routes/response.routes.js')
  ],
};

module.exports = swaggerJsdoc(options);
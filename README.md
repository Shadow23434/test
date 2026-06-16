# AutoCEO - Intelligent Task Management & Automation Platform

<div align="center">

![AutoCEO Logo](https://img.shields.io/badge/AutoCEO-Task%20Automation-blue?style=for-the-badge)
[![License](https://img.shields.io/badge/license-MIT-green?style=for-the-badge)](LICENSE)
[![Node.js](https://img.shields.io/badge/Node.js-18+-339933?style=for-the-badge&logo=node.js&logoColor=white)](https://nodejs.org/)
[![React](https://img.shields.io/badge/React-18+-61DAFB?style=for-the-badge&logo=react&logoColor=black)](https://reactjs.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-14+-336791?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)

**Automate task management, sync with platforms, and send intelligent reminders via Telegram & Zalo**

[Features](#-features) • [Quick Start](#-quick-start) • [Architecture](#-architecture) • [Documentation](#-documentation) • [Contributing](#-contributing)

</div>

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Quick Start](#-quick-start)
- [Configuration](#-configuration)
- [API Documentation](#-api-documentation)
- [Webhook System](#-webhook-system)
- [Bot Configuration](#-bot-configuration)
- [Development](#-development)
- [Deployment](#-deployment)
- [Contributing](#-contributing)
- [License](#-license)

---

## 🌟 Overview

**AutoCEO** is a comprehensive task management and automation platform designed to streamline workflow management across multiple platforms. It integrates with popular project management tools, sends automated reminders through messaging platforms, and captures employee responses through webhooks.

### Key Capabilities

- 🔄 **Platform Integration**: Sync tasks from ClickUp, Jira, and other project management tools
- 📱 **Multi-Channel Reminders**: Send task reminders via Telegram and Zalo
- 🤖 **Webhook Response System**: Capture and track employee responses automatically
- 👥 **Employee Management**: Manage team members and their platform connections
- 📊 **Dashboard Analytics**: Visualize task completion rates and team performance
- 🔐 **Secure Authentication**: JWT-based auth with Google OAuth2 integration

---

## ✨ Features

### Core Features

- ✅ **Task Synchronization**
  - Import tasks from external platforms (ClickUp, Jira)
  - Real-time task status updates
  - Priority-based task management

- ✅ **Intelligent Reminders**
  - Automated reminder scheduling
  - Multi-platform delivery (Telegram, Zalo)
  - Customizable reminder messages
  - Per-user bot configuration

- ✅ **Response Tracking**
  - Webhook-based response capture
  - Link responses to specific tasks
  - Track employee engagement
  - View request/response history

- ✅ **Employee Management**
  - Add/edit/delete employees
  - Platform UID mapping (Telegram, Zalo)
  - Employee-task assignment

- ✅ **Dashboard & Analytics**
  - Task completion metrics
  - Employee performance tracking
  - Visual charts and graphs

### Advanced Features

- 🔐 **Authentication & Security**
  - JWT access/refresh token system
  - Google OAuth2 integration
  - Email verification
  - Password reset functionality

- 🌐 **Multi-Platform Bot Config**
  - Per-user bot token management
  - Flexible JSONB-based storage
  - Easy addition of new platforms
  - Secure webhook validation

- 📧 **Email Integration**
  - Gmail API integration
  - Automated email notifications
  - OAuth2 token management

---

## 🛠 Tech Stack

### Frontend
- **Framework**: React 18 + TypeScript
- **Build Tool**: Vite
- **UI Library**: shadcn/ui + Tailwind CSS
- **State Management**: React Hooks
- **HTTP Client**: Axios
- **Routing**: React Router v6
- **Icons**: Lucide React
- **Date Handling**: date-fns

### Backend
- **Runtime**: Node.js 18+
- **Framework**: Express.js
- **Language**: JavaScript (ES Modules)
- **Database**: PostgreSQL 14+
- **Authentication**: JWT + Google OAuth2
- **API Documentation**: Swagger/OpenAPI
- **Email**: Nodemailer
- **Validation**: express-validator

### DevOps & Tools
- **Version Control**: Git
- **Package Manager**: npm
- **Environment**: dotenv
- **Tunneling**: ngrok (development)
- **Database Client**: pg (node-postgres)

---

## 🏗 Architecture

```
AutoCEO/
├── Backend/                    # Node.js/Express API
│   ├── src/
│   │   ├── config/            # Database & app configuration
│   │   ├── controllers/       # Business logic
│   │   ├── middleware/        # Auth & validation middleware
│   │   ├── models/            # Database models
│   │   ├── routes/            # API routes
│   │   ├── utils/             # Helper functions
│   │   ├── docs/              # Swagger documentation
│   │   ├── app.js             # Express app setup
│   │   └── server.js          # Server entry point
│   ├── migrations/            # Database migrations
│   └── .env                   # Environment variables
│
├── Frontend/                   # React/TypeScript SPA
│   ├── src/
│   │   ├── components/        # Reusable UI components
│   │   ├── pages/             # Page components
│   │   ├── services/          # API service layer
│   │   ├── hooks/             # Custom React hooks
│   │   ├── lib/               # Utilities & config
│   │   ├── App.tsx            # Root component
│   │   └── main.tsx           # Entry point
│   └── public/                # Static assets
│
└── docs/                       # Documentation
    ├── BOT_CONFIG_DESIGN.md   # Bot config architecture
    ├── WEBHOOK_SETUP.md       # Webhook setup guide
    └── SESSION_SUMMARY_*.md   # Development logs
```

### Database Schema

```sql
-- Core Tables
users                  # User accounts
tasks                  # Task management
employees              # Employee records
platforms              # Platform integrations

-- Webhook System
requests               # Sent reminders
responses              # Employee responses
request_tracking       # Request-response linking

-- Bot Configuration
bot_config             # Per-user bot tokens (JSONB)
```

---

## 🚀 Quick Start

### Prerequisites

- Node.js 18+ and npm
- PostgreSQL 14+
- Git

### Installation

1. **Clone the repository**
```bash
git clone https://github.com/theducdev/AutoCEO_datn.git
cd AutoCEO_datn
```

2. **Backend Setup**
```bash
cd Backend
npm install
```

3. **Frontend Setup**
```bash
cd ../Frontend
npm install
```

4. **Database Setup**
```bash
# Create PostgreSQL database
createdb autoceo_db

# Run migrations
cd ../Backend
node run_migration.js
node run_bot_config_migration.js
```

5. **Environment Configuration**

Create `Backend/.env`:
```env
# Database
DB_HOST=localhost
DB_PORT=5432
DB_USER=your_db_user
DB_PASSWORD=your_db_password
DB_NAME=autoceo_db

# JWT
JWT_SECRET=your_jwt_secret_key

# Email (Optional)
SMTP_USER=your_email@gmail.com
SMTP_PASS=your_app_password

# Google OAuth2 (Optional)
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret

# Server
PORT=5000
```

6. **Start Development Servers**

```bash
# Terminal 1 - Backend
cd Backend
npm start

# Terminal 2 - Frontend
cd Frontend
npm run dev

# Terminal 3 - Ngrok (for webhooks)
ngrok http 5000
```

7. **Access the Application**
- Frontend: http://localhost:8080
- Backend API: http://localhost:5000
- API Docs: http://localhost:5000/api/docs

---

## ⚙️ Configuration

### Bot Configuration

Each user can configure their own bot tokens through the UI:

1. Navigate to **Tasks** → **Bot Config** tab
2. Enter your credentials:
   - **Telegram Bot Token**: Get from [@BotFather](https://t.me/botfather)
   - **Zalo Bot Token**: Get from [Zalo Developer Console](https://developers.zalo.me/)
   - **Zalo Webhook Secret**: Custom secret for webhook validation
3. Click **Save Configuration**

### Webhook Setup

See [WEBHOOK_SETUP.md](WEBHOOK_SETUP.md) for detailed instructions.

**Quick Setup:**

1. **Get ngrok URL**
```bash
ngrok http 5000
# Copy the HTTPS URL (e.g., https://abc123.ngrok.io)
```

2. **Set Telegram Webhook**
```bash
curl -X POST "https://api.telegram.org/bot<YOUR_BOT_TOKEN>/setWebhook" \
  -H "Content-Type: application/json" \
  -d '{"url": "https://abc123.ngrok.io/api/webhook/telegram"}'
```

3. **Set Zalo Webhook**
```bash
curl -X POST "https://bot-api.zapps.me/bot<YOUR_BOT_TOKEN>/setWebhook" \
  -H "Content-Type: application/json" \
  -d '{
    "url": "https://abc123.ngrok.io/api/webhook/zalo",
    "secret_token": "your_secret_token"
  }'
```

---

## 📚 API Documentation

### Authentication Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | User login |
| GET | `/api/auth/profile` | Get user profile |
| POST | `/api/auth/refresh` | Refresh access token |

### Task Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/tasks` | Get all tasks |
| PUT | `/api/tasks/update` | Update task |
| PUT | `/api/tasks/complete` | Mark task complete |
| POST | `/api/tasks/reminders` | Send task reminders |

### Employee Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/employees` | Get all employees |
| POST | `/api/employees` | Create employee |
| PUT | `/api/employees/:id` | Update employee |
| DELETE | `/api/employees/:id` | Delete employee |

### Bot Config Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/bot-config` | Get bot configuration |
| PUT | `/api/bot-config` | Update bot configuration |

### Webhook Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/webhook/telegram` | Telegram webhook receiver |
| POST | `/api/webhook/zalo` | Zalo webhook receiver |

**Full API Documentation**: http://localhost:5000/api/docs

---

## 🔗 Webhook System

### How It Works

1. **Send Reminder**: System sends task reminder via Telegram/Zalo
2. **Save Request**: Reminder details saved to `requests` table
3. **Track Request**: Request ID linked to employee in `request_tracking`
4. **Receive Response**: Employee replies → webhook triggered
5. **Save Response**: Response saved to `responses` table with `request_id`
6. **View History**: See all requests/responses in UI

### Response Tracking Flow

```mermaid
graph LR
    A[Send Reminder] --> B[Save to requests]
    B --> C[Update request_tracking]
    C --> D[Employee Replies]
    D --> E[Webhook Triggered]
    E --> F[Save to responses]
    F --> G[Link via request_id]
```

### Webhook Payload Examples

**Telegram:**
```json
{
  "message": {
    "message_id": 123,
    "chat": { "id": 456789 },
    "text": "Task completed!"
  }
}
```

**Zalo:**
```json
{
  "event_name": "message.text.received",
  "message": {
    "text": "Done!",
    "from": { "id": "user123" },
    "message_id": "msg456"
  }
}
```

---

## 🤖 Bot Configuration

### Flexible Multi-Platform Design

AutoCEO uses **JSONB** for bot configuration, allowing easy addition of new platforms:

```json
{
  "telegram": {
    "bot_token": "123456:ABC-DEF...",
    "webhook_secret": "optional_secret"
  },
  "zalo": {
    "bot_token": "zalo_token_here",
    "webhook_secret": "zalo_secret"
  },
  "slack": {
    "bot_token": "xoxb-slack-token",
    "webhook_secret": "slack_secret"
  }
}
```

### Adding New Platform

**No database changes required!** Just:

1. Add UI input in `Frontend/src/pages/Tasks.tsx`
2. Add sending logic in `Backend/src/controllers/task.controller.js`
3. Add webhook handler in `Backend/src/controllers/webhook.controller.js`

See [BOT_CONFIG_DESIGN.md](BOT_CONFIG_DESIGN.md) for details.

---

## 💻 Development

### Project Structure

```
src/
├── components/          # Reusable UI components
│   ├── ui/             # shadcn/ui components
│   ├── Navbar.tsx      # Navigation bar
│   └── ...
├── pages/              # Page components
│   ├── Login.tsx       # Login page
│   ├── Tasks.tsx       # Task management
│   ├── Requests.tsx    # Request history
│   └── Responses.tsx   # Response history
├── services/           # API services
│   ├── auth.service.ts
│   ├── task.service.ts
│   └── botConfig.service.ts
└── hooks/              # Custom hooks
    └── useAuth.ts      # Authentication hook
```

### Code Style

- **Frontend**: TypeScript with strict mode
- **Backend**: JavaScript ES Modules
- **Formatting**: Prettier (recommended)
- **Linting**: ESLint (recommended)

### Running Tests

```bash
# Backend tests
cd Backend
npm test

# Frontend tests
cd Frontend
npm test
```

### Database Migrations

```bash
# Run all migrations
node run_migration.js
node run_bot_config_migration.js

# Check schema
node check_schema.js
```

---

## 🚢 Deployment

### Production Build

**Frontend:**
```bash
cd Frontend
npm run build
# Output: dist/
```

**Backend:**
```bash
cd Backend
# Set NODE_ENV=production in .env
npm start
```

### Environment Variables (Production)

```env
NODE_ENV=production
DB_HOST=your_production_db_host
JWT_SECRET=strong_random_secret
SMTP_USER=production_email@domain.com
# ... other production configs
```

### Deployment Platforms

- **Frontend**: Vercel, Netlify, AWS S3 + CloudFront
- **Backend**: Heroku, AWS EC2, DigitalOcean, Render
- **Database**: AWS RDS, DigitalOcean Managed PostgreSQL

### Docker Support (Coming Soon)

```bash
docker-compose up -d
```

---

## 🤝 Contributing

We welcome contributions! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

### Development Guidelines

- Write clear commit messages
- Add tests for new features
- Update documentation
- Follow existing code style
- Ensure all tests pass

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 👥 Authors

- **TheDucDev** - *Initial work* - [@theducdev](https://github.com/theducdev)

---

## 🙏 Acknowledgments

- [shadcn/ui](https://ui.shadcn.com/) for beautiful UI components
- [Lucide](https://lucide.dev/) for icons
- [Telegram Bot API](https://core.telegram.org/bots/api)
- [Zalo Bot API](https://developers.zalo.me/)

---

## 📞 Support

- **Issues**: [GitHub Issues](https://github.com/theducdev/AutoCEO_datn/issues)
- **Email**: support@autoceo.dev
- **Documentation**: [Wiki](https://github.com/theducdev/AutoCEO_datn/wiki)

---

<div align="center">

**Made with ❤️ by TheDucDev**

⭐ Star this repo if you find it helpful!

</div>

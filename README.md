# DevPilot 🚀

> **AI-Powered Code Intelligence & Repository Chat Platform**  
> Connect your GitHub repositories, index your codebases into a high-performance vector store, and chat with your code using real-time streaming RAG and file citations.

---

## 🌟 Key Features

- **🔐 GitHub OAuth2 Authentication:** Seamless sign-in with granular scopes (`read:user, repo`) and AES-encrypted GitHub access token storage.
- **⚡ Smart Code Indexing Pipeline:**
  - Automatic filtering of build artifacts, dependencies (`node_modules`, `dist`, `target`, `.next`), lockfiles, and hidden files.
  - Token-aware chunking with language detection and metadata attribution.
  - Rate-limited background worker to prevent GitHub secondary rate limits.
- **🧠 Vector Similarity Search (RAG):**
  - Powered by **Spring AI** and **PostgreSQL + pgvector**.
  - Fast semantic vector search returning relevant code chunks and context.
- **💬 Real-Time Streaming Chat:**
  - Token-by-token Server-Sent Events (SSE) streaming directly to the web client.
  - Interactive citation chips linking directly to GitHub source files and lines.
- **🛡️ Enterprise Security Best Practices:**
  - HTTP-only session cookies with strict CSRF/CORS handling.
  - Robust IDOR prevention: all repository and chat session operations enforce verified user ownership.
  - Validation enforcement on all API request bodies.

---

## 🏗️ Architecture

```
                       ┌───────────────────────────────┐
                       │   Next.js 16 Web Dashboard    │
                       │ (React 19, Tailwind, Query)   │
                       └──────────────┬────────────────┘
                                      │ REST / SSE Stream
                                      ▼
                       ┌───────────────────────────────┐
                       │   Spring Boot 4 / Java 21     │
                       │  (Spring AI, Spring Security) │
                       └───────┬──────────────┬────────┘
                               │              │
                    OAuth / API│              │ Embeddings / RAG
                               ▼              ▼
                    ┌──────────────┐   ┌───────────────────────────┐
                    │  GitHub API  │   │  PostgreSQL 16 + pgvector │
                    └──────────────┘   └───────────────────────────┘
```

---

## 📁 Repository Structure

```
devPilot/
├── backend/                  # Spring Boot 4 / Java 21 backend
│   ├── src/main/java/        # Controllers, Services, Security, Entities, DTOs
│   ├── src/main/resources/   # application.properties configuration
│   ├── src/test/             # Comprehensive JUnit 5 + Mockito test suite
│   ├── pom.xml               # Maven configuration & dependencies
│   └── mvnw                  # Maven wrapper script
├── client/                   # Next.js 16 frontend
│   ├── app/                  # App Router pages (login, dashboard, chat)
│   ├── components/           # UI components, chat view, repo cards
│   ├── hooks/                # React Query & auth hooks
│   └── lib/                  # API client & SSE streaming parser
├── docker/                   # Docker initialization scripts
│   └── postgres/             # pgvector, hstore, and uuid extension setup
└── docker-compose.yml        # PostgreSQL with pgvector container definition
```

---

## 🚀 Getting Started

### Prerequisites

- **Java:** JDK 21+
- **Node.js:** v20+ (v22+ recommended) & npm
- **Docker & Docker Compose**
- **GitHub OAuth App:** [Create one here](https://github.com/settings/developers)
  - Homepage URL: `http://localhost:3000`
  - Authorization callback URL: `http://localhost:8080/login/oauth2/code/github`
- **OpenAI API Key:** For embeddings and chat completions

---

### 1. Database Setup

Launch PostgreSQL with `pgvector` pre-configured:

```bash
docker compose up -d
```

This starts PostgreSQL on port `5433` (mapped from `5432`) with the `vector`, `hstore`, and `uuid-ossp` extensions enabled.

---

### 2. Backend Setup (Spring Boot)

1. Review and configure `backend/src/main/resources/application.properties` (or set environment variables):

```bash
cd backend
```

2. Required environment variables (or configure in `.env` / system environment):

```bash
export GITHUB_CLIENT_ID="your_github_client_id"
export GITHUB_CLIENT_SECRET="your_github_client_secret"
export OPENAI_API_KEY="your_openai_api_key"
export APP_TOKEN_ENCRYPTOR_PASSWORD="your-strong-encryptor-password"
export APP_TOKEN_ENCRYPTOR_SALT="5c0744940b5c369b" # Must be valid hex
```

3. Run the backend:

```bash
./mvnw spring-boot:run
```

The API will start at `http://localhost:8080`.

---

### 3. Frontend Setup (Next.js)

1. Navigate to the client directory and install dependencies:

```bash
cd client
npm install
```

2. Create `.env.local` (optional, defaults to `http://localhost:8080`):

```bash
NEXT_PUBLIC_API_BASE_URL="http://localhost:8080"
```

3. Run the development server:

```bash
npm run dev
```

Visit `http://localhost:3000` to access DevPilot.

---

## 🧪 Testing & Quality Assurance

### Backend Tests

Run the full suite of unit and context tests:

```bash
cd backend
./mvnw clean test
```

Includes test coverage for:
- Repository ownership verification and DTO transformation
- Chat session lifecycle and indexing preconditions
- Code filtering rules (file size, extensions, directories, lockfiles)
- Token chunking and metadata attribution
- Citation serialization, deserialization, and null safety
- Spring Boot ApplicationContext bootstrapping with in-memory H2

### Frontend Lint & Build

Verify TypeScript typing, ESLint checks, and production build:

```bash
cd client
npm run lint
npm run build
```

---

## 🔒 Security & Privacy

- **Encrypted Secrets:** GitHub personal access tokens are never stored in plaintext; they are encrypted at rest using AES with salted keys.
- **Strict Ownership Checks:** Every operation (`/api/repos/**`, `/api/chat/**`) resolves and validates the authenticated user ID against the database record to prevent IDOR vulnerabilities.
- **Secure Cookies:** Session identifiers use `SameSite=Lax`, `HttpOnly`, and configurable `Secure` flags.
- **Input Filtering:** Recursive file tree walkers exclude sensitive local files (`.env`, private keys) and limit file sizes to mitigate payload abuse.

---

## 📄 License

This project is licensed under the MIT License.

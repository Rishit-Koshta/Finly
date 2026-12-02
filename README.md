# 💰 Finly — AI-Powered Personal Finance Assistant

**Finly** is a full-stack personal finance management application that helps users track income and expenses, manage category-wise budgets, analyze spending patterns, and receive AI-powered financial insights.

Built with **React, Spring Boot, MongoDB, Python FastAPI, and Groq APIs**, Finly combines traditional financial tracking with an AI assistant that can analyze financial records, answer natural-language questions, and maintain conversational context across saved chats.

---

## ✨ Features

### 💸 Personal Finance Management
- Secure user registration and login
- JWT-based authentication
- Income and expense tracking
- Complete transaction CRUD operations
- Transaction categorization
- Category-wise monthly budgets
- Budget utilization tracking

### 📊 Financial Analytics
- Monthly income and expense summaries
- Current balance calculation
- Category-wise spending analysis
- Daily expense trends
- Monthly financial comparisons
- Spending projections
- Budget utilization insights

### 🤖 AI-Powered Financial Assistant
- Natural-language financial queries
- AI-generated financial summaries
- Spending predictions based on transaction history
- Personalized budget suggestions
- Context-aware conversations using RAG
- Retrieval of relevant financial records
- Persistent chat history and saved conversations
- Chat pagination for browsing previous messages

### 🛡️ Application Features
- Responsive React interface
- Protected routes and APIs
- Input validation and exception handling
- Persistent user-specific financial data
- MongoDB-backed chat storage

---

## 🏗️ System Architecture

```text
                   ┌─────────────────────────┐
                   │      React Frontend     │
                   │                         │
                   │ Dashboard | Analytics   │
                   │ Transactions | Budgets  │
                   │ AI Assistant | Chat     │
                   └────────────┬────────────┘
                                │
                         REST API + JWT
                                │
                                ▼
                   ┌─────────────────────────┐
                   │     Spring Boot API     │
                   │                         │
                   │ Controllers             │
                   │ Services                │
                   │ Repositories            │
                   │ Security & JWT          │
                   │ Financial Analytics     │
                   └────────────┬────────────┘
                                │
                 ┌──────────────┼──────────────┐
                 │              │              │
                 ▼              ▼              ▼
          ┌────────────┐ ┌────────────┐ ┌──────────────┐
          │  MongoDB   │ │ Python     │ │  Groq API    │
          │            │ │ FastAPI    │ │              │
          │ Users      │ │            │ │ LLM Response │
          │ Transactions│ │ TF-IDF    │ │ Generation   │
          │ Budgets    │ │ Retrieval  │ │              │
          │ Chat Data  │ │ Similarity │ │              │
          └────────────┘ └─────┬──────┘ └──────────────┘
                               │
                               ▼
                       Relevant Context
```

---

## 🧩 System Components

### 1. Frontend

The frontend is developed using:

| Technology | Purpose |
|---|---|
| React | UI Framework |
| Vite | Frontend Build Tool |
| Tailwind CSS | Styling |
| Axios | HTTP Client |
| React Router | Client-side Routing |
| Lucide React | Icons |
| JavaScript | Frontend Development |

The frontend communicates with the Spring Boot backend through REST APIs.

It is organized into reusable components, API clients, contexts, and page-level components.

### 2. Spring Boot Backend

The backend is developed using **Java and Spring Boot**, following a layered architecture.

```text
             Controller
                  │
                  ▼
               Service
                  │
                  ▼
              Repository
                  │
                  ▼
                MongoDB
```

**Responsibilities:**
- REST API development
- User authentication and authorization
- Transaction management
- Budget management
- Financial analytics
- AI request orchestration
- Chat session and message management
- Input validation and exception handling

### 3. Python FastAPI Retrieval Service

Finly uses a separate Python FastAPI service for custom text vectorization and context retrieval.

Instead of depending on a pretrained neural embedding model, the retrieval pipeline uses **TF-IDF (Term Frequency-Inverse Document Frequency)** to convert financial records and conversational content into numerical vectors.

**Responsibilities:**
- Text preprocessing and vectorization
- TF-IDF feature generation
- Similarity-based document retrieval
- Identifying relevant financial and conversational context
- Returning retrieved context to the backend

This approach provides a lightweight retrieval mechanism without requiring a dedicated embedding model.

### 4. Groq LLM Integration

Finly integrates Groq APIs for language generation.

The retrieved financial and conversational context is supplied to the LLM to generate relevant responses.

**Responsibilities:**
- Natural-language response generation
- Financial question answering
- Context-aware conversational responses
- Personalized financial explanations

---

## 🔐 Authentication

Finly uses **JWT-based authentication** to secure user-specific resources.

The authentication flow:

```text
       User
         │
         │ Login / Register
         ▼
    Authentication API
         │
         ▼
      JWT Token
         │
         ▼
    React Frontend
         │
         │ Authorization: Bearer <token>
         ▼
    Protected API
         │
         ▼
    JWT Validation
         │
         ▼
    Controller
         │
         ▼
    User-specific Data
```

JWT functionality is implemented using the JJWT library, with Spring Security handling security-related operations.

---

## 💸 Transaction Management

Users can manage their financial transactions through dedicated APIs.

**Supported operations:**
- Create transactions
- View transactions
- Update transactions
- Delete transactions
- Filter transactions
- Categorize transactions
- Track income
- Track expenses

Transaction records also serve as the primary data source for financial analytics and AI-powered insights.

---

## 🎯 Budget Management

Finly allows users to create monthly spending limits for individual categories.

**Example:**

```text
Food
├── Monthly Limit: ₹10,000
├── Current Spending: ₹7,500
└── Remaining: ₹2,500
```

Users can:
- Create budgets
- Update budgets
- Delete budgets
- Track spending against limits
- Monitor category-wise budget utilization

---

## 📊 Financial Analytics

The analytics module transforms transaction records into useful financial information.

**Analytics include:**
- Monthly income
- Monthly expenses
- Net balance
- Category-wise spending
- Daily expense trends
- Monthly comparisons
- Budget utilization

The frontend provides visualizations for understanding spending patterns and monitoring financial activity.

---

## 🤖 AI-Powered Financial Assistant

Finly includes an AI assistant that uses financial records and conversational context to provide personalized responses.

### 1. Financial Summaries and Predictions

The application analyzes income and expense records stored in MongoDB to generate:

- AI-powered financial summaries
- Spending pattern analysis
- Monthly spending projections
- Personalized budget suggestions
- Financial insights based on transaction history

### 2. Retrieval-Augmented Generation (RAG)

Finly implements a custom RAG pipeline to provide relevant context to the language model before generating an answer.

**Retrieval workflow:**

```text
       User Query
            │
            ▼
      Spring Boot API
            │
            ▼
      Python FastAPI
            │
            ▼
      Text Preprocessing
            │
            ▼
       TF-IDF Vectorization
            │
            ▼
      Similarity Calculation
            │
            ▼
     Relevant Context Retrieval
            │
            ▼
       Spring Boot Backend
            │
            ▼
          Groq API
            │
            ▼
      Context-aware Response
            │
            ▼
       React Frontend
```

**Key implementation details:**
- Uses TF-IDF to represent text as numerical feature vectors.
- Applies similarity-based retrieval to identify relevant context.
- Retrieves relevant financial records and conversational information.
- Supplies retrieved context to the LLM for grounded response generation.
- Uses Python FastAPI to separate retrieval functionality from the main backend.

### 3. Persistent Conversational Memory

Finly maintains chat history using MongoDB-backed persistence.

**Features:**
- Saved chat sessions
- Persistent user conversations
- Message storage
- Context from previous conversations
- Paginated message retrieval
- Ability to resume previous chats

This allows users to continue previous conversations without losing their chat history.

---

## 🔄 AI Chat Request Flow

```text
       User
         │
         ▼
    React Chat UI
         │
         ▼
    Spring Boot API
         │
         ├──────────────► MongoDB
         │                Retrieve Chat History
         │
         ▼
    Python FastAPI
         │
         ▼
    TF-IDF Retrieval
         │
         ▼
    Relevant Financial Context
         │
         ▼
      Groq API
         │
         ▼
    AI-generated Response
         │
         ▼
    MongoDB
    Save Conversation
         │
         ▼
    React Chat UI
```

---

## 🛠️ Technology Stack

### Backend

| Technology | Purpose |
|---|---|
| Java 17 | Programming Language |
| Spring Boot | Backend Framework |
| Spring Web MVC | REST API Development |
| Spring Data MongoDB | Database Integration |
| MongoDB | Document Database |
| Spring Security | Security |
| JWT / JJWT | Authentication |
| Spring Validation | Input Validation |
| Lombok | Boilerplate Reduction |
| Maven | Build & Dependency Management |

### AI & Retrieval

| Technology | Purpose |
|---|---|
| Python | Retrieval Service Development |
| FastAPI | Retrieval API |
| TF-IDF | Text Vectorization |
| Similarity Search | Relevant Context Retrieval |
| Groq API | LLM Inference |
| MongoDB | Financial Records and Chat Persistence |

### Frontend

| Technology | Purpose |
|---|---|
| React | UI Framework |
| Vite | Frontend Build Tool |
| Tailwind CSS | Styling |
| Axios | HTTP Client |
| React Router | Client-side Routing |
| Lucide React | Icons |
| JavaScript | Frontend Development |

---

## 📂 Project Structure

```text
Finly/
│
├── Finly-backend/
│   │
│   ├── src/
│   │   ├── main/
│   │   │   └── java/
│   │   │       └── com/
│   │   │           └── rishit/
│   │   │               └── financetracker/
│   │   │                   ├── ai/
│   │   │                   ├── analytics/
│   │   │                   ├── configs/
│   │   │                   ├── controller/
│   │   │                   ├── dto/
│   │   │                   ├── entity/
│   │   │                   ├── exceptions/
│   │   │                   ├── repository/
│   │   │                   ├── security/
│   │   │                   ├── services/
│   │   │                   └── FinanceTrackerApplication.java
│   │   │
│   │   └── test/
│   │
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
│
├── Finly-frontend/
│   │
│   ├── public/
│   ├── src/
│   │   ├── api/
│   │   ├── components/
│   │   ├── context/
│   │   └── pages/
│   │
│   ├── package.json
│   ├── vite.config.js
│   └── index.html
│
├── ai-retrieval/
│   ├── app/
│   ├── requirements.txt
│   └── ...
│
└── README.md
```

---

## 🌐 Application Routes

### Public Routes

| Route | Description |
|---|---|
| `/` | Landing Page |
| `/login` | User Login |
| `/register` | User Registration |

### Protected Routes

| Route | Description |
|---|---|
| `/dashboard` | Financial Overview |
| `/transactions` | Transaction Management |
| `/budgets` | Budget Management |
| `/analytics` | Financial Analytics |
| `/insights` | AI Financial Assistant |

---

## ⚙️ Setup & Installation

### Prerequisites

Make sure you have installed:

- Java 17+
- Maven
- Node.js
- npm
- Python 3.10+
- MongoDB

You will also need a Groq API key for AI response generation.

### 1. Clone the Repository

```bash
git clone https://github.com/Rishit-Koshta/Finly.git

cd Finly
```

### 2. Configure MongoDB

Make sure MongoDB is running locally or provide a MongoDB connection string.

Example:

```text
mongodb://localhost:27017/finly
```

Configure the database connection in the backend application configuration.

### 3. Configure Environment Variables

Set the required environment variables for the backend and AI services.

Example:

```env
MONGODB_URI=your_mongodb_connection_string
JWT_SECRET=your_jwt_secret
GROQ_API_KEY=your_groq_api_key
AI_RETRIEVAL_BASE_URL=http://localhost:8001
```

Use the variable names expected by your application configuration.

**Never commit actual API keys, passwords, or secrets to GitHub.**

### 4. Start the Backend

Navigate to the backend directory:

```bash
cd Finly-backend
```

Run using Maven:

**Linux/macOS:**
```bash
./mvnw spring-boot:run
```

**Windows:**
```bash
mvnw.cmd spring-boot:run
```

### 5. Start the Python Retrieval Service

Open another terminal and navigate to the AI retrieval service directory.

Install dependencies:

```bash
pip install -r requirements.txt
```

Start FastAPI using Uvicorn:

```bash
uvicorn app.main:app --reload --host 0.0.0.0 --port 8001
```

### 6. Start the Frontend

Open another terminal:

```bash
cd Finly-frontend
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

The frontend will be available at:

```text
http://localhost:5173
```

The backend and retrieval service must also be running for their respective features to work.

---

## 🔌 Important Ports

| Component | Port |
|---|---:|
| React Frontend | `5173` |
| Spring Boot Backend | `8080` |
| Python FastAPI Retrieval Service | `8001` |
| MongoDB | `27017` |

---

## 🔒 Security Considerations

Finly implements authentication and security practices to protect user-specific financial information.

- Password hashing
- JWT-based authentication
- Protected API routes
- Token validation
- Input validation
- Exception handling
- Environment-based secret management

API keys and database credentials should always be stored outside source code.

---

## 🧠 Core Concepts Demonstrated

- Full-Stack Development
- REST API Design
- Spring Boot
- Spring Security
- JWT Authentication
- MongoDB
- Spring Data MongoDB
- Layered Architecture
- DTO and Repository Patterns
- Python FastAPI
- TF-IDF Vectorization
- Similarity-Based Retrieval
- Retrieval-Augmented Generation (RAG)
- LLM API Integration
- Conversational Memory
- Financial Analytics
- Persistent Chat Management
- React Frontend Development

---

## 🏆 Project Highlights

### 💸 Full-Stack Financial Management

Developed a finance management application with transaction tracking, category-based budgets, and financial analytics.

### 🤖 Custom RAG Implementation

Built a Python-based retrieval pipeline using TF-IDF vectorization and similarity search to retrieve relevant financial and conversational context without relying on a pretrained embedding model.

### 🧠 Context-Aware AI Assistant

Integrated Groq LLM APIs with retrieved financial records and conversation history to generate personalized responses.

### 💬 Persistent Conversations

Implemented MongoDB-backed chat sessions, saved conversations, message persistence, and pagination to support continuous conversations.

### 📊 Data-Driven Financial Insights

Generated financial summaries, spending analysis, and predictions using users' income and expense records.

### 🧱 Modular Backend Architecture

Separated financial business logic, authentication, analytics, AI orchestration, and retrieval functionality into dedicated components.

---

## 👨‍💻 Author

**Rishit Koshta**

B.Tech Computer Science & Engineering

- GitHub: [Rishit-Koshta](https://github.com/Rishit-Koshta)
- LinkedIn: [Rishit Koshta](https://linkedin.com/in/rishit-koshta)

---

## ⭐ Support

If you found this project useful, consider giving the repository a ⭐.

**Repository:** [Finly — AI-Powered Personal Finance Assistant](https://github.com/Rishit-Koshta/Finly)

---

## 📄 License

This project is intended for educational and personal use.

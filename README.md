
# DevDesk AI

### AI-Powered Issue Management & Technical Knowledge Assistant

DevDesk AI is an AI-powered issue management platform built using Java and Spring Boot. It combines traditional ticket management with AI-driven ticket classification and a Retrieval-Augmented Generation (RAG) based technical knowledge assistant.

The platform helps users manage technical issues, automatically classify tickets based on their descriptions, and retrieve relevant technical information through natural language questions.

## Key Features

- **Ticket Management:** Create, view, update, delete, and search technical tickets.
- **AI Ticket Classification:** Automatically suggests ticket category and priority using Google Gemini.
- **Knowledge Ingestion:** Stores technical documents and splits content into smaller chunks for embedding generation.
- **Semantic Search:** Retrieves relevant knowledge using vector similarity search.
- **RAG-Based Q&A:** Generates context-aware answers using retrieved knowledge rather than relying solely on the language model.
- **Source Attribution:** Returns the knowledge sources used to generate answers.
- **API Documentation:** Interactive REST API documentation using Swagger/OpenAPI.
- **Docker Support:** Containerized application using Docker and Docker Compose.

## Tech Stack

| Category | Technology |
|---|---|
| Language | Java 21 |
| Backend | Spring Boot |
| AI Integration | Spring AI, Google Gemini |
| Database | MongoDB |
| Vector Database | MongoDB Atlas Vector Search |
| Frontend | Thymeleaf, HTML, CSS, JavaScript, Bootstrap |
| API Documentation | Swagger / OpenAPI |
| Testing | JUnit 5, Mockito |
| Build Tool | Maven |
| Containerization | Docker, Docker Compose |


## System Architecture

DevDesk AI follows a layered Spring Boot architecture, separating REST controllers, business logic, data access, and AI integrations.

### High-Level Architecture

```text
                  ┌──────────────────────────┐
                  │       User Interface     │
                  │   Thymeleaf + Bootstrap  │
                  └────────────┬─────────────┘
                               │
                  ┌────────────▼─────────────┐
                  │     Spring Boot APIs     │
                  │                          │
                  │  Ticket Controller       │
                  │  AI Ticket Controller    │
                  │  Knowledge Controller    │
                  └────────────┬─────────────┘
                               │
                  ┌────────────▼─────────────┐
                  │       Service Layer      │
                  │                          │
                  │  Ticket Service          │
                  │  AI Ticket Service       │
                  │  Knowledge Service       │
                  └────────────┬─────────────┘
                               │
              ┌────────────────┼────────────────┐
              │                │                │
     ┌────────▼──────┐ ┌───────▼────────┐ ┌────▼──────────┐
     │ Local MongoDB │ │ Google Gemini  │ │ MongoDB Atlas │
     │               │ │                │ │ Vector Search │
     │ Tickets       │ │ Classification │ │               │
     │ Knowledge     │ │ Embeddings     │ │ Vector chunks │
     │ Documents     │ │ AI Responses   │ │               │
     └───────────────┘ └────────────────┘ └───────────────┘
```

### RAG Workflow

The knowledge assistant uses Retrieval-Augmented Generation (RAG) to answer technical questions using stored knowledge.

**1. Document Ingestion**
- Users submit technical knowledge documents.
- Original documents are stored in MongoDB.
- Documents are split into smaller chunks using Spring AI's TokenTextSplitter.

**2. Embedding Generation**
- Each chunk is converted into a vector embedding using Google's Gemini Embedding model.
- Embeddings and associated metadata are stored in MongoDB Atlas Vector Search.

**3. Semantic Retrieval**
- When a user asks a question, the question is converted into an embedding.
- MongoDB Atlas Vector Search retrieves the top 3 semantically similar chunks.
- A similarity threshold of 0.65 is applied.

**4. Answer Generation**
- Retrieved chunks are combined into context.
- The context and user question are passed to Google Gemini.
- Gemini generates an answer grounded in the retrieved information.
- Relevant knowledge source titles are returned with the answer.

**5. Fallback Handling**
- If no relevant knowledge is found, the application returns a fallback response instead of generating an unsupported answer.

## API Endpoints

### Ticket Management

Base URL: `/api/tickets`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tickets` | Create a ticket |
| GET | `/api/tickets` | Retrieve all tickets |
| GET | `/api/tickets/{id}` | Retrieve ticket by ID |
| PUT | `/api/tickets/{id}` | Update a ticket |
| DELETE | `/api/tickets/{id}` | Delete a ticket |
| GET | `/api/tickets/search` | Search and filter tickets |

### AI Ticket Classification

Base URL: `/api/ai/tickets`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/ai/tickets/analyze` | Analyze a ticket description and suggest category, priority, and reasoning |

### Knowledge Management

Base URL: `/api/knowledge`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/knowledge` | Add a knowledge document |
| POST | `/api/knowledge/search` | Search the knowledge base using semantic similarity |
| POST | `/api/knowledge/ask` | Ask a technical question using RAG |

### API Documentation

Interactive API documentation is available through Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

## Prerequisites

Make sure the following tools are installed:

- Java 21 or later
- Maven 3.9+
- Docker Desktop
- MongoDB (local instance)
- MongoDB Atlas account
- Google Gemini API key

## Environment Variables

DevDesk AI uses environment variables to manage sensitive configuration.

Configure the following environment variables before running the application:

| Variable | Description |
|---|---|
| `GEMINI_API_KEY` | Google Gemini API key |
| `DEV_DESK_ATLAS_URI` | MongoDB Atlas connection string |

Never commit API keys, database credentials, or other secrets to GitHub.

## Running Locally

1. Clone the repository:

```bash
git clone <your-repository-url>
cd devdesk-ai
```

2. Configure the required environment variables.

3. Make sure your local MongoDB instance is running.

4. Start the application:

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

5. Open the application:

```text
http://localhost:8080/dashboard
```

## Running with Docker

Make sure Docker Desktop is running.

Start the application using Docker Compose:

```bash
docker compose up -d --build
```

View application logs:

```bash
docker compose logs -f
```

Stop the application:

```bash
docker compose down
```

The application will be available at:

```text
http://localhost:8080/dashboard
```

**Note:** The Docker configuration connects to a MongoDB instance running on the host machine and uses MongoDB Atlas for vector storage. Configure the required environment variables before starting the container.

## Testing

The application includes unit tests written using JUnit 5 and Mockito.

Tests cover:

- Ticket creation, retrieval, updating, and deletion.
- Ticket service business logic.
- Knowledge document ingestion.
- Semantic search response handling.
- RAG fallback behaviour when relevant knowledge is unavailable.

Run the test suite using:

```bash
./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```

## Future Enhancements

- Add authentication and role-based access control.
- Introduce Redis caching for frequently accessed data.
- Implement asynchronous processing using Kafka.
- Add CI/CD pipeline integration.
- Deploy the application to a cloud platform.
- Enhance the knowledge assistant with advanced RAG capabilities.

## Author

Developed as a personal backend engineering project to explore AI integration, distributed data storage, semantic search, and modern Java backend development.
![img.png](img.png)
![img_1.png](img_1.png)
![img_2.png](img_2.png)
![img_3.png](img_3.png)
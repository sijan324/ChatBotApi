# ChatBot API

Spring Boot REST API for an AI chatbot powered by OpenAI GPT-4, with conversation history in H2, rate limiting, and Swagger documentation.


![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green)
![OpenAI](https://img.shields.io/badge/OpenAI-GPT--4-blue)

## Features

- **POST /chat** – Send a message and receive an AI reply; optional `sessionId` for conversation continuity
- **OpenAI GPT-4** – Integrated via Spring AI
- **H2 database** – Conversation history persisted with JPA
- **Rate limiting** – 10 requests per minute per client (by IP or `X-User-Id` header)
- **Global exception handling** – Consistent JSON error responses
- **Swagger UI** – Available at `/swagger-ui.html`
- **Docker** – Dockerfile and docker-compose for containerized runs

## Requirements

- Java 17+
- Maven 3.8+
- OpenAI API key

## Configuration

Set your OpenAI API key:

- **Environment:** `OPENAI_API_KEY=sk-.`
- **application.yml:** `spring.ai.openai.api-key` (avoid committing secrets)

Optional:

- `app.rate-limit.requests-per-minute` – default `10`
- `app.chat.max-context-messages` – default `20` (messages sent as context to GPT)

## Run locally

```bash
export OPENAI_API_KEY=sk-your-key
mvn spring-boot:run
```

- API: http://localhost:8080  
- Swagger UI: http://localhost:8080/swagger-ui.html  
- H2 console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/chatbot`)

## Run with Docker

```bash
export OPENAI_API_KEY=sk-your-key
docker compose up --build
```

## API usage

**POST /chat**

```json
{
  "message": "What is the capital of France?",
  "sessionId": "optional-uuid-for-conversation"
}
```

**Response**

```json
{
  "reply": "The capital of France is Paris.",
  "sessionId": "550e8400-e29b-41d4-a716-446655440000"
}
```

Use the returned `sessionId` in later requests to maintain conversation context.

## Rate limiting

- Limit: 10 requests per minute per client.
- Client identity: `X-User-Id` header if present; otherwise `X-Forwarded-For` or remote IP.
- On limit exceeded: HTTP **429** with a JSON error body.

 ## Built by

**Sijan Gautam** — Spring Boot + AI Backend Developer  
📩 Available for freelance work  
🐦 Twitter: [@sijan233](https://twitter.com/sijan233)  
💼 LinkedIn: [sijan122](https://linkedin.com/in/sijan122)

## License

MIT

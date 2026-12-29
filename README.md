# Customer Support Reply Assistant

Customer complaint ko support reply mein convert karne wala Spring Boot application hai. Yeh Spring AI ke through OpenAI aur Groq models use karta hai aur structured JSON response deta hai.

## Technology

- Java 21
- Spring Boot 4.2.1
- Spring AI 2.1.1
- OpenAI-compatible chat models
- Maven

## Prerequisites

- JDK 21
- Maven 3.9+ ya included Maven Wrapper (`./mvnw`)
- OpenAI API key
- Groq API key (Groq provider ya Groq fallback ke saath use karne ke liye)

## Environment Variables

Application start hone se pehle ye variables set karein:

| Variable | Required | Description |
|---|---:|---|
| `OPENAI_API_KEY` | Haan | OpenAI API key |
| `GROQ_API_KEY` | Haan | Groq API key; Groq model configuration ke liye required hai |

macOS/Linux:

```bash
export OPENAI_API_KEY="your-openai-api-key"
export GROQ_API_KEY="your-groq-api-key"
```

Windows PowerShell:

```powershell
$env:OPENAI_API_KEY="your-openai-api-key"
$env:GROQ_API_KEY="your-groq-api-key"
```

## Project Run Karna

Project directory mein:

```bash
./mvnw spring-boot:run
```

Windows par:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternative Maven se packaged JAR run karein:

```bash
./mvnw clean package
java -jar target/Customer-Support-Reply-Assistant-Demo-0.0.1-SNAPSHOT.jar
```

Default base URL:

```text
http://localhost:8080
```

Tests:

```bash
./mvnw test
```

## API Base Path

```text
/api/v1
```

Supported `provider` values:

- `openai` (default)
- `groq`

Kisi bhi alag provider value par `Invalid provider` error milega.

---

## 1. Generate Reply

Ek complaint ke liye complete support reply generate karta hai.

**Endpoint**

```text
POST /api/v1/chat
```

**Query parameter**

| Parameter | Required | Default | Allowed Values |
|---|---:|---|---|
| `provider` | No | `openai` | `openai`, `groq` |

**Request**

```bash
curl --request POST \
  --url "http://localhost:8080/api/v1/chat?provider=openai" \
  --header "Content-Type: application/json" \
  --data '{
    "customerName": "Aarav",
    "complaint": "My order has not arrived even after the promised delivery date.",
    "tone": "empathetic"
  }'
```

**Sample response**

```json
{
  "reply": "Hi Aarav, I am sorry about the delay with your order. Our team will check the shipping status and get back to you soon.",
  "model": "gpt-4o-mini",
  "inputToken": 91,
  "outputToken": 26,
  "finishReason": "stop"
}
```

Groq provider ke saath:

```bash
curl --request POST \
  --url "http://localhost:8080/api/v1/chat?provider=groq" \
  --header "Content-Type: application/json" \
  --data '{
    "customerName": "Aarav",
    "complaint": "My order has not arrived even after the promised delivery date.",
    "tone": "empathetic"
  }'
```

`provider=groq` request fail hone par application automatically OpenAI par fallback karti hai.

---

## 2. Stream Reply

Complaint ke reply ko server-sent events ke form mein stream karta hai.

**Endpoint**

```text
POST /api/v1/stream
```

**Query parameter**

| Parameter | Required | Default | Allowed Values |
|---|---:|---|---|
| `provider` | No | `openai` | `openai`, `groq` |

**Request**

```bash
curl --request POST \
  --url "http://localhost:8080/api/v1/stream?provider=openai" \
  --header "Accept: text/event-stream" \
  --header "Content-Type: application/json" \
  --data '{
    "customerName": "Meera",
    "complaint": "The replacement item is damaged, and I need help.",
    "tone": "professional"
  }'
```

**Sample streaming response**

```text
data:{"reply":"Hi Meera, I am sorry ","model":"gpt-4o-mini","inputToken":0,"outputToken":0,"finishReason":null}

data:{"reply":"that the replacement arrived damaged.","model":"gpt-4o-mini","inputToken":0,"outputToken":0,"finishReason":null}

data:{"reply":" Our team will review this and get back to you.","model":"gpt-4o-mini","inputToken":88,"outputToken":24,"finishReason":"stop"}

```

Sample values provider aur model ke according change ho sakti hain.

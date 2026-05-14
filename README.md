# Live Comments — WebSocket Demo

A minimal real-time comment system built with **Spring Boot** (backend) and **React** (frontend).  
No database. Two hardcoded mock users. Comments appear instantly for all connected users.

---

## Projects

```
IdeaProjects/
├── socket/          ← Spring Boot WebSocket server (this project)
└── socket-client/   ← React frontend
```

---

## Mock Users

| Username | Password    |
|----------|-------------|
| alice    | password123 |
| bob      | password456 |

---

## How to Run

### 1. Start the backend

```bash
cd socket
./gradlew bootRun
```

Server starts on **http://localhost:8080**

### 2. Start the frontend

```bash
cd socket-client
npm install       # first time only
npm run dev
```

Frontend starts on **http://localhost:3000**

### 3. Test real-time comments

Open **two browser tabs** at `http://localhost:3000`

- Tab 1 → sign in as **alice**
- Tab 2 → sign in as **bob**

Type a comment in either tab — it appears instantly in the other.

---

## Architecture

```
Browser Tab (Alice)                    Browser Tab (Bob)
      │                                       │
      │  POST /api/login                      │  POST /api/login
      │──────────────────► Spring Boot ◄──────│
      │                                       │
      │  WS connect /ws                       │  WS connect /ws
      │──────────────────► Spring Boot ◄──────│
      │                         │             │
      │  STOMP /app/comment     │             │
      │────────────────────────►│             │
      │                         │  broadcast  │
      │  ◄──────────────────────┤─────────────►
      │   /topic/comments       │   /topic/comments
```

---

## API Reference

### REST

| Method | Endpoint     | Body                          | Response               |
|--------|-------------|-------------------------------|------------------------|
| POST   | /api/login  | `{"username","password"}`     | `{"username"}` or 401  |

### WebSocket (STOMP)

| Direction        | Destination        | Payload                              |
|------------------|--------------------|--------------------------------------|
| Client → Server  | `/app/comment`     | `{"username","text"}`                |
| Server → Client  | `/topic/comments`  | `{"username","text","timestamp"}`    |

WebSocket endpoint: `ws://localhost:8080/ws` (SockJS fallback enabled)

---

## Project Structure

### Backend (`socket/`)

```
src/main/java/com/websocket/
├── SocketApplication.java          entry point
├── config/
│   └── WebSocketConfig.java        STOMP + SockJS setup, broker config
├── controller/
│   ├── AuthController.java         POST /api/login with mock user check
│   └── CommentController.java      receives comments, broadcasts to all
├── model/
│   └── Comment.java                {username, text, timestamp}
└── dto/
    ├── LoginRequest.java
    └── LoginResponse.java
```

### Frontend (`socket-client/`)

```
src/
├── App.jsx              switches between login and chat views
├── pages/
│   ├── LoginPage.jsx    user/password form, calls /api/login
│   └── ChatPage.jsx     WebSocket client, comment feed, message input
├── main.jsx
└── index.css
```

---

## Key Concepts

### `@MessageMapping("/comment")`
Equivalent to `@PostMapping` but for WebSocket messages. Listens for STOMP messages
sent to `/app/comment` (the `/app` prefix is configured in `WebSocketConfig`).

### `@SendTo("/topic/comments")`
Whatever the method returns is serialized to JSON and **broadcast to every client**
subscribed to `/topic/comments`. This is what makes comments appear in real time
for all users simultaneously.

### SockJS
A fallback layer over WebSocket. If the browser or network does not support native
WebSocket, SockJS transparently falls back to long-polling. The client connects to
`/ws` and SockJS negotiates the best available transport.

---

## Tech Stack

| Layer     | Technology                        |
|-----------|-----------------------------------|
| Backend   | Spring Boot 4, Spring WebSocket, STOMP |
| Frontend  | React 18, Vite 5                  |
| Protocol  | WebSocket / STOMP over SockJS     |
| Auth      | Mock (in-memory Map, no DB)       |

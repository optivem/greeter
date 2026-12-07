# Backend (TypeScript)

This is the backend API service for the MyGreeter, written in TypeScript using NestJS.

## Features

- RESTful API endpoint that greets a user by id (looks the name up in JSONPlaceholder, records the greeting in Postgres)
- CORS enabled for frontend communication

## Endpoints

- `GET /api/greetings/{userId}` - Returns `{"message": "Hello, <name>!"}`
- `GET /health`, `GET /api/status/backend` - Health and status

## Instructions

Open up the 'backend' folder

```shell
cd backend
```

Ensure you have Node.js 26 installed

```shell
node --version
```

Install dependencies

```shell
npm install
```

Build the application

```shell
npm run build
```

Run the application in development mode

```shell
npm run start:dev
```

Run the application in production mode

```shell
npm run build && npm run start:prod
```

App should now be running on:
http://localhost:8081/

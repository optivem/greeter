# Backend (.NET)

This is the backend API service for the MyGreeter, written in C# using ASP.NET Core.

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

Ensure you have .NET 11 installed

```shell
dotnet --version
```

Build the application

```shell
dotnet build
```

Run the application

```shell
dotnet run
```

App should now be running on:
http://localhost:8081/

## Authentication

None: there is no sign-in, so every endpoint is public.


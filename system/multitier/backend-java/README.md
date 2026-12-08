# Backend Service

This is the backend API service for the MyGreeter, built with Java Spring Boot.

## Features

- RESTful API endpoint that greets a user by id (looks the name up in JSONPlaceholder, records the greeting in Postgres)
- CORS enabled for frontend communication

## Endpoints

- `GET /api/greetings/{userId}` - Returns `{"message": "Hello, <name>!"}`
- `GET /health`, `GET /api/status/backend` - Health and status


## Instructions

```shell
cd backend
```
Check that you have Powershell 7

```shell
$PSVersionTable.PSVersion
```

Ensure you have JDK 21 installed

```shell
java -version
```

Check that JAVA_HOME is set correctly & points to your JDK 21 installation

```shell
echo $env:JAVA_HOME
```

Ensure you have Gradle 8.14 installed

```shell
./gradlew --version
```

## Building

```shell
./gradlew build
```

## Running Locally

```shell
./gradlew bootRun
```

The service will start on port 8081.

## Docker

Create network:

```shell
docker network create app-network
```

Build the Docker image:

```shell
docker build -t backend .
```

Run the container on the network:

```shell
docker run -d --name backend --network hero-network -p 8081:8081 backend
```

## Tests

This project carries no unit, component, integration or contract tests of its own: greeter keeps system tests only, run from `system-test/**`.

## Configuration

Configuration can be modified in `src/main/resources/application.yml`:

- `server.port` - Server port (default: 8081)
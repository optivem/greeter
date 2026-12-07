# Business Rules: Greet User

Use case: [UC-001 Greet User](use-case-narrative.md). Acceptance criteria: [acceptance-criteria.md](acceptance-criteria.md).

- BR-1. The user id is a whole number of 1 to 9 digits. Anything else is a validation error on the field `userId`: "User id must be a positive integer".
- BR-2. The greeting is `Hello, <name>!`, where `<name>` is the name JSONPlaceholder has for the user id, unchanged. The response body is `{ "message": "Hello, <name>!" }`.
- BR-3. Every greeting served is recorded in the `greetings` table: the user id, the user name and the time. A greeting that failed is not recorded.
- BR-4. When JSONPlaceholder cannot answer, the system answers 503 with a `Retry-After` header within a few seconds (outbound timeout of 2 seconds, with a bounded retry), rather than hanging. A 4xx from JSONPlaceholder is an answer about the user, not an outage (BR-5).
- BR-5. A user id JSONPlaceholder does not know is a 404 "User with id <id> does not exist".

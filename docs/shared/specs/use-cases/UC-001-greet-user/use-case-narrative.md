---
id: UC-001
title: Greet User
---

# UC-001 Greet User

**Primary actor:** Visitor (anonymous; there is no sign-in)
**Secondary actors:** JSONPlaceholder

## Main Success Scenario
1. The visitor asks to be greeted, giving a user id (the UI offers user 1 by default; the API takes `GET /api/greetings/{userId}`).
2. The system checks that the user id is a positive integer ([BR-1](business-rules.md)).
3. The system gets the user's name from JSONPlaceholder by the user id.
4. The system records the greeting it serves ([BR-3](business-rules.md)).
5. The system answers with the greeting `Hello, <name>!` ([BR-2](business-rules.md)).

## Extensions
- 2a. The user id is not a positive integer:
    - The system rejects the request (HTTP 422) with the message "The request contains one or more validation errors" and the field error "User id must be a positive integer". The use case ends.
- 3a. JSONPlaceholder has no user with that id:
    - The system rejects the request (HTTP 404) with the message "User with id <id> does not exist". The use case ends.
- 3b. JSONPlaceholder is down, or too slow to answer within the outbound timeout and retries:
    - The system fails fast (HTTP 503 with a `Retry-After` header) with the message "User information can't be retrieved right now". It never guesses a name. The use case ends ([BR-4](business-rules.md)).

## Dependencies

What this use case's acceptance tests run to set a scenario up (Given) and to check its outcome (Then).

- **Use cases (Given):** none
- **Use cases (Then):** none
- **External systems (stubbed):** JSONPlaceholder

## Acceptance criteria

See [acceptance-criteria.md](acceptance-criteria.md).

# Language equivalents

`system/multitier/` carries the clean-architecture variant (`backend-clean-java`) in Java today; `backend-clean-dotnet` and
`backend-clean-typescript` do not exist yet. Decisions taken in the Java implementation are recorded
here in language-neutral terms **before** the twins are written, so porting is one model into two
languages rather than three codebases changed after the fact.

A decision that only works in Java is not a decision. Each entry states the rule, then the shape it
takes in each language.

## Infrastructure failure signalling (gateways)

**Rule.** An external system failing to answer — a non-2xx it was not supposed to return, an IO
failure, a timeout, an interrupt — is its own failure class with its own exception type per gateway,
all under one base type, living in the **domain package beside the gateway ports** — not beside the
adapters that throw them. A port declares both halves of its contract: what it answers with, and how
it says it could not answer. While the base type lived in infrastructure, no layer permitted to catch
it was permitted to name it, so "JSONPlaceholder is down" could only surface as the catch-all 500.

It is **never** signalled with the language's built-in "programmer error" exception. That type stays
reserved for genuine bugs and misconfiguration, and the distinction is the whole point: a network
timeout and a bug in our own code must not arrive at the handler looking identical.

Catch clauses are narrowed to the checked/expected IO and parse failures. A blanket catch-all
re-wraps the adapter's own gateway exception in a second one and buries the original status.

| | Java | .NET | TypeScript |
|---|---|---|---|
| Base type | `abstract class GatewayException extends RuntimeException` | `abstract class GatewayException : Exception` | `abstract class GatewayException extends Error` |
| Per-gateway types | `UserDirectoryException` (JSONPlaceholder) | same names | same names |
| Location | `domain/gateways/` | `Domain/Gateways/` | `domain/gateways/` |
| **Not** this | `IllegalStateException` | `InvalidOperationException` | bare `Error` / `TypeError` |
| Narrow the catch to | `IOException`, `InterruptedException` | `HttpRequestException`, `TaskCanceledException`, `JsonException` | `TypeError` from `fetch`, `SyntaxError` from `json()` |

**Misconfiguration is not a gateway failure.** An unknown external-system mode is a bad
configuration value, so it keeps the programmer-error type (`IllegalStateException` /
`InvalidOperationException` / `Error`). Do not fold it into the gateway family.

**HTTP status → 502.** `GatewayException` maps to **502 Bad Gateway**, one handler for the whole
family, sitting above the catch-all so it wins. 502 rather than 503 because the base type covers all
three ways an upstream can fail us — unreachable, an error status, a body we could not read — and 503
would promise the caller that retrying soon helps, which we do not know. The response body is a fixed
string on the same rule as the 500 below: the exception message names the upstream URL and its
response body, and that belongs in the log only.

The distinction is the point of the whole family: a 500 tells whoever is paged to look at our code, a
502 tells them to look at the upstream's.

## The catch-all 500 response body

**Rule.** An unhandled exception is by definition something we did not mean to expose. The full
message and every cause go to the log at ERROR; the response body carries a fixed string that says
nothing about the server's internals. Exception messages routinely name internal classes, SQL, and
host addresses.

| | Java | .NET | TypeScript |
|---|---|---|---|
| Handler | `@ExceptionHandler(Exception.class)` | `IExceptionHandler` / exception-handling middleware | error middleware |
| Body | `ProblemDetail` with a constant `detail` | `ProblemDetails` with a constant `Detail` | problem-details JSON with a constant `detail` |
| Log | `log.error("...", ex)` — the stack trace carries the causes | `ILogger.LogError(ex, "...")` | `logger.error(err)` |

The `type`, `title`, `status`, and `timestamp` fields are unchanged; only the free-text detail is
fixed.

## The transaction boundary is a port

**Rule.** A transaction is an infrastructure mechanism that the use case must nonetheless control.
Annotating the use case is banned by `USECASES_ARE_FRAMEWORK_FREE_EXCEPT_JAKARTA_VALIDATION`;
annotating the controller puts the boundary in the wrong layer. That is precisely what a port is for.

| Java (settled) | .NET | TypeScript |
|---|---|---|
| `<T> T inTransaction(Supplier<T> work)` over `TransactionTemplate` | `Task<T> InTransactionAsync<T>(Func<Task<T>>)` over `IDbContextTransaction` | `inTransaction<T>(work: () => Promise<T>): Promise<T>` over Prisma `$transaction` |


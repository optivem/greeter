using Microsoft.AspNetCore.Diagnostics;
// optivem-sample:begin
using MyCompany.MyGreeter.Monolith.Core.Exceptions;
// optivem-sample:end

namespace MyCompany.MyGreeter.Monolith.Api.Exception;

public class GlobalExceptionHandler(ILogger<GlobalExceptionHandler> logger) : IExceptionHandler
{
    public async ValueTask<bool> TryHandleAsync(HttpContext httpContext, System.Exception exception, CancellationToken cancellationToken)
    {
        // Failure details (SQL, URLs, stack) are logged server-side only; the client gets a plain message.
        object body;
        switch (exception)
        {
            // optivem-sample:begin
            case ValidationException validation:
                httpContext.Response.StatusCode = StatusCodes.Status422UnprocessableEntity;
                body = validation.FieldName != null
                    ? new
                    {
                        title = "Validation Error",
                        status = 422,
                        detail = "The request contains one or more validation errors",
                        errors = new[] { new { field = validation.FieldName, message = validation.Message } }
                    }
                    : new { title = "Validation Error", status = 422, detail = validation.Message, errors = Array.Empty<object>() };
                break;

            case UnknownUserException unknownUser:
                httpContext.Response.StatusCode = StatusCodes.Status404NotFound;
                body = new { title = "Resource Not Found", status = 404, detail = unknownUser.Message };
                break;

            case JsonPlaceholderUnavailableException unavailable:
                logger.LogError(unavailable, "JSONPlaceholder unavailable");
                httpContext.Response.StatusCode = StatusCodes.Status503ServiceUnavailable;
                body = new { title = "Service Unavailable", status = 503, detail = "User information can't be retrieved right now" };
                break;
            // optivem-sample:end

            default:
                logger.LogError(exception, "Unexpected error occurred");
                httpContext.Response.StatusCode = StatusCodes.Status500InternalServerError;
                body = new { title = "Internal Server Error", status = 500, detail = "An unexpected error occurred. Please try again later." };
                break;
        }

        await httpContext.Response.WriteAsJsonAsync(body, options: null, contentType: "application/problem+json", cancellationToken);
        return true;
    }
}

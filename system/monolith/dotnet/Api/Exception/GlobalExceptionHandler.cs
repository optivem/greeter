using System.Text.Json;
using Microsoft.AspNetCore.Diagnostics;
using MyCompany.MyGreeter.Monolith.Core.Exceptions;

namespace MyCompany.MyGreeter.Monolith.Api.Exception;

public class GlobalExceptionHandler : IExceptionHandler
{
    private const string ProblemJsonContentType = "application/problem+json";

    private const string ValidationErrorTypeUri = "https://api.my-company.com/errors/validation-error";
    private const string ResourceNotFoundTypeUri = "https://api.my-company.com/errors/resource-not-found";
    private const string InternalServerErrorTypeUri = "https://api.my-company.com/errors/internal-server-error";
    private const string ServiceUnavailableTypeUri = "https://api.my-company.com/errors/service-unavailable";
    private const string UserDirectoryUnavailableDetail = "User information can't be retrieved right now";
    // The exception is logged server-side only. Its message can carry internals (SQL, connection
    // strings, stack fragments), so the client gets a generic detail instead.
    private const string GeneralErrorDetail = "An unexpected error occurred. Please try again later.";

    private readonly ILogger<GlobalExceptionHandler> _logger;
    // Tells clients when to retry: the JSONPlaceholder circuit breaker's break duration, after which it lets calls through again.
    private readonly string _retryAfterSeconds;

    public GlobalExceptionHandler(ILogger<GlobalExceptionHandler> logger, IConfiguration configuration)
    {
        _logger = logger;
        _retryAfterSeconds = System.Math.Max(1, (int)System.Math.Ceiling(configuration.GetValue("Resilience:JsonPlaceholder:BreakDurationMilliseconds", 10000) / 1000.0)).ToString(System.Globalization.CultureInfo.InvariantCulture);
    }

    public async ValueTask<bool> TryHandleAsync(HttpContext httpContext, System.Exception exception, CancellationToken cancellationToken)
    {
        switch (exception)
        {
            case UnknownUserException unknownUserEx:
                await WriteUnknownUserResponse(httpContext, unknownUserEx, cancellationToken);
                return true;

            case ValidationException validationEx:
                await WriteValidationResponse(httpContext, validationEx, cancellationToken);
                return true;

            case JsonPlaceholderUnavailableException unavailableEx:
                await WriteJsonPlaceholderUnavailableResponse(httpContext, unavailableEx, cancellationToken);
                return true;

            default:
                await WriteInternalServerErrorResponse(httpContext, exception, cancellationToken);
                return true;
        }
    }

    private static async Task WriteValidationResponse(HttpContext httpContext, ValidationException ex, CancellationToken cancellationToken)
    {
        httpContext.Response.StatusCode = StatusCodes.Status422UnprocessableEntity;

        object response;

        if (ex.FieldName != null)
        {
            response = new
            {
                type = ValidationErrorTypeUri,
                title = "Validation Error",
                status = 422,
                detail = "The request contains one or more validation errors",
                timestamp = DateTime.UtcNow,
                traceId = ProblemTraceId.Of(httpContext),
                errors = new[]
                {
                    new { field = ex.FieldName, message = ex.Message }
                }
            };
        }
        else
        {
            response = new
            {
                type = ValidationErrorTypeUri,
                title = "Validation Error",
                status = 422,
                detail = ex.Message,
                timestamp = DateTime.UtcNow,
                traceId = ProblemTraceId.Of(httpContext)
            };
        }

        await httpContext.Response.WriteAsJsonAsync(
            response, options: (JsonSerializerOptions?)null, contentType: ProblemJsonContentType, cancellationToken);
    }

    private static async Task WriteUnknownUserResponse(HttpContext httpContext, UnknownUserException ex, CancellationToken cancellationToken)
    {
        httpContext.Response.StatusCode = StatusCodes.Status404NotFound;

        var response = new
        {
            type = ResourceNotFoundTypeUri,
            title = "Resource Not Found",
            status = 404,
            detail = ex.Message,
            timestamp = DateTime.UtcNow,
            traceId = ProblemTraceId.Of(httpContext)
        };

        await httpContext.Response.WriteAsJsonAsync(
            response, options: (JsonSerializerOptions?)null, contentType: ProblemJsonContentType, cancellationToken);
    }

    private async Task WriteJsonPlaceholderUnavailableResponse(HttpContext httpContext, JsonPlaceholderUnavailableException ex, CancellationToken cancellationToken)
    {
        // The JSONPlaceholder failure details (URL, status, body) are logged server-side only; the client is
        // told user information is temporarily unavailable.
        _logger.LogError(ex, "JSONPlaceholder unavailable");

        httpContext.Response.StatusCode = StatusCodes.Status503ServiceUnavailable;
        httpContext.Response.Headers.RetryAfter = _retryAfterSeconds;

        var response = new
        {
            type = ServiceUnavailableTypeUri,
            title = "Service Unavailable",
            status = 503,
            detail = UserDirectoryUnavailableDetail,
            timestamp = DateTime.UtcNow,
            traceId = ProblemTraceId.Of(httpContext)
        };

        await httpContext.Response.WriteAsJsonAsync(
            response, options: (JsonSerializerOptions?)null, contentType: ProblemJsonContentType, cancellationToken);
    }

    private async Task WriteInternalServerErrorResponse(HttpContext httpContext, System.Exception ex, CancellationToken cancellationToken)
    {
        _logger.LogError(ex, "Unexpected error occurred");

        httpContext.Response.StatusCode = StatusCodes.Status500InternalServerError;

        var response = new
        {
            type = InternalServerErrorTypeUri,
            title = "Internal Server Error",
            status = 500,
            detail = GeneralErrorDetail,
            timestamp = DateTime.UtcNow,
            traceId = ProblemTraceId.Of(httpContext)
        };

        await httpContext.Response.WriteAsJsonAsync(
            response, options: (JsonSerializerOptions?)null, contentType: ProblemJsonContentType, cancellationToken);
    }
}

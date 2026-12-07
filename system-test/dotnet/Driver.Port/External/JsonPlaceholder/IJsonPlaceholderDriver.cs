using Driver.Port.External.JsonPlaceholder.Dtos;
using Common;

namespace Driver.Port.External.JsonPlaceholder;

public interface IJsonPlaceholderDriver : IDisposable, IAsyncDisposable
{
    Task<Result<VoidValue, JsonPlaceholderErrorResponse>> GoToJsonPlaceholderAsync();
    Task<Result<GetUserResponse, JsonPlaceholderErrorResponse>> GetUserAsync(GetUserRequest request);

    /// <summary>Makes the user with this id exist with this name. A real JSONPlaceholder has its own users, so this does nothing there.</summary>
    Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsUserAsync(ReturnsUserRequest request);

    /// <summary>Makes the user with this id unknown (404). A real JSONPlaceholder cannot be configured, so this does nothing there.</summary>
    Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsUserNotFoundAsync(ReturnsUserNotFoundRequest request);

    /// <summary>Makes every JSONPlaceholder call fail with 503, whatever users are staged. Stub only.</summary>
    Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsUnavailableAsync();

    /// <summary>Makes every JSONPlaceholder call answer only after the system's outbound timeout. Stub only.</summary>
    Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsSlowAsync();
}

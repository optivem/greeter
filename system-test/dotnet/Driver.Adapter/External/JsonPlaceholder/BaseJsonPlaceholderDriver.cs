using Common;
using Driver.Adapter.External.JsonPlaceholder.Client;
using Driver.Adapter.External.JsonPlaceholder.Client.Dtos;
using Driver.Adapter.External.JsonPlaceholder.Client.Dtos.Error;
using Driver.Port.External.JsonPlaceholder;
using Driver.Port.External.JsonPlaceholder.Dtos;

namespace Driver.Adapter.External.JsonPlaceholder;

public abstract class BaseJsonPlaceholderDriver<TClient> : IJsonPlaceholderDriver
    where TClient : BaseJsonPlaceholderClient
{
    protected readonly TClient Client;
    private bool _disposed;

    protected BaseJsonPlaceholderDriver(TClient client)
    {
        Client = client;
    }

    public void Dispose()
    {
        Dispose(true);
        GC.SuppressFinalize(this);
    }

    public virtual ValueTask DisposeAsync()
    {
        Dispose(true);
        GC.SuppressFinalize(this);
        return ValueTask.CompletedTask;
    }

    protected virtual void Dispose(bool disposing)
    {
        if (_disposed) return;
        if (disposing)
            Client.Dispose();
        _disposed = true;
    }

    public Task<Result<VoidValue, JsonPlaceholderErrorResponse>> GoToJsonPlaceholderAsync()
        => Client.CheckHealthAsync().MapErrorAsync(MapError);

    public Task<Result<GetUserResponse, JsonPlaceholderErrorResponse>> GetUserAsync(GetUserRequest request)
        => Client.GetUserAsync(request.UserId).MapAsync(MapResponse).MapErrorAsync(MapError);

    public abstract Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsUserAsync(ReturnsUserRequest request);

    public abstract Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsUserNotFoundAsync(ReturnsUserNotFoundRequest request);

    public abstract Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsUnavailableAsync();

    public abstract Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsSlowAsync();

    protected static GetUserResponse MapResponse(ExtGetUserResponse response)
        => new() { UserId = response.Id?.ToString(), Name = response.Name };

    protected static JsonPlaceholderErrorResponse MapError(ExtJsonPlaceholderErrorResponse errorResponse)
        => new() { Message = errorResponse.Message };
}

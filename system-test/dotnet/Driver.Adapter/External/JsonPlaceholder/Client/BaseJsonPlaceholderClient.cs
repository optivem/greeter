using Common;
using Driver.Adapter.External.JsonPlaceholder.Client.Dtos;
using Driver.Adapter.External.JsonPlaceholder.Client.Dtos.Error;
using Driver.Adapter.Shared.Client.Http;

namespace Driver.Adapter.External.JsonPlaceholder.Client;

public abstract class BaseJsonPlaceholderClient : IDisposable
{
    private const string UsersEndpoint = "/users";

    protected readonly JsonHttpClient<ExtJsonPlaceholderErrorResponse> HttpClient;
    private bool _disposed;

    protected BaseJsonPlaceholderClient(string baseUrl)
    {
        HttpClient = new JsonHttpClient<ExtJsonPlaceholderErrorResponse>(baseUrl);
    }

    public void Dispose()
    {
        Dispose(true);
        GC.SuppressFinalize(this);
    }

    protected virtual void Dispose(bool disposing)
    {
        if (_disposed) return;
        if (disposing)
            HttpClient.Dispose();
        _disposed = true;
    }

    /// <summary>The stub has a health endpoint of its own; the real JSONPlaceholder has none, so it is probed through a user.</summary>
    public abstract Task<Result<VoidValue, ExtJsonPlaceholderErrorResponse>> CheckHealthAsync();

    public Task<Result<ExtGetUserResponse, ExtJsonPlaceholderErrorResponse>> GetUserAsync(string? userId)
        => HttpClient.GetAsync<ExtGetUserResponse>($"{UsersEndpoint}/{userId}");
}

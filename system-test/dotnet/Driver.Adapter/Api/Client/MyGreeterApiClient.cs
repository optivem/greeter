using Driver.Adapter.Shared.Client.Http;
using Driver.Adapter.Api.Client.Dtos.Errors;
using Driver.Adapter.Api.Client.Controllers;

namespace Driver.Adapter.Api.Client;

public class MyGreeterApiClient : IDisposable
{
    private readonly JsonHttpClient<ProblemDetailResponse> _httpClient;
    private readonly HealthController _healthController;
    // optivem-sample:begin
    private readonly GreetingController _greetingController;
    // optivem-sample:end
    private bool _disposed;

    public MyGreeterApiClient(string baseUrl)
    {
        _httpClient = new JsonHttpClient<ProblemDetailResponse>(baseUrl);
        _healthController = new HealthController(_httpClient);
        // optivem-sample:begin
        _greetingController = new GreetingController(_httpClient);
        // optivem-sample:end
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
            _httpClient?.Dispose();
        _disposed = true;
    }

    public HealthController Health() => _healthController;

    // optivem-sample:begin
    public GreetingController Greetings() => _greetingController;
    // optivem-sample:end
}

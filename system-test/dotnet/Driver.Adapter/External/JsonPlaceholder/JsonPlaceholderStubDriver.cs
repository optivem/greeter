using Common;
using Driver.Adapter.External.JsonPlaceholder.Client;
using Driver.Adapter.External.JsonPlaceholder.Client.Dtos;
using Driver.Port.External.JsonPlaceholder.Dtos;

namespace Driver.Adapter.External.JsonPlaceholder;

/// <summary>
/// Uses WireMock to stub JSONPlaceholder's answers, so tests run without the real service: deterministic users,
/// and an outage on demand.
/// </summary>
public class JsonPlaceholderStubDriver : BaseJsonPlaceholderDriver<JsonPlaceholderStubClient>
{
    /// <summary>
    /// How long to wait once an outage (unavailable or slow) ends. The system's circuit breaker may have opened
    /// during the outage; until its open time passes (100-500 ms on the stub stacks) it still turns calls away
    /// with 503, so without the wait the outage would leak into the next test.
    /// </summary>
    private static readonly TimeSpan OutageRecovery = TimeSpan.FromSeconds(1);

    private bool _outage;

    public JsonPlaceholderStubDriver(string baseUrl) : base(new JsonPlaceholderStubClient(baseUrl))
    {
    }

    public override async ValueTask DisposeAsync()
    {
        await Client.RemoveStubsAsync();
        if (_outage)
        {
            _outage = false;
            await Task.Delay(OutageRecovery);
        }
        await base.DisposeAsync();
    }

    public override Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsUserAsync(ReturnsUserRequest request)
    {
        var ext = new ExtGetUserResponse
        {
            Id = request.UserId == null ? null : long.Parse(request.UserId),
            Name = request.Name
        };
        return Client.ConfigureGetUserAsync(ext).MapErrorAsync(MapError);
    }

    public override Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsUserNotFoundAsync(ReturnsUserNotFoundRequest request)
        => Client.ConfigureGetUserNotFoundAsync(request.UserId).MapErrorAsync(MapError);

    public override Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsUnavailableAsync()
    {
        _outage = true;
        return Client.ConfigureUnavailableAsync().MapErrorAsync(MapError);
    }

    public override Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsSlowAsync()
    {
        _outage = true;
        return Client.ConfigureSlowAsync().MapErrorAsync(MapError);
    }
}

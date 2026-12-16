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
    public JsonPlaceholderStubDriver(string baseUrl) : base(new JsonPlaceholderStubClient(baseUrl))
    {
    }

    public override async ValueTask DisposeAsync()
    {
        await Client.RemoveStubsAsync();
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
        return Client.ConfigureUnavailableAsync().MapErrorAsync(MapError);
    }

    public override Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsSlowAsync()
    {
        return Client.ConfigureSlowAsync().MapErrorAsync(MapError);
    }
}

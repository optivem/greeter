using Common;
using Driver.Adapter.External.JsonPlaceholder.Client;
using Driver.Port.External.JsonPlaceholder.Dtos;

namespace Driver.Adapter.External.JsonPlaceholder;

public class JsonPlaceholderRealDriver : BaseJsonPlaceholderDriver<JsonPlaceholderRealClient>
{
    public JsonPlaceholderRealDriver(string baseUrl) : base(new JsonPlaceholderRealClient(baseUrl))
    {
    }

    // No-op because the real JSONPlaceholder cannot be configured: it has its own fixed users
    public override Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsUserAsync(ReturnsUserRequest request)
        => Task.FromResult(Result.Success<JsonPlaceholderErrorResponse>());

    // No-op because the real JSONPlaceholder cannot be configured
    public override Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsUserNotFoundAsync(ReturnsUserNotFoundRequest request)
        => Task.FromResult(Result.Success<JsonPlaceholderErrorResponse>());

    public override Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsUnavailableAsync()
        => throw new NotSupportedException("The real JSONPlaceholder cannot be taken down; run this scenario against the stub only");

    public override Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsSlowAsync()
        => throw new NotSupportedException("The real JSONPlaceholder cannot be made slow; run this scenario against the stub only");
}

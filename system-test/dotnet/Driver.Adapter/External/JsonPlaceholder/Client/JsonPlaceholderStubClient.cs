using Common;
using Driver.Adapter.External.JsonPlaceholder.Client.Dtos;
using Driver.Adapter.External.JsonPlaceholder.Client.Dtos.Error;
using Driver.Adapter.Shared.Client.Http;
using Driver.Adapter.Shared.Client.WireMock;

namespace Driver.Adapter.External.JsonPlaceholder.Client;

public class JsonPlaceholderStubClient : BaseJsonPlaceholderClient
{
    private const string HealthEndpoint = "/health";
    private const string StubUsersEndpoint = "/jsonplaceholder/users";
    private const string StubApiPattern = "/jsonplaceholder/users/.*";
    private const string UnavailableMessage = "JSONPlaceholder is unavailable";
    // Far past the system's 2s outbound read timeout, so every attempt times out; also longer than all
    // retries together take, so a system without a timeout would be caught by a fail-fast assertion.
    private const int SlowResponseDelayMilliseconds = 20_000;

    private readonly JsonWireMockClient _wireMockClient;

    public JsonPlaceholderStubClient(string baseUrl) : base(baseUrl)
    {
        _wireMockClient = new JsonWireMockClient(baseUrl);
    }

    protected override void Dispose(bool disposing)
    {
        if (disposing)
            _wireMockClient.Dispose();
        base.Dispose(disposing);
    }

    public override Task<Result<VoidValue, ExtJsonPlaceholderErrorResponse>> CheckHealthAsync()
        => HttpClient.GetAsync(HealthEndpoint);

    public Task<Result<VoidValue, ExtJsonPlaceholderErrorResponse>> ConfigureGetUserAsync(ExtGetUserResponse response)
        => _wireMockClient.StubGetAsync($"{StubUsersEndpoint}/{response.Id}", HttpStatus.Ok, response)
            .MapErrorAsync(ExtJsonPlaceholderErrorResponse.From);

    /// <summary>Asking for this user answers 404; the newest stub wins over the user stubbed before.</summary>
    public Task<Result<VoidValue, ExtJsonPlaceholderErrorResponse>> ConfigureGetUserNotFoundAsync(string? userId)
        => _wireMockClient.StubGetAsync($"{StubUsersEndpoint}/{userId}", HttpStatus.NotFound)
            .MapErrorAsync(ExtJsonPlaceholderErrorResponse.From);

    /// <summary>
    /// Every user call answers 503 with a JSON error, outranking any user stubs. The body lets a test calling
    /// JSONPlaceholder directly read the outage as its error, not as a bodyless platform error page.
    /// </summary>
    public Task<Result<VoidValue, ExtJsonPlaceholderErrorResponse>> ConfigureUnavailableAsync()
        => _wireMockClient.StubGetMatchingWithBodyAsync(StubApiPattern, HttpStatus.ServiceUnavailable, ExtJsonPlaceholderErrorResponse.From(UnavailableMessage))
            .MapErrorAsync(ExtJsonPlaceholderErrorResponse.From);

    /// <summary>Every user call answers only after a delay past the system's timeout, outranking any user stubs.</summary>
    public Task<Result<VoidValue, ExtJsonPlaceholderErrorResponse>> ConfigureSlowAsync()
        => _wireMockClient.StubGetMatchingAsync(StubApiPattern, HttpStatus.Ok, SlowResponseDelayMilliseconds)
            .MapErrorAsync(ExtJsonPlaceholderErrorResponse.From);

    public Task RemoveStubsAsync() => _wireMockClient.RemoveStubsAsync();
}

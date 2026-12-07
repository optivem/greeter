using Common;
using Driver.Adapter.Api.Client.Dtos.Errors;
using Driver.Adapter.Shared.Client.Http;
using Driver.Port.Dtos;

namespace Driver.Adapter.Api.Client.Controllers;

public class GreetingController
{
    private const string Endpoint = "/api/greetings";

    private readonly JsonHttpClient<ProblemDetailResponse> _httpClient;

    public GreetingController(JsonHttpClient<ProblemDetailResponse> httpClient)
    {
        _httpClient = httpClient;
    }

    public Task<Result<GreetResponse, ProblemDetailResponse>> GreetAsync(string? userId)
        => _httpClient.GetAsync<GreetResponse>($"{Endpoint}/{Uri.EscapeDataString(userId ?? string.Empty)}");
}

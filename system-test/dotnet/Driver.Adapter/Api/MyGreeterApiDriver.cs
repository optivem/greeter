using Common;
using Driver.Adapter.Api.Client;
using Driver.Adapter.Api.Client.Dtos.Errors;
using Driver.Port;
using Driver.Port.Dtos;
using Driver.Port.Dtos.Error;

namespace Driver.Adapter.Api;

public class MyGreeterApiDriver : IMyGreeterDriver
{
    private readonly MyGreeterApiClient _apiClient;
    public MyGreeterApiDriver(string baseUrl)
    {
        _apiClient = new MyGreeterApiClient(baseUrl);
    }

    public ValueTask DisposeAsync()
    {
        _apiClient?.Dispose();
        GC.SuppressFinalize(this);
        return ValueTask.CompletedTask;
    }

    public Task<Result<GoToMyGreeterResponse, SystemError>> GoToMyGreeterAsync(GoToMyGreeterRequest request)
        => _apiClient.Health().CheckReadinessAsync()
            .MapErrorAsync(MapError)
            .MapAsync(_ => new GoToMyGreeterResponse());

    // optivem-sample:begin
    public Task<Result<GreetResponse, SystemError>> GreetAsync(GreetRequest request)
        => _apiClient.Greetings().GreetAsync(request.UserId)
            .MapErrorAsync(MapError);
    // optivem-sample:end

    private static SystemError MapError(ProblemDetailResponse problemDetail) => SystemErrorMapper.From(problemDetail);
}

using Common;
using Driver.Adapter.Ui.Client;
using Driver.Adapter.Ui.Client.Pages;
using Driver.Port.Dtos;
using Driver.Port.Dtos.Error;
using Driver.Port;
using Driver.Port.Shared;
using static Driver.Port.Shared.SystemResults;

namespace Driver.Adapter.Ui;

public class MyGreeterUiDriver : IMyGreeterDriver
{
    private readonly MyGreeterUiClient _client;
    private GreetingPage? _greetingPage;

    private MyGreeterUiDriver(MyGreeterUiClient client)
    {
        _client = client;
    }

    public async ValueTask DisposeAsync()
    {
        if (_client != null)
            await _client.DisposeAsync();
        GC.SuppressFinalize(this);
    }

    public static async Task<MyGreeterUiDriver> CreateAsync(string baseUrl)
    {
        var client = await MyGreeterUiClient.CreateAsync(baseUrl);
        return new MyGreeterUiDriver(client);
    }

    public async Task<Result<GoToMyGreeterResponse, SystemError>> GoToMyGreeterAsync(GoToMyGreeterRequest request)
    {
        _greetingPage = await _client.OpenGreetingPageAsync();

        if (!_client.IsStatusOk() || !await _client.IsPageLoadedAsync())
        {
            return Failure<GoToMyGreeterResponse>("Failed to load greeting page");
        }

        return Success(new GoToMyGreeterResponse());
    }

    public async Task<Result<GreetResponse, SystemError>> GreetAsync(GreetRequest request)
    {
        _greetingPage = await _client.OpenGreetingPageAsync();

        await _greetingPage.InputUserIdAsync(request.UserId);
        await _greetingPage.ClickGreetAsync();

        var result = await _greetingPage.GetResultAsync();
        if (result.IsFailure)
        {
            return Failure<GreetResponse>(result.Error);
        }

        return Success(new GreetResponse { Message = result.Value });
    }
}

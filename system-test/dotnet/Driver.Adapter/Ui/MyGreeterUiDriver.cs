using Common;
using Driver.Adapter.Ui.Client;
// optivem-sample:begin
using Driver.Adapter.Ui.Client.Pages;
// optivem-sample:end
using Driver.Port.Dtos;
using Driver.Port.Dtos.Error;
using Driver.Port;
using Driver.Port.Shared;
using static Driver.Port.Shared.SystemResults;

namespace Driver.Adapter.Ui;

public class MyGreeterUiDriver : IMyGreeterDriver
{
    private readonly MyGreeterUiClient _client;
    // optivem-sample:begin
    private GreetingPage? _greetingPage;
    // optivem-sample:end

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
        await _client.OpenHomePageAsync();
        // optivem-sample:begin
        await _client.WaitForGreetingPageAsync();
        // optivem-sample:end

        if (!_client.IsStatusOk() || !await _client.IsPageLoadedAsync())
        {
            return Failure<GoToMyGreeterResponse>("Failed to load home page");
        }

        return Success(new GoToMyGreeterResponse());
    }

    // optivem-sample:begin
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
    // optivem-sample:end
}

using SystemTests.TestInfrastructure.Configuration;
using Dsl.Core;
using Driver.Adapter.External.JsonPlaceholder.Client;
using Driver.Adapter.Api.Client;
using Driver.Adapter.Ui.Client;
using Xunit;

namespace SystemTests.Legacy.Mod04.Base;

public abstract class BaseClientTest : BaseConfigurableTest, IAsyncLifetime
{
    protected readonly Dsl.Core.Configuration _configuration;

    protected MyGreeterUiClient? _myGreeterUiClient;
    protected MyGreeterApiClient? _myGreeterApiClient;

    protected JsonPlaceholderRealClient? _jsonPlaceholderClient;

    protected BaseClientTest()
    {
        _configuration = LoadConfiguration();
    }

    public virtual Task InitializeAsync()
    {
        return Task.CompletedTask;
    }

    protected async Task SetUpMyGreeterUiClientAsync()
    {
        _myGreeterUiClient = await MyGreeterUiClient.CreateAsync(_configuration.MyGreeterUiBaseUrl);
    }

    protected void SetUpMyGreeterApiClient()
    {
        _myGreeterApiClient = new MyGreeterApiClient(_configuration.MyGreeterApiBaseUrl);
    }

    protected void SetUpExternalClients()
    {
        _jsonPlaceholderClient = new JsonPlaceholderRealClient(_configuration.JsonPlaceholderBaseUrl);
    }

    public virtual async Task DisposeAsync()
    {
        if (_myGreeterUiClient != null)
            await _myGreeterUiClient.DisposeAsync();
        _myGreeterApiClient?.Dispose();
        _jsonPlaceholderClient?.Dispose();
    }
}

using SystemTests.TestInfrastructure.Configuration;
using Dsl.Core;
using Driver.Port;
using Driver.Adapter.External.JsonPlaceholder;
using Driver.Adapter.Api;
using Driver.Adapter.Ui;
using Xunit;

namespace SystemTests.Legacy.Mod05.Base;

public abstract class BaseDriverTest : BaseConfigurableTest, IAsyncLifetime
{
    protected readonly Dsl.Core.Configuration _configuration;
    protected IMyGreeterDriver? _myGreeterDriver;
    protected JsonPlaceholderRealDriver? _jsonPlaceholderDriver;

    protected BaseDriverTest()
    {
        _configuration = LoadConfiguration();
    }

    public virtual Task InitializeAsync()
    {
        return Task.CompletedTask;
    }

    protected void SetUpMyGreeterApiDriver()
    {
        _myGreeterDriver = new MyGreeterApiDriver(_configuration.MyGreeterApiBaseUrl);
    }

    protected async Task SetUpMyGreeterUiDriverAsync()
    {
        _myGreeterDriver = await MyGreeterUiDriver.CreateAsync(_configuration.MyGreeterUiBaseUrl);
    }

    protected void SetUpExternalDrivers()
    {
        _jsonPlaceholderDriver = new JsonPlaceholderRealDriver(_configuration.JsonPlaceholderBaseUrl);
    }

    public virtual async Task DisposeAsync()
    {
        if (_myGreeterDriver != null)
            await _myGreeterDriver.DisposeAsync();
        _jsonPlaceholderDriver?.Dispose();
    }
}

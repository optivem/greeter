using SystemTests.TestInfrastructure.Configuration;
using Dsl.Core;
using Driver.Adapter.Api;
using Driver.Adapter.Ui;
using Dsl.Core.UseCase;
using Driver.Port;
using Driver.Adapter.External.JsonPlaceholder;
using Optivem.Testing;
using Xunit;

namespace SystemTests.Legacy.Mod06.Base;

public abstract class BaseChannelDriverTest : BaseConfigurableTest, IAsyncLifetime
{
    protected IMyGreeterDriver? _myGreeterDriver;
    protected JsonPlaceholderRealDriver? _jsonPlaceholderDriver;

    public virtual async Task InitializeAsync()
    {
        await SetupDrivers();
    }

    private async Task SetupDrivers()
    {
        var configuration = LoadConfiguration();

        // Only create the MyGreeter driver if channel context is set (for channel-parameterized tests)
        // For non-channel tests (like JSONPlaceholder), skip MyGreeter driver creation
        try
        {
            _myGreeterDriver = await CreateMyGreeterDriverAsync(configuration);
        }
        catch (InvalidOperationException ex) when (ex.Message.Contains("Channel type is not set"))
        {
            _myGreeterDriver = null;
        }

        _jsonPlaceholderDriver = new JsonPlaceholderRealDriver(configuration.JsonPlaceholderBaseUrl);
    }

    public virtual async Task DisposeAsync()
    {
        if (_myGreeterDriver != null)
            await _myGreeterDriver.DisposeAsync();

        _jsonPlaceholderDriver?.Dispose();
    }

    protected async Task SetChannelAsync(Channel channel)
    {
        ChannelContext.Set(channel.Type);
        await SetupDrivers();
    }

    private static async Task<IMyGreeterDriver?> CreateMyGreeterDriverAsync(Dsl.Core.Configuration configuration)
    {
        var channelType = ChannelContext.Get();

        if (channelType == ChannelType.UI)
        {
            return await MyGreeterUiDriver.CreateAsync(configuration.MyGreeterUiBaseUrl);
        }
        else if (channelType == ChannelType.API)
        {
            return new MyGreeterApiDriver(configuration.MyGreeterApiBaseUrl);
        }
        else
        {
            throw new InvalidOperationException($"Unknown channel: {channelType}");
        }
    }
}

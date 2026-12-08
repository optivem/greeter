using Dsl.Port;
using Dsl.Core.External.JsonPlaceholder;
using Driver.Port.External.JsonPlaceholder;
using Driver.Adapter.Api;
using Driver.Adapter.Ui;
using Dsl.Core.UseCase;
using Driver.Port;
using Optivem.Testing;
using Dsl.Core.Shared;
using Driver.Adapter.External.JsonPlaceholder;
using MyCompany.MyGreeter.SystemTest.Channel;

namespace Dsl.Core;

public class UseCaseDsl : IAsyncDisposable
{
    private const string StaticChannel = ChannelType.API;

    private readonly UseCaseContext _context;
    private readonly Configuration _configuration;
    private readonly Dictionary<string, MyGreeterDsl> _myGreeters = new();
    private JsonPlaceholderDsl? _jsonPlaceholder;

    public UseCaseDsl(Configuration configuration)
    {
        _context = new UseCaseContext(configuration.ExternalSystemMode);
        _configuration = configuration;
    }

    public async Task<MyGreeterDsl> MyGreeter(ChannelMode mode, Channel channel)
    {
        var channelType = ResolveMyGreeterChannel(mode, channel);
        return await GetOrCreateMyGreeter(channelType);
    }

    public async Task<MyGreeterDsl> MyGreeter(Channel channel)
    {
        return await MyGreeter(_configuration.ChannelMode, channel);
    }

    private async Task<MyGreeterDsl> GetOrCreateMyGreeter(string channelType)
    {
        if (!_myGreeters.TryGetValue(channelType, out var myGreeter))
        {
            var driver = await CreateMyGreeterDriverForChannelAsync(channelType);
            myGreeter = await MyGreeterDsl.CreateAsync(driver, _context);
            _myGreeters[channelType] = myGreeter;
        }
        return myGreeter;
    }

    private static string ResolveMyGreeterChannel(ChannelMode mode, Channel channel)
    {
        var channelType = mode switch
        {
            ChannelMode.Static => StaticChannel,
            ChannelMode.Dynamic => channel.Type,
            _ => throw new InvalidOperationException($"Unknown channel mode: {mode}")
        };
        Console.WriteLine($"[ChannelMode] mode={mode} → channel={channelType}");
        return channelType;
    }

    public async Task<MyGreeterDsl> ApiMyGreeter() => await GetOrCreateMyGreeter(StaticChannel);

    public JsonPlaceholderDsl JsonPlaceholder() =>
        GetOrCreate(ref _jsonPlaceholder, () => new JsonPlaceholderDsl(CreateJsonPlaceholderDriver(), _context));


    private async Task<IMyGreeterDriver> CreateMyGreeterDriverForChannelAsync(string channelType)
    {
        return channelType switch
        {
            ChannelType.UI => await MyGreeterUiDriver.CreateAsync(_configuration.MyGreeterUiBaseUrl),
            ChannelType.API => new MyGreeterApiDriver(_configuration.MyGreeterApiBaseUrl),
            _ => throw new InvalidOperationException($"Unknown channel type: {channelType}")
        };
    }

    private IJsonPlaceholderDriver CreateJsonPlaceholderDriver()
    {
        return _context.ExternalSystemMode switch
        {
            ExternalSystemMode.Real => new JsonPlaceholderRealDriver(_configuration.JsonPlaceholderBaseUrl),
            ExternalSystemMode.Stub => new JsonPlaceholderStubDriver(_configuration.JsonPlaceholderBaseUrl),
            _ => throw new InvalidOperationException($"Unknown external system mode: {_context.ExternalSystemMode}")
        };
    }

    public async ValueTask DisposeAsync()
    {
        foreach (var myGreeter in _myGreeters.Values)
            await myGreeter.DisposeAsync();

        if (_jsonPlaceholder != null)
            await _jsonPlaceholder.DisposeAsync();

        ChannelContext.Clear();

        GC.SuppressFinalize(this);
    }

    private static T GetOrCreate<T>(ref T? instance, Func<T> supplier) where T : class
    {
        return instance ??= supplier();
    }
}

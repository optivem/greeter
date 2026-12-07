using Dsl.Port;
using Dsl.Core.Shared;

namespace Dsl.Core;

public class Configuration
{
    private readonly string myGreeterUiBaseUrl;
    private readonly string myGreeterApiBaseUrl;
    private readonly string jsonPlaceholderBaseUrl;
    private readonly ExternalSystemMode externalSystemMode;
    private readonly ChannelMode channelMode;

    public Configuration(string myGreeterUiBaseUrl, string myGreeterApiBaseUrl, string jsonPlaceholderBaseUrl,
        ExternalSystemMode externalSystemMode, ChannelMode channelMode = ChannelMode.Dynamic)
    {
        this.myGreeterUiBaseUrl = myGreeterUiBaseUrl;
        this.myGreeterApiBaseUrl = myGreeterApiBaseUrl;
        this.jsonPlaceholderBaseUrl = jsonPlaceholderBaseUrl;
        this.externalSystemMode = externalSystemMode;
        this.channelMode = channelMode;
    }

    public string MyGreeterUiBaseUrl => myGreeterUiBaseUrl;
    public string MyGreeterApiBaseUrl => myGreeterApiBaseUrl;
    public string JsonPlaceholderBaseUrl => jsonPlaceholderBaseUrl;

    public ExternalSystemMode ExternalSystemMode => externalSystemMode;
    public ChannelMode ChannelMode => channelMode;
}

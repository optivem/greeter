using System.Text.Json;
using System.Net.Http.Headers;
using Driver.Adapter.Shared.Client.Http;
using Driver.Adapter.Shared.Client.Playwright;
using Microsoft.Playwright;
using SystemTests.TestInfrastructure.Configuration;
using Dsl.Core;
using Xunit;

namespace SystemTests.Legacy.Mod03.Base;

public abstract class BaseRawTest : BaseConfigurableTest, IAsyncLifetime
{
    protected readonly Dsl.Core.Configuration _configuration;

    protected IPlaywright? myGreeterUiPlaywright;
    protected IBrowser? myGreeterUiBrowser;
    protected IBrowserContext? myGreeterUiBrowserContext;
    protected IPage? myGreeterUiPage;
    protected HttpClient? _myGreeterApiHttpClient;

    protected HttpClient? _jsonPlaceholderHttpClient;

    protected JsonSerializerOptions? _httpObjectMapper;

    protected BaseRawTest()
    {
        _configuration = LoadConfiguration();
    }

    public virtual Task InitializeAsync()
    {
        return Task.CompletedTask;
    }

    protected async Task SetUpMyGreeterBrowserAsync()
    {
        myGreeterUiPlaywright = await Playwright.CreateAsync();

        var launchOptions = new BrowserTypeLaunchOptions
        {
            Headless = true
        };

        myGreeterUiBrowser = await myGreeterUiPlaywright.Chromium.LaunchAsync(launchOptions);

        var contextOptions = new BrowserNewContextOptions
        {
            ViewportSize = new ViewportSize { Width = 1920, Height = 1080 },
            StorageStatePath = null
        };

        myGreeterUiBrowserContext = await myGreeterUiBrowser.NewContextAsync(contextOptions);
        myGreeterUiPage = await myGreeterUiBrowserContext.NewPageAsync();
    }

    protected void SetUpMyGreeterHttpClient()
    {
        _myGreeterApiHttpClient = new HttpClient();
        if (_httpObjectMapper == null)
        {
            _httpObjectMapper = CreateObjectMapper();
        }
    }

    protected void SetUpExternalHttpClients()
    {
        _jsonPlaceholderHttpClient = new HttpClient();
        _httpObjectMapper = CreateObjectMapper();
    }

    private static JsonSerializerOptions CreateObjectMapper()
    {
        return new JsonSerializerOptions
        {
            PropertyNameCaseInsensitive = true
        };
    }

    public virtual async Task DisposeAsync()
    {
        if (myGreeterUiPage != null)
            await myGreeterUiPage.CloseAsync();
        if (myGreeterUiBrowserContext != null)
            await myGreeterUiBrowserContext.CloseAsync();
        if (myGreeterUiBrowser != null)
            await myGreeterUiBrowser.CloseAsync();
        myGreeterUiPlaywright?.Dispose();

        _myGreeterApiHttpClient?.Dispose();
        _jsonPlaceholderHttpClient?.Dispose();
    }
}












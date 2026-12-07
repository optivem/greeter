using Microsoft.Playwright;
using Driver.Adapter.Ui.Client.Pages;
using Driver.Adapter.Shared.Client.Playwright;
using System.Net;
using PlaywrightGateway = Driver.Adapter.Shared.Client.Playwright.PageClient;
namespace Driver.Adapter.Ui.Client;
public class MyGreeterUiClient : IAsyncDisposable
{
    // Default: headless mode (browser not visible)
    // To see browser during debugging, set: HEADED=true or PLAYWRIGHT_HEADED=true
    private static readonly bool IsHeadless = Environment.GetEnvironmentVariable("HEADED") != "true";
    private const string ContentType = "content-type";
    private const string TextHtml = "text/html";
    private const string HtmlOpeningTag = "<html";
    private const string HtmlClosingTag = "</html>";

    private readonly string _baseUrl;
    private readonly IBrowser _browser;
    private IBrowserContext _context;
    private IPage _page;
    private GreetingPage _greetingPage;
    private IResponse? _response;

    private MyGreeterUiClient(string baseUrl, IBrowser browser, IBrowserContext context, IPage page, GreetingPage greetingPage)
    {
        _baseUrl = baseUrl;
        _browser = browser;
        _context = context;
        _page = page;
        _greetingPage = greetingPage;
    }

    public static async Task<MyGreeterUiClient> CreateAsync(string baseUrl)
    {
        await WarmUpOnceAsync(baseUrl);
        var browser = await BrowserPool.RentAsync(IsHeadless);
        var (context, page, greetingPage) = await OpenSessionAsync(browser, baseUrl);
        return new MyGreeterUiClient(baseUrl, browser, context, page, greetingPage);
    }

    private static readonly object WarmUpLock = new();
    private static Task? _warmUp;

    /// <summary>
    /// Once per test process, before the first UI test opens its session: one home-page load through the shared
    /// <see cref="BrowserPool"/>. Every test that starts meanwhile waits for it. On a fresh stack the first parallel
    /// batch of page loads otherwise stalls all at once on the cold app. A failed warm-up is reported and the tests
    /// go on, so each one fails on its own cause.
    /// </summary>
    private static Task WarmUpOnceAsync(string baseUrl)
    {
        lock (WarmUpLock)
        {
            return _warmUp ??= WarmUpAsync(baseUrl);
        }
    }

    private static async Task WarmUpAsync(string baseUrl)
    {
        var browser = await BrowserPool.RentAsync(IsHeadless);
        try
        {
            var (context, page, _) = await OpenSessionAsync(browser, baseUrl);
            try
            {
                await page.GotoAsync(baseUrl);
            }
            finally
            {
                await context.CloseAsync();
            }
        }
        catch (Exception e)
        {
            Console.Error.WriteLine($"UI warm-up against {baseUrl} failed, the tests go on without it: {e.Message}");
        }
        finally
        {
            BrowserPool.Return(browser);
        }
    }

    private static async Task<(IBrowserContext Context, IPage Page, GreetingPage GreetingPage)> OpenSessionAsync(
        IBrowser browser, string baseUrl)
    {
        // Create isolated browser context with specific configuration
        var contextOptions = new BrowserNewContextOptions
        {
            ViewportSize = new ViewportSize { Width = 1920, Height = 1080 },
            StorageStatePath = null // Ensure complete isolation between parallel tests
        };
        var context = await browser.NewContextAsync(contextOptions);

        // Each test gets its own page
        var page = await context.NewPageAsync();
        var greetingPage = new GreetingPage(new PlaywrightGateway(page, baseUrl));
        return (context, page, greetingPage);
    }

    /// <summary>Opens the greeting page, the home page, and waits until its user id input is shown.</summary>
    public async Task<GreetingPage> OpenGreetingPageAsync()
    {
        _response = await _page.GotoAsync(_baseUrl);
        await new PlaywrightGateway(_page, _baseUrl).WaitForVisibleAsync(GreetingPage.ReadySelector);
        return _greetingPage;
    }

    public bool IsStatusOk()
    {
        return _response?.Status == ((int)HttpStatusCode.OK);
    }

    public async Task<bool> IsPageLoadedAsync()
    {
        if (_response == null || _response.Status != ((int)HttpStatusCode.OK))
        {
            return false;
        }
        var contentType = _response.Headers.TryGetValue(ContentType, out var contentTypeValue) ? contentTypeValue : null;
        if (contentType == null || !contentType.StartsWith(TextHtml))
        {
            return false;
        }
        var pageContent = await _page.ContentAsync();
        return pageContent != null &&
               pageContent.Contains(HtmlOpeningTag) &&
               pageContent.Contains(HtmlClosingTag);
    }
    public async ValueTask DisposeAsync()
    {
        if (_page != null)
            await _page.CloseAsync();
        if (_context != null)
            await _context.CloseAsync();
        // The browser is shared (BrowserPool): hand it to the next test instead of closing it.
        if (_browser != null)
            BrowserPool.Return(_browser);
        GC.SuppressFinalize(this);
    }
}

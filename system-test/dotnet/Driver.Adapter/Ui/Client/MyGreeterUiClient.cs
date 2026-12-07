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
    private const string HomeReadySelector = "a[href='/order-history']";

    private const string ProductPath = "/products/";
    private const string CartPath = "/cart";
    private const string CheckoutPath = "/checkout";
    private const string ProfilePath = "/account";
    private const string ProceedToCheckoutSelector = "a[aria-label='Proceed to Checkout']";

    private readonly string _baseUrl;
    private readonly IBrowser _browser;
    private IBrowserContext _context;
    private IPage _page;
    private HomePage _homePage;
    private IResponse? _response;

    private MyGreeterUiClient(string baseUrl, IBrowser browser, IBrowserContext context, IPage page, HomePage homePage)
    {
        _baseUrl = baseUrl;
        _browser = browser;
        _context = context;
        _page = page;
        _homePage = homePage;
    }

    public static async Task<MyGreeterUiClient> CreateAsync(string baseUrl)
    {
        await WarmUpOnceAsync(baseUrl);
        var browser = await BrowserPool.RentAsync(IsHeadless);
        var (context, page, homePage) = await OpenSessionAsync(browser, baseUrl);
        return new MyGreeterUiClient(baseUrl, browser, context, page, homePage);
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

    private static async Task<(IBrowserContext Context, IPage Page, HomePage HomePage)> OpenSessionAsync(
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
        var homePage = new HomePage(new PlaywrightGateway(page, baseUrl));
        return (context, page, homePage);
    }

    public async Task<HomePage> OpenHomePageAsync()
    {
        _response = await _page.GotoAsync(_baseUrl);
        await new PlaywrightGateway(_page, _baseUrl).WaitForVisibleAsync(HomeReadySelector);
        return _homePage;
    }

    /// <summary>Opens the catalog, the home page, in the current session.</summary>
    public async Task<CatalogPage> OpenCatalogAsync()
    {
        await OpenHomePageAsync();
        return new CatalogPage(new PlaywrightGateway(_page, _baseUrl));
    }

    /// <summary>Opens the catalog in a fresh session.</summary>
    public async Task<CatalogPage> OpenCatalogInNewSessionAsync()
    {
        await StartNewSessionAsync();
        return await OpenCatalogAsync();
    }

    /// <summary>Opens the catalog in the current session.</summary>
    public Task<CatalogPage> OpenCatalogInSessionAsync() => OpenCatalogAsync();

    /// <summary>Replaces the browser session with a fresh one: no cart, no storage.</summary>
    public async Task StartNewSessionAsync()
    {
        await _page.CloseAsync();
        await _context.CloseAsync();
        (_context, _page, _homePage) = await OpenSessionAsync(_browser, _baseUrl);
        _response = null;
    }

    /// <summary>Opens a product by its page address, in the current session.</summary>
    public async Task<ProductPage> OpenProductPageAsync(string sku)
    {
        var path = ProductPath + Uri.EscapeDataString(sku);
        _response = await _page.GotoAsync(_baseUrl + path);
        var pageClient = new PlaywrightGateway(_page, _baseUrl);
        await pageClient.WaitForVisibleAsync(ProductPage.ReadySelector);
        return new ProductPage(pageClient);
    }

    /// <summary>
    /// Leaves the site in the same browser: the page is closed and a new, blank one takes its place, keeping the
    /// browser's cookies and storage. Open a page to come back.
    /// </summary>
    public async Task RevisitAsync()
    {
        await _page.CloseAsync();
        _page = await _context.NewPageAsync();
        _homePage = new HomePage(new PlaywrightGateway(_page, _baseUrl));
        _response = null;
    }

    public HomePage CurrentPageInSession() => new(new PlaywrightGateway(_page, _baseUrl));

    /// <summary>The serious and critical axe violations of the page that is open, in the current session.</summary>
    public Task<List<string>> AccessibilityViolationsAsync() => SessionPageClient().ReadAccessibilityViolationsAsync();

    /// <summary>The page client of the current session.</summary>
    public PlaywrightGateway SessionPageClient() => new(_page, _baseUrl);

    /// <summary>Opens the checkout by its page address in the current session, and waits until the app shows where it sent the user.</summary>
    public async Task OpenCheckoutPageAsync()
    {
        _response = await _page.GotoAsync(_baseUrl + CheckoutPath);
        await WaitForCheckoutOutcomeAsync();
    }

    /// <summary>Opens the cart in the current session and follows its "Proceed to checkout", like <see cref="OpenCheckoutPageAsync"/>.</summary>
    public async Task ProceedToCheckoutFromCartAsync()
    {
        var cartPage = await OpenCartPageAsync();
        await cartPage.WaitForLoadedAsync();
        await SessionPageClient().ClickAsync(ProceedToCheckoutSelector);
        await WaitForCheckoutOutcomeAsync();
    }

    public string CurrentPath() => new Uri(_page.Url).AbsolutePath;

    private Task WaitForCheckoutOutcomeAsync()
        => _page.WaitForSelectorAsync(CheckoutPage.ReadySelector + ", " + CartPage.ReadySelector);

    /// <summary>Opens the cart in the current session.</summary>
    public async Task<CartPage> OpenCartPageAsync()
    {
        _response = await _page.GotoAsync(_baseUrl + CartPath);
        return new CartPage(new PlaywrightGateway(_page, _baseUrl));
    }

    /// <summary>Opens the profile by its page address and waits until it has loaded.</summary>
    public async Task<ProfilePage> OpenProfilePageAsync()
    {
        _response = await _page.GotoAsync(_baseUrl + ProfilePath);
        var profilePage = new ProfilePage(new PlaywrightGateway(_page, _baseUrl));
        await profilePage.WaitForLoadedAsync();
        return profilePage;
    }

    /// <summary>Opens an order by its URL, not through the order history.</summary>
    public async Task<OrderDetailsPage> OpenOrderDetailsPageAsync(string? orderNumber)
    {
        var encodedOrderNumber = Uri.EscapeDataString(orderNumber ?? string.Empty);
        _response = await _page.GotoAsync($"{_baseUrl}/order-details/{encodedOrderNumber}");
        return new OrderDetailsPage(new PlaywrightGateway(_page, _baseUrl));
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

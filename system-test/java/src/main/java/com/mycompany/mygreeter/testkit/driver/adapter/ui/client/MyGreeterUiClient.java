package com.mycompany.mygreeter.testkit.driver.adapter.ui.client;

import com.microsoft.playwright.*;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.CartPage;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.CatalogPage;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.CheckoutPage;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.HomePage;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.OrderDetailsPage;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.ProductPage;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.ProfilePage;
import com.mycompany.mygreeter.testkit.common.Closer;
import com.mycompany.mygreeter.testkit.driver.adapter.shared.client.playwright.PageClient;

import org.springframework.http.HttpStatus;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;


public class MyGreeterUiClient implements AutoCloseable {
    private static final String PRODUCT_PATH = "/products/";
    private static final String CART_PATH = "/cart";
    private static final String CHECKOUT_PATH = "/checkout";
    private static final String PROCEED_TO_CHECKOUT_SELECTOR = "a[aria-label='Proceed to Checkout']";
    private static final String PROFILE_PATH = "/account";
    private static final String CONTENT_TYPE = "content-type";
    private static final String TEXT_HTML = "text/html";
    private static final String HTML_OPENING_TAG = "<html";
    private static final String HTML_CLOSING_TAG = "</html>";

    private static final String HOME_READY_SELECTOR = "a[href='/order-history']";

    private final String baseUrl;
    private final Browser browser;
    private BrowserContext context;
    private Page page;
    private PageClient pageClient;
    private HomePage homePage;

    private Response response;

    public MyGreeterUiClient(String baseUrl, Browser browser) {
        this.baseUrl = baseUrl;
        this.browser = browser;
        open();
    }

    private void open() {
        // Create isolated browser context for this test instance
        var contextOptions = new Browser.NewContextOptions()
                .setViewportSize(1920, 1080)
                // Ensure complete isolation between parallel tests
                .setStorageStatePath(null);

        this.context = browser.newContext(contextOptions);

        // Each test gets its own page
        this.page = context.newPage();

        this.pageClient = new PageClient(page);
        this.homePage = new HomePage(pageClient);
        this.response = null;
    }

    /** Replaces the browser session with a fresh one: no cart, no storage. */
    public void startNewSession() {
        close();
        open();
    }

    /** Opens a product by its page address, in the current session. */
    public ProductPage openProductPage(String sku) {
        var path = PRODUCT_PATH + URLEncoder.encode(sku, StandardCharsets.UTF_8).replace("+", "%20");
        response = page.navigate(baseUrl + path);
        pageClient.waitForVisible(ProductPage.READY_SELECTOR);
        return new ProductPage(pageClient);
    }

    /** Opens the catalog in the current session. */
    public CatalogPage openCatalogInSession() {
        return openCatalog();
    }

    /**
     * Leaves the site in the same browser: the page is closed and a new, blank one takes its place, keeping the
     * browser's cookies and storage. Open a page to come back.
     */
    public void revisit() {
        Closer.close(page);
        page = context.newPage();
        pageClient = new PageClient(page);
        homePage = new HomePage(pageClient);
    }

    /** The page that is open, read for what every page shows, such as the header's cart badge. */
    public HomePage currentPageInSession() {
        return new HomePage(pageClient);
    }

    /** The serious and critical axe violations of the page that is open, in the current session. */
    public List<String> accessibilityViolations() {
        return pageClient.readAccessibilityViolations();
    }

    /** The page client of the current session. */
    public PageClient sessionPageClient() {
        return pageClient;
    }

    /** Opens the checkout by its page address in the current session, and waits until the app shows where it sent the user. */
    public void openCheckoutPage() {
        response = page.navigate(baseUrl + CHECKOUT_PATH);
        waitForCheckoutOutcome();
    }

    /** Opens the cart in the current session and follows its "Proceed to checkout", like {@link #openCheckoutPage()}. */
    public void proceedToCheckoutFromCart() {
        var cartPage = openCartPage();
        cartPage.waitForLoaded();
        pageClient.click(PROCEED_TO_CHECKOUT_SELECTOR);
        waitForCheckoutOutcome();
    }

    /** The path of the page address that is open, such as "/cart". */
    public String currentPath() {
        return java.net.URI.create(page.url()).getPath();
    }

    private void waitForCheckoutOutcome() {
        page.waitForSelector(CheckoutPage.READY_SELECTOR + ", " + CartPage.READY_SELECTOR);
    }

    /** Opens the cart in the current session. */
    public CartPage openCartPage() {
        response = page.navigate(baseUrl + CART_PATH);
        return new CartPage(pageClient);
    }

    public HomePage openHomePage() {
        response = page.navigate(baseUrl);
        pageClient.waitForVisible(HOME_READY_SELECTOR);
        return homePage;
    }

    /** Opens the catalog, the home page, in the current session. */
    public CatalogPage openCatalog() {
        openHomePage();
        return new CatalogPage(pageClient);
    }

    /** Opens the catalog in a fresh session. */
    public CatalogPage openCatalogInNewSession() {
        startNewSession();
        return openCatalog();
    }

    /** Opens the profile by its page address and waits until it has loaded. */
    public ProfilePage openProfilePage() {
        response = page.navigate(baseUrl + PROFILE_PATH);
        var profilePage = new ProfilePage(pageClient);
        profilePage.waitForLoaded();
        return profilePage;
    }

    /** Opens an order by its URL, not through the order history. */
    public OrderDetailsPage openOrderDetailsPage(String orderNumber) {
        var encodedOrderNumber = URLEncoder.encode(orderNumber, StandardCharsets.UTF_8).replace("+", "%20");
        response = page.navigate(baseUrl + "/order-details/" + encodedOrderNumber);
        return new OrderDetailsPage(pageClient);
    }

    public boolean isStatusOk() {
        return response.status() == HttpStatus.OK.value();
    }

    public boolean isPageLoaded() {
        if (response == null || response.status() != HttpStatus.OK.value()) {
            return false;
        }

        var contentType = response.headers().get(CONTENT_TYPE);
        if (contentType == null || !contentType.startsWith(TEXT_HTML)) {
            return false;
        }

        var pageContent = page.content();
        return pageContent != null && pageContent.contains(HTML_OPENING_TAG) && pageContent.contains(HTML_CLOSING_TAG);
    }

    @Override
    public void close() {
        Closer.close(page);
        Closer.close(context);
        // Don't close browser - it's shared and managed by test lifecycle infrastructure
    }
}

package com.mycompany.mygreeter.testkit.driver.adapter.ui.client;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.mycompany.mygreeter.testkit.common.Closer;
import com.mycompany.mygreeter.testkit.driver.adapter.shared.client.playwright.PageClient;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.GreetingPage;

import org.springframework.http.HttpStatus;

public class MyGreeterUiClient implements AutoCloseable {
    private static final String CONTENT_TYPE = "content-type";
    private static final String TEXT_HTML = "text/html";
    private static final String HTML_OPENING_TAG = "<html";
    private static final String HTML_CLOSING_TAG = "</html>";

    private final String baseUrl;
    private final Browser browser;
    private BrowserContext context;
    private Page page;
    private PageClient pageClient;
    private GreetingPage greetingPage;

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
        this.greetingPage = new GreetingPage(pageClient);
        this.response = null;
    }

    /** Opens the greeting page, the home page, and waits until its user id input is shown. */
    public GreetingPage openGreetingPage() {
        response = page.navigate(baseUrl);
        pageClient.waitForVisible(GreetingPage.READY_SELECTOR);
        return greetingPage;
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

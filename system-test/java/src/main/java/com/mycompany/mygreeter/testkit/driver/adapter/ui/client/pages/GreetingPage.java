package com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages;

import com.mycompany.mygreeter.testkit.driver.adapter.shared.client.playwright.PageClient;

/** The greeting page: a user id input, a Greet button, and the result as a notification. */
public class GreetingPage extends BasePage {
    private static final String USER_ID_INPUT_SELECTOR = "[aria-label=\"User Id\"]";
    public static final String READY_SELECTOR = USER_ID_INPUT_SELECTOR;
    private static final String GREET_BUTTON_SELECTOR = "[aria-label=\"Greet\"]";

    public GreetingPage(PageClient pageClient) {
        super(pageClient);
    }

    public void inputUserId(String userId) {
        pageClient.fill(USER_ID_INPUT_SELECTOR, userId);
    }

    public void clickGreet() {
        pageClient.click(GREET_BUTTON_SELECTOR);
    }
}

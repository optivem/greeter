import { test as base } from '@playwright/test';
import { chromium } from '@playwright/test';
import type { Browser } from '@playwright/test';
import { loadConfiguration } from '../../../../config/configuration-loader.js';
import { MyGreeterApiClient } from '../../../../src/testkit/driver/adapter/api/client/MyGreeterApiClient.js';
import { MyGreeterUiClient } from '../../../../src/testkit/driver/adapter/ui/client/MyGreeterUiClient.js';
import { JsonPlaceholderRealClient } from '../../../../src/testkit/driver/adapter/external/jsonplaceholder/client/JsonPlaceholderRealClient.js';

const config = loadConfiguration();

// Client fixtures for API tests
export const apiTest = base.extend<{ myGreeterApiClient: MyGreeterApiClient; jsonPlaceholderClient: JsonPlaceholderRealClient }>({
    myGreeterApiClient: async ({}, use) => {
        await use(new MyGreeterApiClient(config.myGreeter.backendApiUrl));
    },
    jsonPlaceholderClient: async ({}, use) => {
        await use(new JsonPlaceholderRealClient(config.externalSystems.jsonPlaceholder.url));
    },
});

// Client fixtures for UI tests
export const uiTest = base.extend<{ myGreeterUiClient: MyGreeterUiClient; _myGreeterBrowser: Browser; jsonPlaceholderClient: JsonPlaceholderRealClient }>({
    _myGreeterBrowser: async ({}, use) => {
        const browser = await chromium.launch();
        await use(browser);
        await browser.close();
    },
    myGreeterUiClient: async ({ _myGreeterBrowser }, use) => {
        const client = new MyGreeterUiClient(config.myGreeter.frontendUrl, _myGreeterBrowser);
        await use(client);
        await client.close();
    },
    jsonPlaceholderClient: async ({}, use) => {
        await use(new JsonPlaceholderRealClient(config.externalSystems.jsonPlaceholder.url));
    },
});

export { expect } from '@playwright/test';
export { config };

import { test as base } from '@playwright/test';
import { chromium } from '@playwright/test';
import type { Browser } from '@playwright/test';
import { loadConfiguration } from '../../../../config/configuration-loader.js';
import { MyGreeterApiClient } from '../../../../src/testkit/driver/adapter/api/client/MyGreeterApiClient.js';
import { MyGreeterUiClient } from '../../../../src/testkit/driver/adapter/ui/client/MyGreeterUiClient.js';
import { ErpRealClient } from '../../../../src/testkit/driver/adapter/external/erp/client/ErpRealClient.js';

const config = loadConfiguration();

// Client fixtures for API tests
export const apiTest = base.extend<{ myGreeterApiClient: MyGreeterApiClient; erpClient: ErpRealClient }>({
    myGreeterApiClient: async ({}, use) => {
        await use(new MyGreeterApiClient(config.myGreeter.backendApiUrl, config.keycloakUrl));
    },
    erpClient: async ({}, use) => {
        await use(new ErpRealClient(config.externalSystems.erp.url));
    },
});

// Client fixtures for UI tests
export const uiTest = base.extend<{ myGreeterUiClient: MyGreeterUiClient; _myGreeterBrowser: Browser; erpClient: ErpRealClient }>({
    _myGreeterBrowser: async ({}, use) => {
        const browser = await chromium.launch();
        await use(browser);
        await browser.close();
    },
    myGreeterUiClient: async ({ _myGreeterBrowser }, use) => {
        const client = new MyGreeterUiClient(config.myGreeter.frontendUrl, _myGreeterBrowser, config.keycloakUrl);
        await use(client);
        await client.close();
    },
    erpClient: async ({}, use) => {
        await use(new ErpRealClient(config.externalSystems.erp.url));
    },
});

export { expect } from '@playwright/test';
export { config };

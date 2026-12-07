import { test as base } from '@playwright/test';
import { chromium } from '@playwright/test';
import type { Browser, BrowserContext, Page } from '@playwright/test';
import { loadConfiguration } from '../../../../config/configuration-loader.js';
import { MyGreeterApiClient } from '../../../../src/testkit/driver/adapter/api/client/MyGreeterApiClient.js';
import { ErpRealClient } from '../../../../src/testkit/driver/adapter/external/erp/client/ErpRealClient.js';
import { TaxRealClient } from '../../../../src/testkit/driver/adapter/external/tax/client/TaxRealClient.js';

const config = loadConfiguration();

export const apiTest = base.extend<{ myGreeterApiClient: MyGreeterApiClient; erpClient: ErpRealClient; taxClient: TaxRealClient }>({
    myGreeterApiClient: async ({}, use) => {
        await use(new MyGreeterApiClient(config.myGreeter.backendApiUrl, config.keycloakUrl));
    },
    erpClient: async ({}, use) => {
        await use(new ErpRealClient(config.externalSystems.erp.url));
    },
    taxClient: async ({}, use) => {
        await use(new TaxRealClient(config.externalSystems.tax.url));
    },
});

export const uiTest = base.extend<{ myGreeterPage: Page; myGreeterUiUrl: string; _myGreeterBrowser: Browser; _myGreeterContext: BrowserContext }>({
    myGreeterUiUrl: async ({}, use) => {
        await use(config.myGreeter.frontendUrl);
    },
    _myGreeterBrowser: async ({}, use) => {
        const browser = await chromium.launch();
        await use(browser);
        await browser.close();
    },
    _myGreeterContext: async ({ _myGreeterBrowser }, use) => {
        const context = await _myGreeterBrowser.newContext({ viewport: { width: 1920, height: 1080 } });
        await use(context);
        await context.close();
    },
    myGreeterPage: async ({ _myGreeterContext }, use) => {
        const page = await _myGreeterContext.newPage();
        await use(page);
        await page.close();
    },
});

export { expect } from '@playwright/test';
export { config };

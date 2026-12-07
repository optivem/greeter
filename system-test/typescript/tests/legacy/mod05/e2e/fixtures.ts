import { test as base } from '@playwright/test';
import { chromium } from '@playwright/test';
import type { Browser } from '@playwright/test';
import { loadConfiguration } from '../../../../config/configuration-loader.js';
import type { MyGreeterDriver } from '../../../../src/testkit/driver/port/my-greeter-driver.js';
import type { ErpDriver } from '../../../../src/testkit/driver/port/external/erp/erp-driver.js';
import type { TaxDriver } from '../../../../src/testkit/driver/port/external/tax/tax-driver.js';
import { MyGreeterApiDriver } from '../../../../src/testkit/driver/adapter/api/my-greeter-api-driver.js';
import { MyGreeterUiDriver } from '../../../../src/testkit/driver/adapter/ui/my-greeter-ui-driver.js';
import { ErpRealDriver } from '../../../../src/testkit/driver/adapter/external/erp/erp-real-driver.js';
import { TaxRealDriver } from '../../../../src/testkit/driver/adapter/external/tax/tax-real-driver.js';

const config = loadConfiguration();

// Driver fixtures for API tests
export const apiTest = base.extend<{ myGreeterDriver: MyGreeterDriver; erpDriver: ErpDriver; taxDriver: TaxDriver }>({
    myGreeterDriver: async ({}, use) => {
        const driver = new MyGreeterApiDriver(config.myGreeter.backendApiUrl, config.keycloakUrl);
        await use(driver);
        await driver.close();
    },
    erpDriver: async ({}, use) => {
        const driver = new ErpRealDriver(config.externalSystems.erp.url);
        await use(driver);
        await driver.close();
    },
    taxDriver: async ({}, use) => {
        const driver = new TaxRealDriver(config.externalSystems.tax.url);
        await use(driver);
        await driver.close();
    },
});

// Driver fixtures for UI tests
export const uiTest = base.extend<{ myGreeterDriver: MyGreeterDriver; erpDriver: ErpDriver; taxDriver: TaxDriver; _myGreeterBrowser: Browser }>({
    _myGreeterBrowser: async ({}, use) => {
        const browser = await chromium.launch();
        await use(browser);
        await browser.close();
    },
    myGreeterDriver: async ({ _myGreeterBrowser }, use) => {
        const driver = new MyGreeterUiDriver(config.myGreeter.frontendUrl, _myGreeterBrowser, config.keycloakUrl);
        await use(driver);
        await driver.close();
    },
    erpDriver: async ({}, use) => {
        const driver = new ErpRealDriver(config.externalSystems.erp.url);
        await use(driver);
        await driver.close();
    },
    taxDriver: async ({}, use) => {
        const driver = new TaxRealDriver(config.externalSystems.tax.url);
        await use(driver);
        await driver.close();
    },
});

export { expect } from '@playwright/test';

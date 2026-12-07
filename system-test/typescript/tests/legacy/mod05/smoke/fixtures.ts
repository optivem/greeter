import { test as base } from '@playwright/test';
import { chromium } from '@playwright/test';
import type { Browser } from '@playwright/test';
import { loadConfiguration } from '../../../../config/configuration-loader.js';
import type { MyGreeterDriver } from '../../../../src/testkit/driver/port/my-greeter-driver.js';
import type { JsonPlaceholderDriver } from '../../../../src/testkit/driver/port/external/jsonplaceholder/json-placeholder-driver.js';
import { MyGreeterApiDriver } from '../../../../src/testkit/driver/adapter/api/my-greeter-api-driver.js';
import { MyGreeterUiDriver } from '../../../../src/testkit/driver/adapter/ui/my-greeter-ui-driver.js';
import { JsonPlaceholderRealDriver } from '../../../../src/testkit/driver/adapter/external/jsonplaceholder/json-placeholder-real-driver.js';

const config = loadConfiguration();

export const apiTest = base.extend<{ myGreeterDriver: MyGreeterDriver; jsonPlaceholderDriver: JsonPlaceholderDriver }>({
    myGreeterDriver: async ({}, use) => {
        const driver = new MyGreeterApiDriver(config.myGreeter.backendApiUrl);
        await use(driver);
        await driver.close();
    },
    jsonPlaceholderDriver: async ({}, use) => {
        const driver = new JsonPlaceholderRealDriver(config.externalSystems.jsonPlaceholder.url);
        await use(driver);
        await driver.close();
    },
});

export const uiTest = base.extend<{ myGreeterDriver: MyGreeterDriver; jsonPlaceholderDriver: JsonPlaceholderDriver; _myGreeterBrowser: Browser }>({
    _myGreeterBrowser: async ({}, use) => {
        const browser = await chromium.launch();
        await use(browser);
        await browser.close();
    },
    myGreeterDriver: async ({ _myGreeterBrowser }, use) => {
        const driver = new MyGreeterUiDriver(config.myGreeter.frontendUrl, _myGreeterBrowser);
        await use(driver);
        await driver.close();
    },
    jsonPlaceholderDriver: async ({}, use) => {
        const driver = new JsonPlaceholderRealDriver(config.externalSystems.jsonPlaceholder.url);
        await use(driver);
        await driver.close();
    },
});

export { expect } from '@playwright/test';

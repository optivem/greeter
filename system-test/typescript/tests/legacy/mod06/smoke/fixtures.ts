import { test as base } from '@playwright/test';
import { ChannelContext, bindChannels } from '@optivem/optivem-testing';
import { bindTestEach } from '../../../../src/testkit/fixtures/bindTestEach.js';
import { chromium } from '@playwright/test';
import type { Browser } from '@playwright/test';
import { loadConfiguration } from '../../../../config/configuration-loader.js';
import type { MyGreeterDriver } from '../../../../src/testkit/driver/port/my-greeter-driver.js';
import type { JsonPlaceholderDriver } from '../../../../src/testkit/driver/port/external/jsonplaceholder/json-placeholder-driver.js';
import { MyGreeterApiDriver } from '../../../../src/testkit/driver/adapter/api/my-greeter-api-driver.js';
import { MyGreeterUiDriver } from '../../../../src/testkit/driver/adapter/ui/my-greeter-ui-driver.js';
import { JsonPlaceholderRealDriver } from '../../../../src/testkit/driver/adapter/external/jsonplaceholder/json-placeholder-real-driver.js';
import { ChannelType } from '../../../../src/testkit/channel/channel-type.js';
import { nonEmptyOr } from '../../../../src/testkit/common/fallback.js';

const config = loadConfiguration();

// Channel-aware driver fixture: myGreeterDriver switches between API/UI based on ChannelContext
const _test = base.extend<{ myGreeterDriver: MyGreeterDriver; jsonPlaceholderDriver: JsonPlaceholderDriver; _myGreeterBrowser: Browser }>({
    _myGreeterBrowser: async ({}, use) => {
        const browser = await chromium.launch();
        await use(browser);
        await browser.close();
    },
    myGreeterDriver: async ({ _myGreeterBrowser }, use) => {
        const channel = nonEmptyOr(ChannelContext.get(), ChannelType.API);
        let driver: MyGreeterDriver;
        if (channel === ChannelType.UI) {
            driver = new MyGreeterUiDriver(config.myGreeter.frontendUrl, _myGreeterBrowser);
        } else {
            driver = new MyGreeterApiDriver(config.myGreeter.backendApiUrl);
        }
        await use(driver);
        await driver.close();
    },
    jsonPlaceholderDriver: async ({}, use) => {
        const driver = new JsonPlaceholderRealDriver(config.externalSystems.jsonPlaceholder.url);
        await use(driver);
        await driver.close();
    },
});

const test = Object.assign(_test, { each: bindTestEach(_test) });
const { forChannels } = bindChannels(test);
export { test, forChannels };
export { ChannelType } from '../../../../src/testkit/channel/channel-type.js';
export { expect } from '@playwright/test';

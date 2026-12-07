import { test, expect } from '@playwright/test';
import { loginToMyGreeterUiIfRequired } from '../../../../../src/testkit/driver/adapter/shared/client/playwright/keycloak-ui-login.js';
import { getConfiguration, getMyGreeterUiBaseUrl, setUpMyGreeterBrowser, tearDownMyGreeterBrowser, type MyGreeterBrowser } from '../../base/BaseRawTest.js';

test('shouldBeAbleToGoToMyGreeter', async () => {
    let myGreeterBrowser: MyGreeterBrowser | null = null;
    try {
        myGreeterBrowser = await setUpMyGreeterBrowser();
        const response = await myGreeterBrowser.page.goto(getMyGreeterUiBaseUrl());

        expect(response?.status()).toBe(200);

        await loginToMyGreeterUiIfRequired(myGreeterBrowser.page, getConfiguration().keycloakUrl);

        const contentType = response?.headers()['content-type'];
        expect(contentType).toBeDefined();
        expect(contentType).toContain('text/html');

        const pageContent = await myGreeterBrowser.page.content();
        expect(pageContent).toContain('<html');
        expect(pageContent).toContain('</html>');
    } finally {
        await tearDownMyGreeterBrowser(myGreeterBrowser);
    }
});

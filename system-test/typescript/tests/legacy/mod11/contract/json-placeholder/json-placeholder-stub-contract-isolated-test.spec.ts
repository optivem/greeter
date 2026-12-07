import { test } from '../fixtures.js';

test.use({ externalSystemMode: 'stub' });

test.describe('@isolated', () => {
    test.describe.configure({ mode: 'serial' });

    test('shouldBeUnavailableWhenConfiguredUnavailable', async ({ scenario }) => {
        await scenario.given().jsonPlaceholder().unavailable().then().jsonPlaceholder().isUnavailable();
    });
});

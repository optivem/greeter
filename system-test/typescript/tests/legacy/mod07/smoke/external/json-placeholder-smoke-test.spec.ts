import { test } from '../fixtures.js';

test('shouldBeAbleToGoToJsonPlaceholder', async ({ app }) => {
    (await app.jsonPlaceholder().goToJsonPlaceholder().execute()).shouldSucceed();
});

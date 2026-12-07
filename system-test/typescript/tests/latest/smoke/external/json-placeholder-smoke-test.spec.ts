import { test } from '../fixtures.js';

test('shouldBeAbleToGoToJsonPlaceholder', async ({ scenario }) => {
    await scenario.assume().jsonPlaceholder().shouldBeRunning();
});

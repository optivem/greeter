import { test } from '../../base/BaseScenarioDslTest.js';

test('shouldBeAbleToGoToJsonPlaceholder', async ({ scenario }) => {
    await scenario.assume().jsonPlaceholder().shouldBeRunning();
});

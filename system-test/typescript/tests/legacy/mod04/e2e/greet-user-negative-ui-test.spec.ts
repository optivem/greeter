import { uiTest as test, expect } from './base/BaseE2eTest.js';
import { assertThatResult } from '../../../../src/testkit/common/result-assert.js';

test('shouldRejectUserIdThatIsNotANumber', async ({ myGreeterUiClient }) => {
    const pageResult = await myGreeterUiClient.openGreetingPage();
    expect(pageResult.success).toBe(true);
    const greetingPage = assertThatResult(pageResult).getValue();
    await greetingPage.inputUserId('abc');
    await greetingPage.clickGreet();

    const notificationResult = await greetingPage.getResult();
    expect(notificationResult.success).toBe(false);
    const error = assertThatResult(notificationResult).getError();
    expect(error.message).toContain('The request contains one or more validation errors');
    expect(error.fieldErrors.find((e) => e.field === 'userId')?.message).toBe('User id must be a positive integer');
});

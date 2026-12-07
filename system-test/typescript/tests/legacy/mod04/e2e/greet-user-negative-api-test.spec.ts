import { apiTest as test, expect } from './base/BaseE2eTest.js';
import { assertThatResult } from '../../../../src/testkit/common/result-assert.js';

test('shouldRejectUserIdThatIsNotANumber', async ({ myGreeterApiClient }) => {
    const result = await myGreeterApiClient.greetings().greet('abc');

    expect(result.success).toBe(false);
    const error = assertThatResult(result).getError();
    expect(error.message).toContain('The request contains one or more validation errors');
    expect(error.fieldErrors.find((e) => e.field === 'userId')?.message).toBe('User id must be a positive integer');
});

import { expect, type TestType } from '@playwright/test';
import { assertThatResult } from '../../../../src/testkit/common/result-assert.js';
import type { MyGreeterDriver } from '../../../../src/testkit/driver/port/my-greeter-driver.js';

export function runGreetUserNegative<TTestArgs extends { myGreeterDriver: MyGreeterDriver }, TWorkerArgs extends object>(
  test: TestType<TTestArgs, TWorkerArgs>,
): void {
  test('shouldRejectUserIdThatIsNotANumber', async ({ myGreeterDriver }) => {
    const result = await myGreeterDriver.greet({ userId: 'abc' });

    expect(result.success).toBe(false);
    const error = assertThatResult(result).getError();
    expect(error.message).toContain('The request contains one or more validation errors');
    expect(error.fieldErrors.find((e) => e.field === 'userId')?.message).toBe('User id must be a positive integer');
  });
}

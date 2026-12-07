import { expect, type TestType } from '@playwright/test';
import { assertThatResult } from '../../../../src/testkit/common/result-assert.js';
import type { MyGreeterDriver } from '../../../../src/testkit/driver/port/my-greeter-driver.js';
import type { JsonPlaceholderDriver } from '../../../../src/testkit/driver/port/external/jsonplaceholder/json-placeholder-driver.js';

export function runGreetUserPositive<TTestArgs extends { myGreeterDriver: MyGreeterDriver; jsonPlaceholderDriver: JsonPlaceholderDriver }, TWorkerArgs extends object>(
  test: TestType<TTestArgs, TWorkerArgs>,
): void {
  test('shouldGreetUser', async ({ myGreeterDriver, jsonPlaceholderDriver }) => {
    const userResult = await jsonPlaceholderDriver.getUser({ userId: '1' });
    expect(userResult.success).toBe(true);
    const name = assertThatResult(userResult).getValue().name;

    const result = await myGreeterDriver.greet({ userId: '1' });

    expect(result.success).toBe(true);
    expect(assertThatResult(result).getValue().message).toBe(`Hello, ${name}!`);
  });
}

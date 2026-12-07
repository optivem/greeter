import { expect, type TestType } from '@playwright/test';
import type { MyGreeterDriver } from '../../../../../src/testkit/driver/port/my-greeter-driver.js';

// Playwright's TestType is invariant in its fixture shape, so the helper is generic
// over the concrete fixtures and only requires `myGreeterDriver` to be among them.
export function runMyGreeterBaseSmokeTest<TTestArgs extends { myGreeterDriver: MyGreeterDriver }, TWorkerArgs extends object>(
  test: TestType<TTestArgs, TWorkerArgs>,
): void {
  test('shouldBeAbleToGoToMyGreeter', async ({ myGreeterDriver }) => {
    const result = await myGreeterDriver.goToMyGreeter({});
    expect(result.success).toBe(true);
  });
}

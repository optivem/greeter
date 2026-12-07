import { expect } from '@playwright/test';
import type { Result } from '../../../../common/result.js';
import { DEFAULTS } from '../defaults.js';
import type { AppContext } from '../app-context.js';
import type { ScenarioContext } from '../scenario-context.js';

export interface ArrangeGivenOptions {
  /** Add the default user when none was declared (a When step needs one to greet; a contract check does not). */
  withDefaultUser?: boolean;
}

function succeeded(what: string, result: Result<void, unknown>): void {
  expect(result.success, `${what} failed: ${JSON.stringify(result)}`).toBe(true);
}

/** Sets up everything the Given stage declared, through the JSONPlaceholder driver. */
export async function arrangeGiven(app: AppContext, ctx: ScenarioContext, options: ArrangeGivenOptions = {}): Promise<void> {
  if (options.withDefaultUser === true && ctx.userConfigs.length === 0) {
    ctx.userConfigs.push({ userId: DEFAULTS.USER_ID, name: DEFAULTS.USER_NAME, exists: true });
  }

  const driver = app.jsonPlaceholderDriver;

  for (const user of ctx.userConfigs) {
    succeeded(
      `Staging user ${user.userId}`,
      user.exists
        ? await driver.returnsUser({ userId: user.userId, name: user.name })
        : await driver.returnsUserNotFound({ userId: user.userId }),
    );
  }

  if (ctx.jsonPlaceholderUnavailable) {
    succeeded('Making JSONPlaceholder unavailable', await driver.returnsUnavailable());
  }
  if (ctx.jsonPlaceholderSlow) {
    succeeded('Making JSONPlaceholder slow', await driver.returnsSlow());
  }
}

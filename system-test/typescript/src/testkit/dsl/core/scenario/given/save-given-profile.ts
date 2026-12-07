import { expect } from '@playwright/test';
import type { AppContext } from '../app-context.js';
import type { ProfileConfig, ScenarioContext } from '../scenario-context.js';

/** Sets up a given profile: saves it and checks that it was saved. */
export async function saveGivenProfile(app: AppContext, ctx: ScenarioContext, profile: ProfileConfig): Promise<void> {
  const result = await app.myGreeter().updateProfile({
    firstName: profile.firstName,
    lastName: profile.lastName,
    street: profile.street,
    postalCode: profile.postalCode,
    city: profile.city,
    country: profile.country,
  });
  expect(result.success, `Given profile could not be saved: ${JSON.stringify(result)}`).toBe(true);
}

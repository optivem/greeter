import { BasePage } from './BasePage.js';
// optivem-sample:begin
import { PAGE_TIMEOUT_MS } from './BasePage.js';
// optivem-sample:end

export const HOME_READY_SELECTOR = '[aria-label="User Id"]';

export class HomePage extends BasePage {
  // optivem-sample:begin
  async inputUserId(userId: string): Promise<void> {
    await this.page.locator(HOME_READY_SELECTOR).fill(userId, { timeout: PAGE_TIMEOUT_MS });
  }

  async clickGreet(): Promise<void> {
    await this.page.locator('[aria-label="Greet"]').click({ timeout: PAGE_TIMEOUT_MS });
  }

  /** The text of a success notification: "Hello, <name>!". */
  static getMessage(successMessage: string): string {
    return successMessage.trim();
  }
  // optivem-sample:end
}

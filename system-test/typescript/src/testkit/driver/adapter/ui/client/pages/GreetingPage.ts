import { BasePage, PAGE_TIMEOUT_MS } from './BasePage.js';

export const GREETING_READY_SELECTOR = '[aria-label="User Id"]';

export class GreetingPage extends BasePage {
  async inputUserId(userId: string): Promise<void> {
    await this.page.locator(GREETING_READY_SELECTOR).fill(userId, { timeout: PAGE_TIMEOUT_MS });
  }

  async clickGreet(): Promise<void> {
    await this.page.locator('[aria-label="Greet"]').click({ timeout: PAGE_TIMEOUT_MS });
  }

  /** The text of a success notification: "Hello, <name>!". */
  static getMessage(successMessage: string): string {
    return successMessage.trim();
  }
}

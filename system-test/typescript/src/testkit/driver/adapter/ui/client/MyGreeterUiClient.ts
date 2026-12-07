import type { Browser, BrowserContext, Page } from '@playwright/test';
import type { Result } from '../../../../common/result.js';
import { success, failure } from '../../../../common/result.js';
import type { SystemError } from '../../../port/dtos/errors/SystemError.js';
import { PAGE_TIMEOUT_MS } from './pages/BasePage.js';
import { GREETING_READY_SELECTOR, GreetingPage } from './pages/GreetingPage.js';

export class MyGreeterUiClient {
  private context: BrowserContext | null = null;
  private currentPage: Page | null = null;

  constructor(
    private readonly baseUrl: string,
    private readonly browser: Browser,
  ) {}

  async openGreetingPage(): Promise<Result<GreetingPage, SystemError>> {
    try {
      if (!this.context) {
        this.context = await this.browser.newContext({ viewport: { width: 1920, height: 1080 } });
        this.currentPage = await this.context.newPage();
      }
      const page = this.requirePage();
      const response = await page.goto(this.baseUrl);
      if (response?.status() !== 200) {
        return failure({ message: `MyGreeter UI not available: ${response?.status()}`, fieldErrors: [] });
      }
      await page.locator(GREETING_READY_SELECTOR).waitFor({ state: 'visible', timeout: PAGE_TIMEOUT_MS });
      return success(new GreetingPage(page));
    } catch (e) {
      return failure({ message: `MyGreeter UI not available: ${String(e)}`, fieldErrors: [] });
    }
  }

  async close(): Promise<void> {
    await this.currentPage?.close();
    await this.context?.close();
    this.currentPage = null;
    this.context = null;
  }

  private requirePage(): Page {
    if (!this.currentPage) {
      throw new Error('MyGreeterUiClient: no page is open');
    }
    return this.currentPage;
  }
}

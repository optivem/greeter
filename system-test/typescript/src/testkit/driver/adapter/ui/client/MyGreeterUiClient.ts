import AxeBuilder from '@axe-core/playwright';
import type { Browser, BrowserContext, Page } from '@playwright/test';
import type { Result } from '../../../../common/result.js';
import { success, failure } from '../../../../common/result.js';
import type { SystemError } from '../../../port/dtos/errors/SystemError.js';
import { PAGE_TIMEOUT_MS } from './pages/BasePage.js';
import { HomePage } from './pages/HomePage.js';
import { CATALOG_READY_SELECTOR, CatalogPage } from './pages/CatalogPage.js';
import { PRODUCT_READY_SELECTOR, ProductPage } from './pages/ProductPage.js';
import { CART_READY_SELECTOR, CartPage } from './pages/CartPage.js';
import { CHECKOUT_READY_SELECTOR, CheckoutPage } from './pages/CheckoutPage.js';
import { CheckoutConfirmationPage } from './pages/CheckoutConfirmationPage.js';
import { NewOrderPage } from './pages/NewOrderPage.js';
import { OrderHistoryPage } from './pages/OrderHistoryPage.js';
import { OrderDetailsPage } from './pages/OrderDetailsPage.js';
import { CouponManagementPage } from './pages/CouponManagementPage.js';
import { ProfilePage } from './pages/ProfilePage.js';

const SINGLE_PAGE_APP_ROOT_SELECTOR = '#root';
const PRODUCT_PATH = '/products/';
const CART_PATH = '/cart';
const CHECKOUT_PATH = '/checkout';
const PROFILE_PATH = '/account';
const PROCEED_TO_CHECKOUT_SELECTOR = "a[aria-label='Proceed to Checkout']";

export class MyGreeterUiClient {
  private context: BrowserContext | null = null;
  private currentPage: Page | null = null;
  /** Set while the browser session was started fresh, so its pages are opened by address. */
  private visitorSession = false;

  constructor(
    private readonly baseUrl: string,
    private readonly browser: Browser,
  ) {}

  async openHomePage(): Promise<Result<HomePage, SystemError>> {
    try {
      if (!this.context) {
        this.context = await this.browser.newContext({ viewport: { width: 1920, height: 1080 } });
        this.currentPage = await this.context.newPage();
      }
      const page = this.requirePage();
      const response = await page.goto(this.baseUrl);
      if (response?.status() === 200) {
        return success(new HomePage(page));
      }
      return failure({ message: `MyGreeter UI not available: ${response?.status()}`, fieldErrors: [] });
    } catch (e) {
      return failure({ message: `MyGreeter UI not available: ${String(e)}`, fieldErrors: [] });
    }
  }

  /** Opens the catalog, the home page. */
  async openCatalog(): Promise<Result<CatalogPage, SystemError>> {
    const result = await this.openHomePage();
    if (!result.success) return failure(result.error);
    return success(new CatalogPage(this.requirePage()));
  }

  /** Opens the catalog in a fresh browser session. */
  async openCatalogInNewSession(): Promise<CatalogPage> {
    await this.startVisitorSession();
    const page = this.requirePage();
    await page.goto(this.baseUrl);
    await page.locator(CATALOG_READY_SELECTOR).waitFor({ state: 'visible', timeout: PAGE_TIMEOUT_MS });
    return new CatalogPage(page);
  }

  /** Replaces the browser session with a fresh one. */
  async startVisitorSession(): Promise<void> {
    await this.close();
    this.context = await this.browser.newContext({ viewport: { width: 1920, height: 1080 } });
    this.currentPage = await this.context.newPage();
    this.visitorSession = true;
  }

  /** Opens a product by its page address, in the fresh session if one was started. */
  async openProductPage(sku: string): Promise<Result<ProductPage, SystemError>> {
    const path = `${PRODUCT_PATH}${encodeURIComponent(sku)}`;
    if (this.visitorSession) {
      const page = this.requirePage();
      await page.goto(`${this.baseUrl}${path}`);
      await page.locator(PRODUCT_READY_SELECTOR).first().waitFor({ state: 'visible', timeout: PAGE_TIMEOUT_MS });
      return success(new ProductPage(page));
    }
    const result = await this.openHomePage();
    if (!result.success) return failure(result.error);
    await this.openDirectly(path);
    return success(new ProductPage(this.requirePage()));
  }

  /** Opens the catalog in the fresh session if one was started, else in the current one. */
  async openCatalogInSession(): Promise<Result<CatalogPage, SystemError>> {
    if (!this.visitorSession) return this.openCatalog();
    const page = this.requirePage();
    await page.goto(this.baseUrl);
    await page.locator(CATALOG_READY_SELECTOR).first().waitFor({ state: 'visible', timeout: PAGE_TIMEOUT_MS });
    return success(new CatalogPage(page));
  }

  /**
   * Leaves the site in the same browser: the page is closed and a new, blank one takes its place, keeping the
   * browser's cookies and storage. Open a page to come back.
   */
  async revisit(): Promise<void> {
    if (!this.context) {
      throw new Error('MyGreeterUiClient: a page must be open before the visitor can leave and come back');
    }
    await this.currentPage?.close();
    this.currentPage = await this.context.newPage();
  }

  /**
   * Runs axe on the page that is open and returns its serious and critical violations, one readable line each
   * (rule, impact, help, offending elements), like the frontend's screen-test helper (frontend-react/src/test/axe.ts).
   */
  async accessibilityViolations(): Promise<string[]> {
    const results = await new AxeBuilder({ page: this.requirePage() }).analyze();
    return results.violations
      .filter((violation) => violation.impact === 'serious' || violation.impact === 'critical')
      .map(
        (violation) =>
          `${violation.id} (${violation.impact}): ${violation.help} at ${violation.nodes.map((node) => node.target.join(' ')).join(', ')}`,
      );
  }

  currentPageInSession(): HomePage {
    return new HomePage(this.requirePage());
  }

  /**
   * Opens the checkout by its page address in the current session, and waits until the app shows where it sent the
   * user: the checkout or the cart.
   */
  async openCheckoutPage(): Promise<Result<void, SystemError>> {
    if (this.visitorSession) {
      await this.requirePage().goto(`${this.baseUrl}${CHECKOUT_PATH}`);
    } else {
      const home = await this.openHomePage();
      if (!home.success) return failure(home.error);
      await this.openDirectly(CHECKOUT_PATH);
    }
    await this.waitForCheckoutOutcome();
    return success(undefined);
  }

  /** Opens the cart in the current session and follows its "Proceed to checkout", like openCheckoutPage(). */
  async proceedToCheckoutFromCart(): Promise<void> {
    const cartPage = await this.openCartPage();
    await cartPage.waitForLoaded();
    await this.requirePage().locator(PROCEED_TO_CHECKOUT_SELECTOR).click({ timeout: PAGE_TIMEOUT_MS });
    await this.waitForCheckoutOutcome();
  }

  /** The path of the page address that is open, such as "/cart". */
  currentPath(): string {
    return new URL(this.requirePage().url()).pathname;
  }

  checkoutPage(): CheckoutPage {
    return new CheckoutPage(this.requirePage());
  }

  checkoutConfirmationPage(): CheckoutConfirmationPage {
    return new CheckoutConfirmationPage(this.requirePage());
  }

  /** The cart that is open now, without opening it. */
  cartPageInSession(): CartPage {
    return new CartPage(this.requirePage());
  }

  /** Each of these shows only on its own page, so exactly one of them shows once the app has decided. */
  private async waitForCheckoutOutcome(): Promise<void> {
    await this.requirePage()
      .locator(`${CHECKOUT_READY_SELECTOR}, ${CART_READY_SELECTOR}`)
      .first()
      .waitFor({ state: 'visible', timeout: PAGE_TIMEOUT_MS });
  }

  /** Opens the cart in the current session. The app must already be open. */
  async openCartPage(): Promise<CartPage> {
    if (this.visitorSession) {
      await this.requirePage().goto(`${this.baseUrl}${CART_PATH}`);
    } else {
      await this.openDirectly(CART_PATH);
    }
    return new CartPage(this.requirePage());
  }

  /** Opens the profile by its page address, and waits until it has loaded. */
  async openProfilePage(): Promise<Result<ProfilePage, SystemError>> {
    const home = await this.openHomePage();
    if (!home.success) return failure(home.error);
    await this.openDirectly(PROFILE_PATH);
    const profilePage = new ProfilePage(this.requirePage());
    await profilePage.waitForLoaded();
    return success(profilePage);
  }

  /** Opens an order by its URL, not through the order history. The app must already be open. */
  async openOrderDetailsPage(orderNumber: string): Promise<OrderDetailsPage> {
    const encodedOrderNumber = encodeURIComponent(orderNumber);
    await this.openDirectly(`/order-details/${encodedOrderNumber}`);
    return new OrderDetailsPage(this.requirePage());
  }

  newOrderPage(): NewOrderPage {
    return new NewOrderPage(this.requirePage());
  }

  orderHistoryPage(): OrderHistoryPage {
    return new OrderHistoryPage(this.requirePage());
  }

  couponManagementPage(): CouponManagementPage {
    return new CouponManagementPage(this.requirePage());
  }

  async close(): Promise<void> {
    this.visitorSession = false;
    if (this.currentPage) {
      await this.currentPage.close();
      this.currentPage = null;
    }
    if (this.context) {
      await this.context.close();
      this.context = null;
    }
  }

  /**
   * Server-rendered UIs are simply navigated to. The React frontend is moved to the route in place, keeping its
   * in-memory state.
   */
  private async openDirectly(path: string): Promise<void> {
    const page = this.requirePage();
    if ((await page.locator(SINGLE_PAGE_APP_ROOT_SELECTOR).count()) > 0) {
      const route = JSON.stringify(path);
      await page.evaluate(`history.pushState({}, '', ${route}); dispatchEvent(new PopStateEvent('popstate'));`);
    } else {
      await page.goto(`${this.baseUrl}${path}`);
    }
  }

  private requirePage(): Page {
    if (!this.currentPage) {
      throw new Error('MyGreeterUiClient: openHomePage() must be called before accessing pages');
    }
    return this.currentPage;
  }
}

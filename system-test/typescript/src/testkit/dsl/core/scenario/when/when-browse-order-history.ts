import { DEFAULTS } from '../defaults.js';
import type { UseCaseContext } from '../../shared/use-case-context.js';
import type { AppContext } from '../app-context.js';
import type { ScenarioContext } from '../scenario-context.js';
import { ThenBrowseOrderHistoryResultStage } from '../then/then-browse-order-history.js';
import { assertNotAwaited } from '../assert-not-awaited.js';
import { RESET_FILTERS } from '../../../../driver/port/dtos/BrowseOrderHistoryRequest.js';

export class WhenBrowseOrderHistory {
  private orderNumber: string = DEFAULTS.ORDER_NUMBER;
  private orderNumberPartOnly = false;
  private page: string | null = null;
  private size: string | null = null;
  private followUp: string | null = null;

  constructor(
    private readonly app: AppContext,
    private readonly ctx: ScenarioContext,
    private readonly useCaseContext: UseCaseContext,
  ) {}

  withOrderNumber(orderNumber: string): this {
    this.orderNumber = orderNumber;
    this.orderNumberPartOnly = false;
    return this;
  }

  /**
   * Filters by part of the order number of the order known by this alias, in lower case: a few characters from its
   * middle, so it matches that order only, whatever the case.
   */
  withOrderNumberPartOf(orderNumber: string): this {
    this.orderNumber = orderNumber;
    this.orderNumberPartOnly = true;
    return this;
  }

  withNoOrderNumberFilter(): this {
    return this.withOrderNumber('');
  }

  withFiltersResetAfterwards(): this {
    this.followUp = RESET_FILTERS;
    return this;
  }

  withPage(page: string): this {
    this.page = page;
    return this;
  }

  withSize(size: string): this {
    this.size = size;
    return this;
  }

  then(): ThenBrowseOrderHistoryResultStage;
  then(...args: unknown[]): ThenBrowseOrderHistoryResultStage {
    assertNotAwaited(args);
    this.ctx.markExecuted();
    return new ThenBrowseOrderHistoryResultStage(
      this.app,
      this.ctx,
      this.useCaseContext,
      this.orderNumber,
      this.page,
      this.size,
      this.followUp,
      this.orderNumberPartOnly,
    );
  }
}

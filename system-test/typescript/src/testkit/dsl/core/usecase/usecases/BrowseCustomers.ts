import type { MyGreeterDriver } from '../../../../driver/port/my-greeter-driver.js';
import type { BrowseCustomersResponse } from '../../../../driver/port/dtos/BrowseCustomersResponse.js';
import { UseCaseResult } from '../../shared/use-case-result.js';
import type { UseCaseContext } from '../../shared/use-case-context.js';
import { BaseMyGreeterUseCase } from './base/BaseMyGreeterUseCase.js';
import { BrowseCustomersVerification } from './BrowseCustomersVerification.js';

export class BrowseCustomers extends BaseMyGreeterUseCase<BrowseCustomersResponse, BrowseCustomersVerification> {
  constructor(driver: MyGreeterDriver, context: UseCaseContext) {
    super(driver, context);
  }

  async execute(): Promise<UseCaseResult<BrowseCustomersResponse, BrowseCustomersVerification>> {
    const result = await this.driver.browseCustomers({});

    return new UseCaseResult(
      result,
      this.context,
      (response, ctx) => new BrowseCustomersVerification(response, ctx),
    );
  }
}

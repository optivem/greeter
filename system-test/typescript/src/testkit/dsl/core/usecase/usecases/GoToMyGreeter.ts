import type { MyGreeterDriver } from '../../../../driver/port/my-greeter-driver.js';
import type { GoToMyGreeterResponse } from '../../../../driver/port/dtos/GoToMyGreeterResponse.js';
import { UseCaseResult } from '../../shared/use-case-result.js';
import { VoidVerification } from '../../shared/void-verification.js';
import type { UseCaseContext } from '../../shared/use-case-context.js';
import { BaseMyGreeterUseCase } from './base/BaseMyGreeterUseCase.js';

export class GoToMyGreeter extends BaseMyGreeterUseCase<GoToMyGreeterResponse, VoidVerification> {
  constructor(driver: MyGreeterDriver, context: UseCaseContext) {
    super(driver, context);
  }

  async execute(): Promise<UseCaseResult<GoToMyGreeterResponse, VoidVerification>> {
    const result = await this.driver.goToMyGreeter({});

    return new UseCaseResult(
      result,
      this.context,
      (_, ctx) => new VoidVerification(undefined, ctx),
    );
  }
}

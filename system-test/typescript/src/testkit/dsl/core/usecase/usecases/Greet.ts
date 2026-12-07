import type { MyGreeterDriver } from '../../../../driver/port/my-greeter-driver.js';
import type { GreetResponse } from '../../../../driver/port/dtos/GreetResponse.js';
import { UseCaseResult } from '../../shared/use-case-result.js';
import type { UseCaseContext } from '../../shared/use-case-context.js';
import { BaseMyGreeterUseCase } from './base/BaseMyGreeterUseCase.js';
import { GreetVerification } from './GreetVerification.js';

export class Greet extends BaseMyGreeterUseCase<GreetResponse, GreetVerification> {
  private userIdValue = '1';

  constructor(driver: MyGreeterDriver, context: UseCaseContext) {
    super(driver, context);
  }

  userId(userId: string): this {
    this.userIdValue = userId;
    return this;
  }

  async execute(): Promise<UseCaseResult<GreetResponse, GreetVerification>> {
    const result = await this.driver.greet({ userId: this.userIdValue });

    return new UseCaseResult(result, this.context, (response, ctx) => new GreetVerification(response, ctx));
  }
}

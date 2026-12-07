import type { JsonPlaceholderDriver } from '../../../../../../driver/port/external/jsonplaceholder/json-placeholder-driver.js';
import type { UseCaseResult } from '../../../../shared/use-case-result.js';
import type { VoidVerification } from '../../../../shared/void-verification.js';
import type { UseCaseContext } from '../../../../shared/use-case-context.js';
import { BaseJsonPlaceholderUseCase } from './base/BaseJsonPlaceholderUseCase.js';

export class ReturnsUser extends BaseJsonPlaceholderUseCase<void, VoidVerification> {
  private userIdValue = '1';
  private nameValue = 'Leanne Graham';

  constructor(driver: JsonPlaceholderDriver, context: UseCaseContext) {
    super(driver, context);
  }

  userId(userId: string): this {
    this.userIdValue = userId;
    return this;
  }

  name(name: string): this {
    this.nameValue = name;
    return this;
  }

  async execute(): Promise<UseCaseResult<void, VoidVerification>> {
    return this.toVoidResult(await this.driver.returnsUser({ userId: this.userIdValue, name: this.nameValue }));
  }
}

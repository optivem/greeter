import type { JsonPlaceholderDriver } from '../../../../../../driver/port/external/jsonplaceholder/json-placeholder-driver.js';
import type { UseCaseResult } from '../../../../shared/use-case-result.js';
import type { VoidVerification } from '../../../../shared/void-verification.js';
import type { UseCaseContext } from '../../../../shared/use-case-context.js';
import { BaseJsonPlaceholderUseCase } from './base/BaseJsonPlaceholderUseCase.js';

export class GoToJsonPlaceholder extends BaseJsonPlaceholderUseCase<void, VoidVerification> {

  constructor(driver: JsonPlaceholderDriver, context: UseCaseContext) {
    super(driver, context);
  }

  async execute(): Promise<UseCaseResult<void, VoidVerification>> {
    return this.toVoidResult(await this.driver.goToJsonPlaceholder());
  }
}

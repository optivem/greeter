import type { JsonPlaceholderDriver } from '../../../../../../driver/port/external/jsonplaceholder/json-placeholder-driver.js';
import type { GetUserResponse } from '../../../../../../driver/port/external/jsonplaceholder/dtos/GetUserResponse.js';
import type { SystemError } from '../../../../../../driver/port/dtos/errors/SystemError.js';
import type { Result } from '../../../../../../common/result.js';
import { UseCaseResult } from '../../../../shared/use-case-result.js';
import type { UseCaseContext } from '../../../../shared/use-case-context.js';
import { BaseJsonPlaceholderUseCase } from './base/BaseJsonPlaceholderUseCase.js';
import { GetUserVerification } from './GetUserVerification.js';

export class GetUser extends BaseJsonPlaceholderUseCase<GetUserResponse, GetUserVerification> {
  private userIdValue = '1';

  constructor(driver: JsonPlaceholderDriver, context: UseCaseContext) {
    super(driver, context);
  }

  userId(userId: string): this {
    this.userIdValue = userId;
    return this;
  }

  async execute(): Promise<UseCaseResult<GetUserResponse, GetUserVerification>> {
    const result = await this.driver.getUser({ userId: this.userIdValue });
    const mapped: Result<GetUserResponse, SystemError> = result.success
      ? result
      : { success: false, error: { message: result.error.message, fieldErrors: [] } };
    return new UseCaseResult(mapped, this.context, (response, ctx) => new GetUserVerification(response, ctx));
  }
}

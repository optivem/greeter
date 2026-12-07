import type { JsonPlaceholderDriver } from '../../../../../../../driver/port/external/jsonplaceholder/json-placeholder-driver.js';
import type { JsonPlaceholderErrorResponse } from '../../../../../../../driver/port/external/jsonplaceholder/dtos/errors/JsonPlaceholderErrorResponse.js';
import type { Result } from '../../../../../../../common/result.js';
import { BaseUseCase } from '../../../../../shared/base-use-case.js';
import { UseCaseResult } from '../../../../../shared/use-case-result.js';
import { VoidVerification } from '../../../../../shared/void-verification.js';
import type { UseCaseContext } from '../../../../../shared/use-case-context.js';
import type { SystemError } from '../../../../../../../driver/port/dtos/errors/SystemError.js';

export abstract class BaseJsonPlaceholderUseCase<TResponse, TVerification> extends BaseUseCase<
  JsonPlaceholderDriver,
  TResponse,
  TVerification
> {
  protected constructor(driver: JsonPlaceholderDriver, context: UseCaseContext) {
    super(driver, context);
  }

  /** A use case with no response of its own: it only has to succeed. */
  protected toVoidResult(
    result: Result<void, JsonPlaceholderErrorResponse>,
  ): UseCaseResult<void, VoidVerification> {
    const mapped: Result<void, SystemError> = result.success
      ? result
      : { success: false, error: { message: result.error.message, fieldErrors: [] } };
    return new UseCaseResult(mapped, this.context, (_, ctx) => new VoidVerification(undefined, ctx));
  }
}

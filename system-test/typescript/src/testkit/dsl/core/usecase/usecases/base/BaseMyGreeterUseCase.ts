import type { MyGreeterDriver } from '../../../../../driver/port/my-greeter-driver.js';
import { BaseUseCase } from '../../../shared/base-use-case.js';

export abstract class BaseMyGreeterUseCase<TResponse, TVerification> extends BaseUseCase<
  MyGreeterDriver,
  TResponse,
  TVerification
> {}

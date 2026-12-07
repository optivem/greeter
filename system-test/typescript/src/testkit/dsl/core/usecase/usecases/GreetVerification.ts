import { expect } from '@playwright/test';
import type { GreetResponse } from '../../../../driver/port/dtos/GreetResponse.js';
import { ResponseVerification } from '../../shared/response-verification.js';
import type { UseCaseContext } from '../../shared/use-case-context.js';

export class GreetVerification extends ResponseVerification<GreetResponse> {
  constructor(response: GreetResponse, context: UseCaseContext) {
    super(response, context);
  }

  message(expectedMessage: string): this {
    expect(this.getResponse().message).toBe(this.getContext().expandAliases(expectedMessage));
    return this;
  }
}

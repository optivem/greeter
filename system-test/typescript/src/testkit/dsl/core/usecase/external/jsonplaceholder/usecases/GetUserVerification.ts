import { expect } from '@playwright/test';
import type { GetUserResponse } from '../../../../../../driver/port/external/jsonplaceholder/dtos/GetUserResponse.js';
import { ResponseVerification } from '../../../../shared/response-verification.js';
import type { UseCaseContext } from '../../../../shared/use-case-context.js';

export class GetUserVerification extends ResponseVerification<GetUserResponse> {
  constructor(response: GetUserResponse, context: UseCaseContext) {
    super(response, context);
  }

  userId(expectedUserId: string): this {
    expect(this.getResponse().userId).toBe(expectedUserId);
    return this;
  }

  name(expectedName: string): this {
    expect(this.getResponse().name).toBe(expectedName);
    return this;
  }
}

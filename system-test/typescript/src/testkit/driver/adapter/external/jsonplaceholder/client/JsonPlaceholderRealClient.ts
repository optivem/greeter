import { type Result, success, failure } from '../../../../../common/result.js';
import type { JsonPlaceholderErrorResponse } from '../../../../port/external/jsonplaceholder/dtos/errors/JsonPlaceholderErrorResponse.js';
import type { GetUserResponse } from '../../../../port/external/jsonplaceholder/dtos/GetUserResponse.js';
import type { ExtGetUserResponse } from './dtos/ExtGetUserResponse.js';

export class JsonPlaceholderRealClient {
  constructor(private readonly baseUrl: string) {}

  async checkHealth(): Promise<Result<void, JsonPlaceholderErrorResponse>> {
    const response = await fetch(`${this.baseUrl}/users/1`);
    if (response.ok) return success(undefined);
    return failure({ message: `JSONPlaceholder not available: ${response.status}` });
  }

  async getUser(userId: string): Promise<Result<GetUserResponse, JsonPlaceholderErrorResponse>> {
    const response = await fetch(`${this.baseUrl}/users/${encodeURIComponent(userId)}`);
    if (response.ok) {
      const user = (await response.json()) as ExtGetUserResponse;
      return success({ userId: String(user.id), name: user.name });
    }
    if (response.status === 404) return failure({ message: `User with id ${userId} does not exist` });
    return failure({ message: `Failed to get user ${userId}: ${response.status}` });
  }
}

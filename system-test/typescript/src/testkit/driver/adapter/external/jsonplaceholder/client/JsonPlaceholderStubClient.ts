import { type Result, success, failure } from '../../../../../common/result.js';
import type { JsonPlaceholderErrorResponse } from '../../../../port/external/jsonplaceholder/dtos/errors/JsonPlaceholderErrorResponse.js';
import type { GetUserResponse } from '../../../../port/external/jsonplaceholder/dtos/GetUserResponse.js';
import { JsonWireMockClient } from '../../../shared/client/wiremock/json-wiremock-client.js';
import type { ExtGetUserResponse } from './dtos/ExtGetUserResponse.js';

const USERS_PATH = '/jsonplaceholder/users';
const OUTAGE_PATTERN = `${USERS_PATH}/.*`;
// Longer than the system's outbound timeout, so the timeout is what ends the call.
const SLOW_DELAY_MS = 20_000;

export class JsonPlaceholderStubClient {
  private readonly wireMock: JsonWireMockClient;

  constructor(private readonly baseUrl: string) {
    this.wireMock = new JsonWireMockClient(baseUrl);
  }

  async checkHealth(): Promise<Result<void, JsonPlaceholderErrorResponse>> {
    const response = await fetch(`${this.baseUrl}/health`);
    if (response.ok) return success(undefined);
    return failure({ message: `JSONPlaceholder stub not available: ${response.status}` });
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

  async configureGetUser(userId: string, name: string): Promise<Result<void, JsonPlaceholderErrorResponse>> {
    const body: ExtGetUserResponse = { id: Number(userId), name };
    await this.wireMock.stubGet(`${USERS_PATH}/${userId}`, body);
    return success(undefined);
  }

  async configureUserNotFound(userId: string): Promise<Result<void, JsonPlaceholderErrorResponse>> {
    await this.wireMock.stubGetStatus(`${USERS_PATH}/${userId}`, 404);
    return success(undefined);
  }

  async configureUnavailable(): Promise<Result<void, JsonPlaceholderErrorResponse>> {
    await this.wireMock.stubGetMatchingWithBody(OUTAGE_PATTERN, 503, { message: 'JSONPlaceholder is unavailable' });
    return success(undefined);
  }

  async configureSlow(): Promise<Result<void, JsonPlaceholderErrorResponse>> {
    await this.wireMock.stubGetMatching(OUTAGE_PATTERN, 200, SLOW_DELAY_MS);
    return success(undefined);
  }

  async close(): Promise<void> {
    await this.wireMock.removeStubs();
  }
}

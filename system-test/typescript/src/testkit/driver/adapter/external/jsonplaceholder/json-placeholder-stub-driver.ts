import type { Result } from '../../../../common/result.js';
import type { JsonPlaceholderDriver } from '../../../port/external/jsonplaceholder/json-placeholder-driver.js';
import type { JsonPlaceholderErrorResponse } from '../../../port/external/jsonplaceholder/dtos/errors/JsonPlaceholderErrorResponse.js';
import type { GetUserRequest } from '../../../port/external/jsonplaceholder/dtos/GetUserRequest.js';
import type { GetUserResponse } from '../../../port/external/jsonplaceholder/dtos/GetUserResponse.js';
import type { ReturnsUserRequest } from '../../../port/external/jsonplaceholder/dtos/ReturnsUserRequest.js';
import type { ReturnsUserNotFoundRequest } from '../../../port/external/jsonplaceholder/dtos/ReturnsUserNotFoundRequest.js';
import { JsonPlaceholderStubClient } from './client/JsonPlaceholderStubClient.js';

type Outcome = Promise<Result<void, JsonPlaceholderErrorResponse>>;

export class JsonPlaceholderStubDriver implements JsonPlaceholderDriver {
  private readonly client: JsonPlaceholderStubClient;

  constructor(baseUrl: string) {
    this.client = new JsonPlaceholderStubClient(baseUrl);
  }

  goToJsonPlaceholder(): Outcome {
    return this.client.checkHealth();
  }

  getUser(request: GetUserRequest): Promise<Result<GetUserResponse, JsonPlaceholderErrorResponse>> {
    return this.client.getUser(request.userId);
  }

  returnsUser(request: ReturnsUserRequest): Outcome {
    return this.client.configureGetUser(request.userId, request.name);
  }

  returnsUserNotFound(request: ReturnsUserNotFoundRequest): Outcome {
    return this.client.configureUserNotFound(request.userId);
  }

  returnsUnavailable(): Outcome {
    return this.client.configureUnavailable();
  }

  returnsSlow(): Outcome {
    return this.client.configureSlow();
  }

  async close(): Promise<void> {
    await this.client.close();
  }
}

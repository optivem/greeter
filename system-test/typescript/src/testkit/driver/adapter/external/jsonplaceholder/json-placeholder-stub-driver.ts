import type { Result } from '../../../../common/result.js';
import type { JsonPlaceholderDriver } from '../../../port/external/jsonplaceholder/json-placeholder-driver.js';
import type { JsonPlaceholderErrorResponse } from '../../../port/external/jsonplaceholder/dtos/errors/JsonPlaceholderErrorResponse.js';
import type { GetUserRequest } from '../../../port/external/jsonplaceholder/dtos/GetUserRequest.js';
import type { GetUserResponse } from '../../../port/external/jsonplaceholder/dtos/GetUserResponse.js';
import type { ReturnsUserRequest } from '../../../port/external/jsonplaceholder/dtos/ReturnsUserRequest.js';
import type { ReturnsUserNotFoundRequest } from '../../../port/external/jsonplaceholder/dtos/ReturnsUserNotFoundRequest.js';
import { JsonPlaceholderStubClient } from './client/JsonPlaceholderStubClient.js';

type Outcome = Promise<Result<void, JsonPlaceholderErrorResponse>>;

// After an outage is lifted, the system's circuit breaker needs a moment to let calls through again.
const OUTAGE_RECOVERY_MS = 1000;

export class JsonPlaceholderStubDriver implements JsonPlaceholderDriver {
  private readonly client: JsonPlaceholderStubClient;
  private outageStaged = false;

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
    this.outageStaged = true;
    return this.client.configureUnavailable();
  }

  returnsSlow(): Outcome {
    this.outageStaged = true;
    return this.client.configureSlow();
  }

  async close(): Promise<void> {
    await this.client.close();
    if (this.outageStaged) {
      this.outageStaged = false;
      await new Promise((resolve) => setTimeout(resolve, OUTAGE_RECOVERY_MS));
    }
  }
}

import { type Result, success, failure } from '../../../../common/result.js';
import type { JsonPlaceholderDriver } from '../../../port/external/jsonplaceholder/json-placeholder-driver.js';
import type { JsonPlaceholderErrorResponse } from '../../../port/external/jsonplaceholder/dtos/errors/JsonPlaceholderErrorResponse.js';
import type { GetUserRequest } from '../../../port/external/jsonplaceholder/dtos/GetUserRequest.js';
import type { GetUserResponse } from '../../../port/external/jsonplaceholder/dtos/GetUserResponse.js';
import type { ReturnsUserRequest } from '../../../port/external/jsonplaceholder/dtos/ReturnsUserRequest.js';
import type { ReturnsUserNotFoundRequest } from '../../../port/external/jsonplaceholder/dtos/ReturnsUserNotFoundRequest.js';
import { JsonPlaceholderRealClient } from './client/JsonPlaceholderRealClient.js';

type Outcome = Promise<Result<void, JsonPlaceholderErrorResponse>>;

export class JsonPlaceholderRealDriver implements JsonPlaceholderDriver {
  private readonly client: JsonPlaceholderRealClient;

  constructor(baseUrl: string) {
    this.client = new JsonPlaceholderRealClient(baseUrl);
  }

  goToJsonPlaceholder(): Outcome {
    return this.client.checkHealth();
  }

  getUser(request: GetUserRequest): Promise<Result<GetUserResponse, JsonPlaceholderErrorResponse>> {
    return this.client.getUser(request.userId);
  }

  // The real service has its own users, so there is nothing to stage.
  returnsUser(_request: ReturnsUserRequest): Outcome {
    return Promise.resolve(success(undefined));
  }

  returnsUserNotFound(_request: ReturnsUserNotFoundRequest): Outcome {
    return Promise.resolve(success(undefined));
  }

  returnsUnavailable(): Outcome {
    return Promise.resolve(failure({ message: 'The real JSONPlaceholder cannot be made unavailable' }));
  }

  returnsSlow(): Outcome {
    return Promise.resolve(failure({ message: 'The real JSONPlaceholder cannot be made slow' }));
  }

  close(): Promise<void> {
    return Promise.resolve();
  }
}

import type { Result } from '../../../common/result.js';
import { success, failure } from '../../../common/result.js';
import type { GoToMyGreeterRequest } from '../../port/dtos/GoToMyGreeterRequest.js';
import type { GoToMyGreeterResponse } from '../../port/dtos/GoToMyGreeterResponse.js';
import type { GreetRequest } from '../../port/dtos/GreetRequest.js';
import type { GreetResponse } from '../../port/dtos/GreetResponse.js';
import type { SystemError } from '../../port/dtos/errors/SystemError.js';
import type { MyGreeterDriver } from '../../port/my-greeter-driver.js';
import { MyGreeterApiClient } from './client/MyGreeterApiClient.js';

export class MyGreeterApiDriver implements MyGreeterDriver {
  private readonly client: MyGreeterApiClient;

  constructor(baseUrl: string) {
    this.client = new MyGreeterApiClient(baseUrl);
  }

  async goToMyGreeter(_request: GoToMyGreeterRequest): Promise<Result<GoToMyGreeterResponse, SystemError>> {
    const result = await this.client.health().checkReadiness();
    if (result.success) return success({});
    return failure(result.error);
  }

  greet(request: GreetRequest): Promise<Result<GreetResponse, SystemError>> {
    return this.client.greetings().greet(request.userId);
  }

  async close(): Promise<void> {
    // No resources to release: the API client uses fetch per-call.
  }
}

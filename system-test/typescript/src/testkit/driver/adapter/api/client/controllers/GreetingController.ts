import type { Result } from '../../../../../common/result.js';
import type { GreetResponse } from '../../../../port/dtos/GreetResponse.js';
import type { SystemError } from '../../../../port/dtos/errors/SystemError.js';
import { JsonHttpClient } from '../../../shared/client/http/json-http-client.js';
import { SystemErrorMapper } from '../../SystemErrorMapper.js';

export class GreetingController {
  private static readonly ENDPOINT = '/api/greetings';

  private readonly httpClient: JsonHttpClient<SystemError>;

  constructor(baseUrl: string) {
    this.httpClient = new JsonHttpClient(baseUrl, SystemErrorMapper.fromResponse);
  }

  greet(userId: string): Promise<Result<GreetResponse, SystemError>> {
    return this.httpClient.get<GreetResponse>(`${GreetingController.ENDPOINT}/${encodeURIComponent(userId)}`);
  }
}

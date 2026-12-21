import type { Result } from '../../common/result.js';
import type { AsyncCloseable } from './shared/async-closeable.js';
import type { GoToMyGreeterRequest } from './dtos/GoToMyGreeterRequest.js';
import type { GoToMyGreeterResponse } from './dtos/GoToMyGreeterResponse.js';
// optivem-sample:begin
import type { GreetRequest } from './dtos/GreetRequest.js';
import type { GreetResponse } from './dtos/GreetResponse.js';
// optivem-sample:end
import type { SystemError } from './dtos/errors/SystemError.js';

export interface MyGreeterDriver extends AsyncCloseable {
  goToMyGreeter(request: GoToMyGreeterRequest): Promise<Result<GoToMyGreeterResponse, SystemError>>;
  // optivem-sample:begin
  /** Greets the user by the name JSONPlaceholder has for the id. */
  greet(request: GreetRequest): Promise<Result<GreetResponse, SystemError>>;
  // optivem-sample:end
}

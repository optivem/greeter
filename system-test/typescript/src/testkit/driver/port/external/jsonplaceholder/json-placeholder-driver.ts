import type { Result } from '../../../../common/result.js';
import type { JsonPlaceholderErrorResponse } from './dtos/errors/JsonPlaceholderErrorResponse.js';
import type { GetUserRequest } from './dtos/GetUserRequest.js';
import type { GetUserResponse } from './dtos/GetUserResponse.js';
import type { ReturnsUserRequest } from './dtos/ReturnsUserRequest.js';
import type { ReturnsUserNotFoundRequest } from './dtos/ReturnsUserNotFoundRequest.js';

export interface JsonPlaceholderDriver {
  goToJsonPlaceholder(): Promise<Result<void, JsonPlaceholderErrorResponse>>;
  getUser(request: GetUserRequest): Promise<Result<GetUserResponse, JsonPlaceholderErrorResponse>>;
  /** Stub: JSONPlaceholder knows this user. Real: a no-op, the real service has its own users. */
  returnsUser(request: ReturnsUserRequest): Promise<Result<void, JsonPlaceholderErrorResponse>>;
  /** Stub: JSONPlaceholder does not know this user. Real: a no-op. */
  returnsUserNotFound(request: ReturnsUserNotFoundRequest): Promise<Result<void, JsonPlaceholderErrorResponse>>;
  /** Stub: every call fails with a 503. Real: not possible. */
  returnsUnavailable(): Promise<Result<void, JsonPlaceholderErrorResponse>>;
  /** Stub: every call answers only after the system's outbound timeout. Real: not possible. */
  returnsSlow(): Promise<Result<void, JsonPlaceholderErrorResponse>>;
  close(): Promise<void>;
}

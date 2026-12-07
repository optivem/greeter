import type { JsonPlaceholderDriver } from '../../../../../driver/port/external/jsonplaceholder/json-placeholder-driver.js';
import type { UseCaseContext } from '../../../shared/use-case-context.js';
import { GoToJsonPlaceholder } from './usecases/GoToJsonPlaceholder.js';
import { GetUser } from './usecases/GetUser.js';
import { ReturnsUser } from './usecases/ReturnsUser.js';
import { ReturnsUserNotFound } from './usecases/ReturnsUserNotFound.js';
import { ReturnsUnavailable } from './usecases/ReturnsUnavailable.js';
import { ReturnsSlow } from './usecases/ReturnsSlow.js';

export class JsonPlaceholderDsl {
  constructor(
    private readonly driver: JsonPlaceholderDriver,
    private readonly context: UseCaseContext,
  ) {}

  goToJsonPlaceholder(): GoToJsonPlaceholder {
    return new GoToJsonPlaceholder(this.driver, this.context);
  }

  getUser(): GetUser {
    return new GetUser(this.driver, this.context);
  }

  returnsUser(): ReturnsUser {
    return new ReturnsUser(this.driver, this.context);
  }

  returnsUserNotFound(): ReturnsUserNotFound {
    return new ReturnsUserNotFound(this.driver, this.context);
  }

  returnsUnavailable(): ReturnsUnavailable {
    return new ReturnsUnavailable(this.driver, this.context);
  }

  returnsSlow(): ReturnsSlow {
    return new ReturnsSlow(this.driver, this.context);
  }

  async close(): Promise<void> {
    await this.driver.close();
  }
}

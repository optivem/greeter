import type { MyGreeterDriver } from '../../../driver/port/my-greeter-driver.js';
import type { UseCaseContext } from '../shared/use-case-context.js';
import { GoToMyGreeter } from './usecases/GoToMyGreeter.js';
import { Greet } from './usecases/Greet.js';

export class MyGreeterDsl {
  constructor(
    private readonly driver: MyGreeterDriver,
    private readonly context: UseCaseContext,
  ) {}

  goToMyGreeter(): GoToMyGreeter {
    return new GoToMyGreeter(this.driver, this.context);
  }

  greet(): Greet {
    return new Greet(this.driver, this.context);
  }

  async close(): Promise<void> {
    await this.driver.close();
  }
}

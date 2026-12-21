import type { MyGreeterDriver } from '../../../driver/port/my-greeter-driver.js';
import type { UseCaseContext } from '../shared/use-case-context.js';
import { GoToMyGreeter } from './usecases/GoToMyGreeter.js';
// optivem-sample:begin
import { Greet } from './usecases/Greet.js';
// optivem-sample:end

export class MyGreeterDsl {
  constructor(
    private readonly driver: MyGreeterDriver,
    private readonly context: UseCaseContext,
  ) {}

  goToMyGreeter(): GoToMyGreeter {
    return new GoToMyGreeter(this.driver, this.context);
  }

  // optivem-sample:begin
  greet(): Greet {
    return new Greet(this.driver, this.context);
  }
  // optivem-sample:end

  async close(): Promise<void> {
    await this.driver.close();
  }
}

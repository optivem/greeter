import { HealthController } from './controllers/HealthController.js';
// optivem-sample:begin
import { GreetingController } from './controllers/GreetingController.js';
// optivem-sample:end

export class MyGreeterApiClient {
  private readonly healthController: HealthController;
  // optivem-sample:begin
  private readonly greetingController: GreetingController;
  // optivem-sample:end

  constructor(baseUrl: string) {
    this.healthController = new HealthController(baseUrl);
    // optivem-sample:begin
    this.greetingController = new GreetingController(baseUrl);
    // optivem-sample:end
  }

  health(): HealthController {
    return this.healthController;
  }

  // optivem-sample:begin
  greetings(): GreetingController {
    return this.greetingController;
  }
  // optivem-sample:end
}

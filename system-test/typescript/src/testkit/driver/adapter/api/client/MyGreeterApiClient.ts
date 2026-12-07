import { HealthController } from './controllers/HealthController.js';
import { GreetingController } from './controllers/GreetingController.js';

export class MyGreeterApiClient {
  private readonly healthController: HealthController;
  private readonly greetingController: GreetingController;

  constructor(baseUrl: string) {
    this.healthController = new HealthController(baseUrl);
    this.greetingController = new GreetingController(baseUrl);
  }

  health(): HealthController {
    return this.healthController;
  }

  greetings(): GreetingController {
    return this.greetingController;
  }
}

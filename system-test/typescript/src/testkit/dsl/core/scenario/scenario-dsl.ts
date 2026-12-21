import type { AppContext } from './app-context.js';
import { ScenarioContext } from './scenario-context.js';
import type { UseCaseContext } from '../shared/use-case-context.js';
import { AssumeStage } from './assume/assume-stage.js';
import { GivenStage } from './given/given-stage.js';
// optivem-sample:begin
import { WhenStage } from './when/when-stage.js';
// optivem-sample:end
import type { ThenContractStage } from './then/then-contract.js';
import { assertNotAwaited } from './assert-not-awaited.js';

export class ScenarioDsl {
  private executed = false;

  constructor(
    private readonly app: AppContext,
    private readonly useCaseContext: UseCaseContext,
  ) {}

  assume(): AssumeStage {
    return new AssumeStage(this.app);
  }

  given(): GivenStage {
    this.ensureNotExecuted();
    return new GivenStage(this.app, new ScenarioContext(() => this.markAsExecuted()), this.useCaseContext);
  }

  // optivem-sample:begin
  when(): WhenStage {
    this.ensureNotExecuted();
    return new WhenStage(this.app, new ScenarioContext(() => this.markAsExecuted()), this.useCaseContext);
  }
  // optivem-sample:end

  then(): ThenContractStage;
  then(...args: unknown[]): ThenContractStage {
    assertNotAwaited(args);
    return this.given().then();
  }

  markAsExecuted(): void {
    this.executed = true;
  }

  async close(): Promise<void> {
    await this.app.closeAll();
  }

  private ensureNotExecuted(): void {
    if (this.executed) {
      throw new Error(
        'Scenario has already been executed. ' +
          'Each test method should contain only ONE scenario execution (Given-When-Then). ' +
          'Split multiple scenarios into separate test methods.',
      );
    }
  }
}

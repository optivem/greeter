import type { ScenarioContext } from '../scenario-context.js';
import type { ThenContractStage } from '../then/then-contract.js';
// optivem-sample:begin
import type { WhenStage } from '../when/when-stage.js';
// optivem-sample:end
import type { GivenStage } from './given-stage.js';
import { assertNotAwaited } from '../assert-not-awaited.js';

export class GivenJsonPlaceholder {
  constructor(
    private readonly stage: GivenStage,
    private readonly ctx: ScenarioContext,
  ) {}

  /** Every call fails with a 503. */
  unavailable(): this {
    this.ctx.jsonPlaceholderUnavailable = true;
    return this;
  }

  and(): GivenStage {
    return this.stage;
  }

  // optivem-sample:begin
  when(): WhenStage {
    return this.stage.when();
  }
  // optivem-sample:end

  then(): ThenContractStage;
  then(...args: unknown[]): ThenContractStage {
    assertNotAwaited(args);
    return this.stage.then();
  }
}

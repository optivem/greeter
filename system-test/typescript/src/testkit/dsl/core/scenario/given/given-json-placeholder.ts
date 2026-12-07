import type { ScenarioContext } from '../scenario-context.js';
import type { ThenContractStage } from '../then/then-contract.js';
import type { WhenStage } from '../when/when-stage.js';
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

  /** Every call answers only after the system's outbound timeout. */
  slow(): this {
    this.ctx.jsonPlaceholderSlow = true;
    return this;
  }

  and(): GivenStage {
    return this.stage;
  }

  when(): WhenStage {
    return this.stage.when();
  }

  then(): ThenContractStage;
  then(...args: unknown[]): ThenContractStage {
    assertNotAwaited(args);
    return this.stage.then();
  }
}

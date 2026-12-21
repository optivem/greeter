import type { UseCaseContext } from '../../shared/use-case-context.js';
import type { AppContext } from '../app-context.js';
import type { ScenarioContext } from '../scenario-context.js';
// optivem-sample:begin
import { WhenStage } from '../when/when-stage.js';
// optivem-sample:end
import { ThenContractStage } from '../then/then-contract.js';
import { GivenUser } from './given-user.js';
import { GivenJsonPlaceholder } from './given-json-placeholder.js';
import { assertNotAwaited } from '../assert-not-awaited.js';

export class GivenStage {
  constructor(
    private readonly app: AppContext,
    private readonly ctx: ScenarioContext,
    private readonly useCaseContext: UseCaseContext,
  ) {}

  user(): GivenUser {
    const config = GivenUser.defaultConfig();
    this.ctx.userConfigs.push(config);
    return new GivenUser(this, config);
  }

  jsonPlaceholder(): GivenJsonPlaceholder {
    return new GivenJsonPlaceholder(this, this.ctx);
  }

  and(): this {
    return this;
  }

  // optivem-sample:begin
  when(): WhenStage {
    return new WhenStage(this.app, this.ctx, this.useCaseContext);
  }
  // optivem-sample:end

  then(): ThenContractStage;
  then(...args: unknown[]): ThenContractStage {
    assertNotAwaited(args);
    return new ThenContractStage(this.app, this.ctx);
  }
}

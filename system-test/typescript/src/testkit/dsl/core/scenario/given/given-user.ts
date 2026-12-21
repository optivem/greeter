import { DEFAULTS } from '../defaults.js';
import type { UserConfig } from '../scenario-context.js';
import type { ThenContractStage } from '../then/then-contract.js';
// optivem-sample:begin
import type { WhenStage } from '../when/when-stage.js';
// optivem-sample:end
import type { GivenStage } from './given-stage.js';
import { assertNotAwaited } from '../assert-not-awaited.js';

export class GivenUser {
  constructor(
    private readonly stage: GivenStage,
    private readonly config: UserConfig,
  ) {}

  withId(userId: string): this {
    this.config.userId = userId;
    return this;
  }

  withName(name: string): this {
    this.config.name = name;
    return this;
  }

  /** JSONPlaceholder does not know this user. */
  thatDoesNotExist(): this {
    this.config.exists = false;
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

  static defaultConfig(): UserConfig {
    return { userId: DEFAULTS.USER_ID, name: DEFAULTS.USER_NAME, exists: true };
  }
}

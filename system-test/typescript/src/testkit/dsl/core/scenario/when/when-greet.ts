import { DEFAULTS } from '../defaults.js';
import type { UseCaseContext } from '../../shared/use-case-context.js';
import type { AppContext } from '../app-context.js';
import type { ScenarioContext } from '../scenario-context.js';
import { ThenGreetResultStage } from '../then/then-greet.js';
import { assertNotAwaited } from '../assert-not-awaited.js';

export class WhenGreet {
  private userId: string | null = null;

  constructor(
    private readonly app: AppContext,
    private readonly ctx: ScenarioContext,
    private readonly useCaseContext: UseCaseContext,
  ) {}

  withUserId(userId: string): this {
    this.userId = userId;
    return this;
  }

  then(): ThenGreetResultStage;
  then(...args: unknown[]): ThenGreetResultStage {
    assertNotAwaited(args);
    this.ctx.markExecuted();
    const userId = this.userId ?? this.ctx.userConfigs[0]?.userId ?? DEFAULTS.USER_ID;
    return new ThenGreetResultStage(this.app, this.ctx, this.useCaseContext, userId);
  }
}

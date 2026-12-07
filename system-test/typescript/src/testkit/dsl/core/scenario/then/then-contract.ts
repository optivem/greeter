import { expect } from '@playwright/test';
import type { Result } from '../../../../common/result.js';
import type { GetUserResponse } from '../../../../driver/port/external/jsonplaceholder/dtos/GetUserResponse.js';
import type { JsonPlaceholderErrorResponse } from '../../../../driver/port/external/jsonplaceholder/dtos/errors/JsonPlaceholderErrorResponse.js';
import type { AppContext } from '../app-context.js';
import type { ScenarioContext } from '../scenario-context.js';
import { arrangeGiven } from '../given/arrange-given.js';

type UserResult = Result<GetUserResponse, JsonPlaceholderErrorResponse>;
type OnFulfilled<T> = ((value: void) => T | PromiseLike<T>) | null | undefined;
type OnRejected<T> = ((reason: unknown) => T | PromiseLike<T>) | null | undefined;

/** Checks the external system's own behaviour, after the Given has staged it (no system action in between). */
export class ThenContractStage implements PromiseLike<void> {
  private readonly _userAssertions = new Map<string, ((result: UserResult) => void)[]>();
  private _executionPromise: Promise<void> | null = null;

  constructor(
    private readonly app: AppContext,
    private readonly ctx: ScenarioContext,
  ) {}

  user(userId: string): ThenContractUser {
    return new ThenContractUser(this, userId);
  }

  jsonPlaceholder(): ThenContractJsonPlaceholder {
    return new ThenContractJsonPlaceholder(this);
  }

  _addUserAssertion(userId: string, fn: (result: UserResult) => void): void {
    const assertions = this._userAssertions.get(userId) ?? [];
    assertions.push(fn);
    this._userAssertions.set(userId, assertions);
  }

  private execute(): Promise<void> {
    this._executionPromise ??= this._doExecute();
    return this._executionPromise;
  }

  private async _doExecute(): Promise<void> {
    await arrangeGiven(this.app, this.ctx);

    for (const [userId, assertions] of this._userAssertions) {
      const result = await this.app.jsonPlaceholderDriver.getUser({ userId });
      for (const fn of assertions) fn(result);
    }
  }

  then<TResult1 = void, TResult2 = never>(
    onfulfilled?: OnFulfilled<TResult1>,
    onrejected?: OnRejected<TResult2>,
  ): PromiseLike<TResult1 | TResult2> {
    return this.execute().then(onfulfilled, onrejected);
  }
}

export class ThenContractUser implements PromiseLike<void> {
  constructor(
    private readonly stage: ThenContractStage,
    private readonly userId: string,
  ) {}

  hasUserId(expectedUserId: string): this {
    this.stage._addUserAssertion(this.userId, (result) => {
      expect(result.success, JSON.stringify(result)).toBe(true);
      if (result.success) expect(result.value.userId).toBe(expectedUserId);
    });
    return this;
  }

  hasName(expectedName: string): this {
    this.stage._addUserAssertion(this.userId, (result) => {
      expect(result.success, JSON.stringify(result)).toBe(true);
      if (result.success) expect(result.value.name).toBe(expectedName);
    });
    return this;
  }

  then<TResult1 = void, TResult2 = never>(
    onfulfilled?: OnFulfilled<TResult1>,
    onrejected?: OnRejected<TResult2>,
  ): PromiseLike<TResult1 | TResult2> {
    return this.stage.then(onfulfilled, onrejected);
  }
}

export class ThenContractJsonPlaceholder implements PromiseLike<void> {
  constructor(private readonly stage: ThenContractStage) {}

  /** Asking for a user fails, whoever it is. */
  isUnavailable(userId = '1'): this {
    this.stage._addUserAssertion(userId, (result) => {
      expect(result.success, `Expected JSONPlaceholder to be unavailable, but got ${JSON.stringify(result)}`).toBe(false);
    });
    return this;
  }

  hasNoUser(userId: string): this {
    this.stage._addUserAssertion(userId, (result) => {
      expect(result.success, `Expected no user ${userId}, but got ${JSON.stringify(result)}`).toBe(false);
    });
    return this;
  }

  then<TResult1 = void, TResult2 = never>(
    onfulfilled?: OnFulfilled<TResult1>,
    onrejected?: OnRejected<TResult2>,
  ): PromiseLike<TResult1 | TResult2> {
    return this.stage.then(onfulfilled, onrejected);
  }
}

import { expect } from '@playwright/test';
import type { SystemError } from '../../../../driver/port/dtos/errors/SystemError.js';
import type { GreetResponse } from '../../../../driver/port/dtos/GreetResponse.js';
import type { UseCaseContext } from '../../shared/use-case-context.js';
import type { AppContext } from '../app-context.js';
import type { ScenarioContext } from '../scenario-context.js';
import { arrangeGiven } from '../given/arrange-given.js';

type OnFulfilled<T> = ((value: void) => T | PromiseLike<T>) | null | undefined;
type OnRejected<T> = ((reason: unknown) => T | PromiseLike<T>) | null | undefined;

export class ThenGreetResultStage implements PromiseLike<void> {
  private _expectSuccess = true;
  private readonly _greetingAssertions: ((greeting: GreetResponse, useCaseContext: UseCaseContext) => void)[] = [];
  private readonly _errorAssertions: ((error: SystemError, useCaseContext: UseCaseContext, elapsedMs: number) => void)[] = [];
  private _executionPromise: Promise<void> | null = null;

  constructor(
    private readonly app: AppContext,
    private readonly ctx: ScenarioContext,
    private readonly useCaseContext: UseCaseContext,
    private readonly userId: string,
  ) {}

  shouldSucceed(): ThenGreetSuccess {
    this._expectSuccess = true;
    return new ThenGreetSuccess(this);
  }

  shouldFail(): ThenGreetFailure {
    this._expectSuccess = false;
    return new ThenGreetFailure(this);
  }

  _addGreetingAssertion(fn: (greeting: GreetResponse, useCaseContext: UseCaseContext) => void): void {
    this._greetingAssertions.push(fn);
  }

  _addErrorAssertion(fn: (error: SystemError, useCaseContext: UseCaseContext, elapsedMs: number) => void): void {
    this._errorAssertions.push(fn);
  }

  private execute(): Promise<void> {
    this._executionPromise ??= this._doExecute();
    return this._executionPromise;
  }

  private async _doExecute(): Promise<void> {
    await arrangeGiven(this.app, this.ctx, { withDefaultUser: true });

    const startedAt = performance.now();
    const result = await this.app.myGreeter('dynamic').greet({ userId: this.userId });
    const elapsedMs = performance.now() - startedAt;

    if (this._expectSuccess) {
      expect(result.success, JSON.stringify(result)).toBe(true);
      if (result.success) {
        for (const fn of this._greetingAssertions) fn(result.value, this.useCaseContext);
      }
    } else {
      expect(result.success, JSON.stringify(result)).toBe(false);
      if (!result.success) {
        for (const fn of this._errorAssertions) fn(result.error, this.useCaseContext, elapsedMs);
      }
    }
  }

  then<TResult1 = void, TResult2 = never>(
    onfulfilled?: OnFulfilled<TResult1>,
    onrejected?: OnRejected<TResult2>,
  ): PromiseLike<TResult1 | TResult2> {
    return this.execute().then(onfulfilled, onrejected);
  }
}

export class ThenGreetSuccess implements PromiseLike<void> {
  constructor(private readonly stage: ThenGreetResultStage) {}

  and(): this {
    return this;
  }

  greeting(): ThenGreetGreeting {
    return new ThenGreetGreeting(this.stage);
  }

  then<TResult1 = void, TResult2 = never>(
    onfulfilled?: OnFulfilled<TResult1>,
    onrejected?: OnRejected<TResult2>,
  ): PromiseLike<TResult1 | TResult2> {
    return this.stage.then(onfulfilled, onrejected);
  }
}

export class ThenGreetGreeting implements PromiseLike<void> {
  constructor(private readonly stage: ThenGreetResultStage) {}

  hasMessage(expectedMessage: string): this {
    this.stage._addGreetingAssertion((greeting, useCaseContext) => {
      expect(greeting.message).toBe(useCaseContext.expandAliases(expectedMessage));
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

export class ThenGreetFailure implements PromiseLike<void> {
  constructor(private readonly stage: ThenGreetResultStage) {}

  and(): this {
    return this;
  }

  errorMessage(expected: string): this {
    this.stage._addErrorAssertion((error, useCaseContext) => {
      expect(error.message).toBe(useCaseContext.expandAliases(expected));
    });
    return this;
  }

  fieldErrorMessage(field: string, message: string): this {
    this.stage._addErrorAssertion((error, useCaseContext) => {
      const expandedMessage = useCaseContext.expandAliases(message);
      const fieldError = error.fieldErrors.find((fe) => fe.field === field);
      expect(fieldError?.message, `Expected field error for '${field}' in ${JSON.stringify(error.fieldErrors)}`).toBe(expandedMessage);
    });
    return this;
  }

  serviceUnavailable(): this {
    this.stage._addErrorAssertion((error) => {
      expect(error.status, 'Expected HTTP status 503 (the UI channel has no HTTP status; run this on the API channel)').toBe(503);
      expect(error.retryAfter, 'Expected a Retry-After header in whole seconds').toMatch(/^[1-9]\d*$/);
      expect(error.contentType, 'Expected Content-Type application/problem+json').toMatch(/^application\/problem\+json/);
    });
    return this;
  }

  failedWithinSeconds(seconds: number): this {
    this.stage._addErrorAssertion((_error, _useCaseContext, elapsedMs) => {
      expect(elapsedMs, `Expected the call to fail within ${seconds}s, but it took ${Math.round(elapsedMs)}ms`).toBeLessThanOrEqual(seconds * 1000);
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

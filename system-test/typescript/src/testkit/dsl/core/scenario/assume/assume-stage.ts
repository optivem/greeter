import { expect } from '@playwright/test';
import type { AppContext } from '../app-context.js';

export class AssumeStage {
  constructor(private readonly app: AppContext) {}

  myGreeter(): AssumeRunning {
    return new AssumeRunning(this, async () => {
      const result = await this.app.myGreeter().goToMyGreeter({});
      expect(result.success, JSON.stringify(result)).toBe(true);
    });
  }

  jsonPlaceholder(): AssumeRunning {
    return new AssumeRunning(this, async () => {
      const result = await this.app.jsonPlaceholderDriver.goToJsonPlaceholder();
      expect(result.success, JSON.stringify(result)).toBe(true);
    });
  }
}

export class AssumeRunning {
  constructor(
    private readonly stage: AssumeStage,
    private readonly checkFn: () => Promise<void>,
  ) {}

  async shouldBeRunning(): Promise<AssumeStage> {
    await this.checkFn();
    return this.stage;
  }
}

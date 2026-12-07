import { describe, it, expect, afterEach, vi } from 'vitest';
import path from 'node:path';
import { PactV3 } from '@pact-foundation/pact';
import { greet } from '../../../services/greeting-service';
import { greetUserOneInteraction } from '../../greeting.interactions';
import { routeApiTo } from '../../test-utils';

const provider = new PactV3({
  consumer: 'frontend',
  provider: 'backend',
  dir: path.resolve(process.cwd(), '../../../contracts'),
});

afterEach(() => {
  vi.unstubAllGlobals();
});

describe('greeting gateway narrow integration', () => {
  it('greets user 1 via greet directly', async () => {
    provider.addInteraction(greetUserOneInteraction());

    await provider.executeTest(async (mockserver) => {
      routeApiTo(mockserver.url);
      const result = await greet('1');

      expect(result.success).toBe(true);
      if (result.success) {
        expect(result.data.message).toBe('Hello, Leanne Graham!');
      }
    });
  });
});

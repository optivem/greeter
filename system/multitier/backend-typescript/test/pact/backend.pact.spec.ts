import { Verifier } from '@pact-foundation/pact';
import * as path from 'path';
import { ComponentHarness } from '../support/component-harness';

describe('Backend Pact Provider Verification', () => {
  const harness = new ComponentHarness();

  beforeAll(async () => {
    await harness.start();
  }, 120_000);

  afterAll(async () => {
    await harness.stop();
  }, 60_000);

  it('verifies the frontend consumer contract', async () => {
    // __dirname is system/multitier/backend-typescript/test/pact — five levels below the repo
    // root, where the consumer-owned contracts/ folder lives (same neutral location Java's
    // @PactFolder and the .NET verifier read from).
    const pactFile = path.resolve(
      __dirname,
      '../../../../../contracts/frontend-backend.json',
    );

    await new Verifier({
      provider: 'backend',
      providerBaseUrl: harness.baseUrl(),
      pactUrls: [pactFile],
      stateHandlers: {
        'user 1 exists': async () => {
          await harness.resetState();
          harness.returnsUser('1', 'Leanne Graham');
        },
      },
    }).verifyProvider();
  }, 120_000);
});

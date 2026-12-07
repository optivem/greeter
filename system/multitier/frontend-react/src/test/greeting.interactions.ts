// The one Pact interaction of the contract: the greeting for user 1.
import { MatchersV3 } from '@pact-foundation/pact';
import type { V3Interaction } from '@pact-foundation/pact';

const { like } = MatchersV3;

export function greetUserOneInteraction(): V3Interaction {
  return {
    states: [{ description: 'user 1 exists' }],
    uponReceiving: 'a greeting request for user 1',
    withRequest: { method: 'GET', path: '/api/greetings/1' },
    willRespondWith: {
      status: 200,
      headers: { 'Content-Type': 'application/json' },
      body: { message: like('Hello, Leanne Graham!') },
    },
  };
}

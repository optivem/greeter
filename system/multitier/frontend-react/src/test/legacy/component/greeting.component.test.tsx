import { describe, it, expect, vi, afterEach } from 'vitest';
import path from 'node:path';
import { PactV3 } from '@pact-foundation/pact';
import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { Greeting } from '../../../pages/Greeting';
import { greetUserOneInteraction } from '../../greeting.interactions';
import { renderWithProviders, routeApiTo } from '../../test-utils';

const provider = new PactV3({
  consumer: 'frontend',
  provider: 'backend',
  dir: path.resolve(process.cwd(), '../../../contracts'),
});

afterEach(() => {
  vi.unstubAllGlobals();
});

describe('Greeting', () => {
  it('shows the greeting for user 1', async () => {
    provider.addInteraction(greetUserOneInteraction());

    await provider.executeTest(async (mockserver) => {
      routeApiTo(mockserver.url);
      renderWithProviders(<Greeting />);

      await userEvent.type(screen.getByLabelText('User Id'), '1');
      await userEvent.click(screen.getByRole('button', { name: 'Greet' }));

      expect(await screen.findByText('Hello, Leanne Graham!')).toBeInTheDocument();
    });
  });
});

import { describe, it, expect, vi, afterEach } from 'vitest';
import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { Greeting } from '../../pages/Greeting';
import { seriousA11yViolations } from '../axe';
import { renderWithProviders } from '../test-utils';

afterEach(() => {
  vi.unstubAllGlobals();
});

function stubFetch(status: number, body: unknown) {
  vi.stubGlobal('fetch', vi.fn(() => Promise.resolve(new Response(JSON.stringify(body), { status }))));
}

describe('Greeting page', () => {
  it('shows the greeting', async () => {
    stubFetch(200, { message: 'Hello, Leanne Graham!' });
    renderWithProviders(<Greeting />);

    await userEvent.type(screen.getByLabelText('User Id'), '1');
    await userEvent.click(screen.getByRole('button', { name: 'Greet' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('Hello, Leanne Graham!');
  });

  it('has no serious accessibility violations', async () => {
    const { container } = renderWithProviders(<Greeting />);

    expect(await seriousA11yViolations(container)).toEqual([]);
  });

  it('shows the field error for an invalid id', async () => {
    stubFetch(422, {
      status: 422,
      detail: 'The request did not pass validation',
      errors: [{ field: 'userId', message: 'User id must be a whole number' }],
    });
    renderWithProviders(<Greeting />);

    await userEvent.type(screen.getByLabelText('User Id'), 'abc');
    await userEvent.click(screen.getByRole('button', { name: 'Greet' }));

    expect(await screen.findByText('userId: User id must be a whole number')).toBeInTheDocument();
  });
});

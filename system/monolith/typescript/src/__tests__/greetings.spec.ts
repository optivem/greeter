import * as db from '../lib/db';
import * as external from '../lib/external';
import { greet } from '../lib/greetings';

jest.mock('../lib/db');
jest.mock('../lib/external', () => ({
  ...jest.requireActual<typeof external>('../lib/external'),
  getUserName: jest.fn(),
}));

const getUserName = jest.mocked(external.getUserName);
const insertGreeting = jest.mocked(db.insertGreeting);

afterEach(() => {
  jest.resetAllMocks();
});

describe('greet', () => {
  it('greets the user by the name JSONPlaceholder has and records the greeting', async () => {
    getUserName.mockResolvedValue('Leanne Graham');

    await expect(greet('1')).resolves.toEqual({ message: 'Hello, Leanne Graham!' });

    expect(insertGreeting).toHaveBeenCalledTimes(1);
    expect(insertGreeting).toHaveBeenCalledWith({ userId: 1, userName: 'Leanne Graham', greetedAt: expect.any(Date) as Date });
  });

  it('returns null and records nothing when JSONPlaceholder has no such user', async () => {
    getUserName.mockResolvedValue(null);

    await expect(greet('9999')).resolves.toBeNull();

    expect(insertGreeting).not.toHaveBeenCalled();
  });

  it('lets an unavailable JSONPlaceholder through and records nothing', async () => {
    getUserName.mockRejectedValue(new external.JsonPlaceholderUnavailableError('down'));

    await expect(greet('1')).rejects.toThrow(external.JsonPlaceholderUnavailableError);

    expect(insertGreeting).not.toHaveBeenCalled();
  });
});

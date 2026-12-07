import type { Repository } from 'typeorm';
import type { Greeting } from '../entities/greeting.entity';
import { UnknownUserException } from '../exceptions/unknown-user.exception';
import { ValidationException } from '../exceptions/validation.exception';
import { JsonPlaceholderUnavailableException } from '../exceptions/jsonplaceholder-unavailable.exception';
import type { JsonPlaceholderGateway } from './external/jsonplaceholder.gateway';
import { GreetingService, USER_ID_INVALID } from './greeting.service';

describe('GreetingService', () => {
  const getUserName = jest.fn<Promise<string | null>, [string]>();
  const save = jest.fn((greeting: Greeting) => Promise.resolve(greeting));
  const create = jest.fn((fields: Partial<Greeting>) => fields as Greeting);
  const service = new GreetingService(
    { getUserName } as unknown as JsonPlaceholderGateway,
    { save, create } as unknown as Repository<Greeting>,
  );

  afterEach(() => {
    jest.resetAllMocks();
    create.mockImplementation((fields) => fields as Greeting);
    save.mockImplementation((greeting) => Promise.resolve(greeting));
  });

  it('greets the user by the name JSONPlaceholder has and records the greeting', async () => {
    getUserName.mockResolvedValue('Leanne Graham');

    await expect(service.greet('1')).resolves.toEqual({
      message: 'Hello, Leanne Graham!',
    });

    expect(save).toHaveBeenCalledTimes(1);
    expect(create).toHaveBeenCalledWith({
      userId: '1',
      userName: 'Leanne Graham',
      greetedAt: expect.any(Date) as Date,
    });
  });

  it('rejects an unknown user and records nothing', async () => {
    getUserName.mockResolvedValue(null);

    await expect(service.greet('9999')).rejects.toThrow(
      new UnknownUserException('9999'),
    );
    await expect(service.greet('9999')).rejects.toThrow(
      'User with id 9999 does not exist',
    );
    expect(save).not.toHaveBeenCalled();
  });

  it.each(['abc', '-1', '1.5', '1e3', ' 1', '', '1234567890'])(
    'rejects a user id that is not a positive integer: %j',
    async (userId) => {
      await expect(service.greet(userId)).rejects.toThrow(ValidationException);
      await expect(service.greet(userId)).rejects.toThrow(USER_ID_INVALID);
      expect(getUserName).not.toHaveBeenCalled();
      expect(save).not.toHaveBeenCalled();
    },
  );

  it.each(['1', '10', '999999999'])('accepts %s', async (userId) => {
    getUserName.mockResolvedValue('Someone');
    await expect(service.greet(userId)).resolves.toEqual({
      message: 'Hello, Someone!',
    });
  });

  it('lets an unavailable JSONPlaceholder through and records nothing', async () => {
    getUserName.mockRejectedValue(
      new JsonPlaceholderUnavailableException('down'),
    );

    await expect(service.greet('1')).rejects.toThrow(
      JsonPlaceholderUnavailableException,
    );
    expect(save).not.toHaveBeenCalled();
  });
});

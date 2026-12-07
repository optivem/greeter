import { USER_ID_INVALID, parseUserId } from '../lib/validation';

describe('parseUserId', () => {
  it.each(['1', '10', '999999999'])('accepts %s', (userId) => {
    expect(parseUserId(userId)).toEqual({ ok: true, value: userId });
  });

  it.each(['abc', '-1', '1.5', '1e3', ' 1', '', '1234567890'])('rejects a user id that is not a number: %j', (userId) => {
    expect(parseUserId(userId)).toEqual({ ok: false, errors: [{ field: 'userId', message: USER_ID_INVALID }] });
  });

  it('says what a valid user id is', () => {
    expect(USER_ID_INVALID).toBe('User id must be a positive integer');
  });
});

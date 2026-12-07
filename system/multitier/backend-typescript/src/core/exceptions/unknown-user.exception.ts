/** JSONPlaceholder has no user with the id the caller asked to greet. */
export class UnknownUserException extends Error {
  constructor(userId: string) {
    super(`User with id ${userId} does not exist`);
    this.name = 'UnknownUserException';
  }
}

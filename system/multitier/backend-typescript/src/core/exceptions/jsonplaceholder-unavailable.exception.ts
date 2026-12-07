/**
 * JSONPlaceholder could not answer: it is unreachable, timed out, returned an error
 * status or a malformed response. A user it reports as missing (404) is not this;
 * that is an UnknownUserException.
 */
export class JsonPlaceholderUnavailableException extends Error {
  constructor(message: string, options?: ErrorOptions) {
    super(message, options);
    this.name = 'JsonPlaceholderUnavailableException';
  }
}

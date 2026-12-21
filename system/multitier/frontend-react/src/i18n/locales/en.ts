// English source text. The app ships in English only.
export const en = {
  common: {
    errorBoundary: {
      title: 'Something went wrong',
      body: "We're sorry, but something unexpected happened. The error has been logged.",
      details: 'Error Details:',
      tryAgain: 'Try Again',
      goHome: 'Go to Home',
    },
    errors: {
      network: 'Network error: {{message}}',
      unexpectedResponse: 'Unexpected response from server. (Status: {{status}})',
      unexpected: 'An unexpected error occurred. (Status: {{status}})',
      validation: 'The request contains one or more validation errors',
    },
    // optivem-sample:begin
    greeting: {
      title: 'MyGreeter',
      userId: 'User Id',
      userIdInvalid: 'User id must be a positive integer',
      greet: 'Greet',
    },
    // optivem-sample:end
  },
};

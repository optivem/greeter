import {
  ArgumentsHost,
  Catch,
  ExceptionFilter,
  HttpException,
  Logger,
} from '@nestjs/common';
import type { Response } from 'express';
// optivem-sample:begin
import { ValidationException } from '../../core/exceptions/validation.exception';
import { UnknownUserException } from '../../core/exceptions/unknown-user.exception';
import { JsonPlaceholderUnavailableException } from '../../core/exceptions/jsonplaceholder-unavailable.exception';
// optivem-sample:end

// Errors go out as {title, status, detail[, errors]} with application/problem+json.
@Catch()
export class GlobalExceptionFilter implements ExceptionFilter {
  private readonly logger = new Logger(GlobalExceptionFilter.name);

  catch(exception: unknown, host: ArgumentsHost) {
    const response = host.switchToHttp().getResponse<Response>();

    // optivem-sample:begin
    if (exception instanceof UnknownUserException) {
      this.send(response, 404, 'Resource Not Found', exception.message);
      return;
    }
    if (exception instanceof ValidationException) {
      if (exception.fieldName === null) {
        this.send(response, 422, 'Validation Error', exception.message);
      } else {
        this.send(
          response,
          422,
          'Validation Error',
          'The request contains one or more validation errors',
          [{ field: exception.fieldName, message: exception.message }],
        );
      }
      return;
    }
    if (exception instanceof JsonPlaceholderUnavailableException) {
      // The JSONPlaceholder failure details are logged server-side only.
      this.logger.error('JSONPlaceholder unavailable', exception.stack);
      this.send(
        response,
        503,
        'Service Unavailable',
        "User information can't be retrieved right now",
      );
      return;
    }
    // optivem-sample:end
    if (exception instanceof HttpException && exception.getStatus() < 500) {
      // Framework errors (unknown route, wrong method, malformed body) keep their status.
      this.send(
        response,
        exception.getStatus(),
        exception.name,
        exception.message,
      );
      return;
    }
    // Logged server-side only: the message can carry internals.
    const error =
      exception instanceof Error ? exception : new Error(String(exception));
    this.logger.error('Unexpected error occurred', error.stack);
    this.send(
      response,
      500,
      'Internal Server Error',
      'An unexpected error occurred. Please try again later.',
    );
  }

  private send(
    response: Response,
    status: number,
    title: string,
    detail: string,
    errors?: { field: string; message: string }[],
  ) {
    const body: Record<string, unknown> = { title, status, detail };
    if (errors) {
      body.errors = errors;
    }
    response.status(status).type('application/problem+json').json(body);
  }
}

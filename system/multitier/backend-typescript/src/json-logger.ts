import { ConsoleLogger, type LogLevel } from '@nestjs/common';

interface JsonLogOptions {
  context: string;
  logLevel: LogLevel;
  writeStreamType?: 'stdout' | 'stderr';
  errorStack?: unknown;
}

/** Nest's built-in JSON console logger, one line per entry on stdout. */
export class JsonLogger extends ConsoleLogger {
  constructor() {
    super({ json: true });
  }

  protected override printAsJson(
    message: unknown,
    options: JsonLogOptions,
  ): void {
    super.printAsJson(message, { ...options, writeStreamType: 'stdout' });
  }
}

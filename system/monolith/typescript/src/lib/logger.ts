type Level = 'info' | 'warn' | 'error';

function describeError(error: unknown): { error?: string; stack?: string } {
  if (error === undefined) return {};
  if (error instanceof Error) return { error: `${error.name}: ${error.message}`, stack: error.stack };
  return { error: typeof error === 'string' ? error : JSON.stringify(error) };
}

/**
 * Structured JSON log line on stdout.
 */
function write(level: Level, message: string, error?: unknown): void {
  const details = describeError(error);
  const entry = {
    level,
    timestamp: new Date().toISOString(),
    message,
    ...details,
  };
  process.stdout.write(`${JSON.stringify(entry)}\n`);
}

export const logger = {
  info: (message: string) => write('info', message),
  warn: (message: string, error?: unknown) => write('warn', message, error),
  error: (message: string, error?: unknown) => write('error', message, error),
};

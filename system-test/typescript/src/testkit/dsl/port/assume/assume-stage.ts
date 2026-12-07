import type { AssumeRunning } from './steps/assume-running.js';

export interface AssumeStage {
  myGreeter(): AssumeRunning;
  erp(): AssumeRunning;
  tax(): AssumeRunning;
  clock(): AssumeRunning;
  identityProvider(): AssumeRunning;
}

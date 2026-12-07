// Together with `app-context.ts`, this file fills the role that Java/.NET collapse
// into a single `ExecutionResultContext`. Here the split is deliberate:
// `scenario-context.ts` holds Given-stage scenario data (the users JSONPlaceholder knows, its outages),
// and `app-context.ts` holds the active channel and driver registry.

export interface UserConfig {
  userId: string;
  name: string;
  /** False when JSONPlaceholder does not know the user. */
  exists: boolean;
}

export class ScenarioContext {
  userConfigs: UserConfig[] = [];
  /** When set, every JSONPlaceholder call fails, whatever users are staged. */
  jsonPlaceholderUnavailable = false;
  /** When set, every JSONPlaceholder call answers only after the system's outbound timeout. */
  jsonPlaceholderSlow = false;

  constructor(private readonly onExecuted?: () => void) {}

  /** Signals that the scenario's action has been initiated (called from each When-step's `then()`). */
  markExecuted(): void {
    this.onExecuted?.();
  }
}

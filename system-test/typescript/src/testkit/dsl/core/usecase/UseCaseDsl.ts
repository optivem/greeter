import type { AppContext, ChannelMode } from '../scenario/app-context.js';
import { UseCaseContext } from '../shared/use-case-context.js';
import { externalSystemModeFromEnv } from '../env.js';
import { MyGreeterDsl } from './MyGreeterDsl.js';
import { JsonPlaceholderDsl } from './external/jsonplaceholder/JsonPlaceholderDsl.js';

export class UseCaseDsl {
  private readonly useCaseContext: UseCaseContext;
  private _myGreeterDsl?: MyGreeterDsl;
  private _jsonPlaceholderDsl?: JsonPlaceholderDsl;

  constructor(private readonly app: AppContext) {
    this.useCaseContext = new UseCaseContext(externalSystemModeFromEnv());
  }

  myGreeter(mode?: ChannelMode): MyGreeterDsl {
    if (mode) {
      this._myGreeterDsl = new MyGreeterDsl(this.app.myGreeter(mode), this.useCaseContext);
    } else {
      this._myGreeterDsl ??= new MyGreeterDsl(this.app.myGreeter(mode), this.useCaseContext);
    }
    return this._myGreeterDsl;
  }

  jsonPlaceholder(): JsonPlaceholderDsl {
    this._jsonPlaceholderDsl ??= new JsonPlaceholderDsl(this.app.jsonPlaceholderDriver, this.useCaseContext);
    return this._jsonPlaceholderDsl;
  }

  async close(): Promise<void> {
    await this.app.closeAll();
  }
}

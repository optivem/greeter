import type { AppContext, ChannelMode } from '../scenario/app-context.js';
import { UseCaseContext } from '../shared/use-case-context.js';
import { externalSystemModeFromEnv } from '../env.js';
import { MyGreeterDsl } from './MyGreeterDsl.js';
import { ClockDsl } from './external/clock/ClockDsl.js';
import { ErpDsl } from './external/erp/ErpDsl.js';
import { TaxDsl } from './external/tax/TaxDsl.js';

export class UseCaseDsl {
  private readonly useCaseContext: UseCaseContext;
  private _myGreeterDsl?: MyGreeterDsl;
  private _clockDsl?: ClockDsl;
  private _erpDsl?: ErpDsl;
  private _taxDsl?: TaxDsl;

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

  clock(): ClockDsl {
    this._clockDsl ??= new ClockDsl(this.app.clockDriver, this.useCaseContext);
    return this._clockDsl;
  }

  erp(): ErpDsl {
    this._erpDsl ??= new ErpDsl(this.app.erpDriver, this.useCaseContext);
    return this._erpDsl;
  }

  tax(): TaxDsl {
    this._taxDsl ??= new TaxDsl(this.app.taxDriver, this.useCaseContext);
    return this._taxDsl;
  }

  async close(): Promise<void> {
    await this.app.closeAll();
  }
}

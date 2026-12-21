// Lives in the driver port's `shared` folder: the port root holds only driver interfaces, every
// other non-DTO type goes here (mirrors driver/adapter/shared and dsl/core/shared).
export interface AsyncCloseable {
  close(): Promise<void>;
}

import { ChannelType } from '../../../channel/channel-type.js';
import type { MyGreeterDriver } from '../../../driver/port/my-greeter-driver.js';
import type { JsonPlaceholderDriver } from '../../../driver/port/external/jsonplaceholder/json-placeholder-driver.js';
import type { ChannelMode } from '../../port/channel-mode.js';

export type { ChannelMode } from '../../port/channel-mode.js';

const STATIC_CHANNEL = ChannelType.API;

export class AppContext {
  private readonly myGreeterDrivers = new Map<string, MyGreeterDriver>();
  private readonly channelMode: ChannelMode;
  private readonly channel: string;
  private readonly myGreeterDriverFactory: (channel: string) => MyGreeterDriver;
  readonly jsonPlaceholderDriver: JsonPlaceholderDriver;

  constructor(opts: {
    channelMode: ChannelMode;
    channel: string;
    myGreeterDriverFactory: (channel: string) => MyGreeterDriver;
    jsonPlaceholderDriver: JsonPlaceholderDriver;
  }) {
    this.channelMode = opts.channelMode;
    this.channel = opts.channel;
    this.myGreeterDriverFactory = opts.myGreeterDriverFactory;
    this.jsonPlaceholderDriver = opts.jsonPlaceholderDriver;
  }

  myGreeter(mode?: ChannelMode): MyGreeterDriver {
    const resolvedMode = mode ?? this.channelMode;
    const channel = resolvedMode === 'static' ? STATIC_CHANNEL : this.channel;
    if (!this.myGreeterDrivers.has(channel)) {
      this.myGreeterDrivers.set(channel, this.myGreeterDriverFactory(channel));
    }
    return this.myGreeterDrivers.get(channel)!;
  }

  async closeAll(): Promise<void> {
    for (const driver of this.myGreeterDrivers.values()) {
      await driver.close();
    }
    await this.jsonPlaceholderDriver.close();
  }
}

import { loadConfiguration, type TestConfig } from '../../config/configuration-loader.js';
import { ScenarioDsl, AppContext } from './dsl/scenario-dsl.js';
import type { ChannelMode } from './dsl/scenario-dsl.js';
import { UseCaseContext } from './dsl/core/shared/use-case-context.js';
import { MyGreeterApiDriver } from './driver/adapter/api/my-greeter-api-driver.js';
import { MyGreeterUiDriver } from './driver/adapter/ui/my-greeter-ui-driver.js';
import { JsonPlaceholderRealDriver } from './driver/adapter/external/jsonplaceholder/json-placeholder-real-driver.js';
import { JsonPlaceholderStubDriver } from './driver/adapter/external/jsonplaceholder/json-placeholder-stub-driver.js';
import type { JsonPlaceholderDriver } from './driver/port/external/jsonplaceholder/json-placeholder-driver.js';
import type { Browser } from '@playwright/test';
import { ChannelType, type ChannelTypeValue } from './channel/channel-type.js';
import { channelModeFromEnv } from './dsl/core/env.js';
import type { ExternalSystemMode } from './dsl/port/external-system-mode.js';

export type Channel = ChannelTypeValue;
export type { ChannelMode } from './dsl/scenario-dsl.js';
export type { ExternalSystemMode } from './dsl/port/external-system-mode.js';

export interface ScenarioOptions {
  channel?: Channel;
  channelMode?: ChannelMode;
  externalSystemMode?: ExternalSystemMode;
  browser?: Browser;
}

export function createScenario(options: ScenarioOptions = {}): ScenarioDsl {
  const mode = options.externalSystemMode ?? 'real';
  const config = loadConfiguration({ externalSystemMode: mode });

  const channelMode = options.channelMode ?? channelModeFromEnv();
  const channel = options.channel ?? ChannelType.API;

  const app = new AppContext({
    channelMode,
    channel,
    myGreeterDriverFactory: (ch) => createMyGreeterDriverForChannel(config, ch as Channel, options),
    jsonPlaceholderDriver: createJsonPlaceholderDriver(config, mode),
  });

  const useCaseContext = new UseCaseContext(mode);
  return new ScenarioDsl(app, useCaseContext);
}

function createMyGreeterDriverForChannel(config: TestConfig, channel: Channel, options: ScenarioOptions) {
  if (channel === ChannelType.UI) {
    if (!options.browser) throw new Error('Browser is required for UI channel');
    return new MyGreeterUiDriver(config.myGreeter.frontendUrl, options.browser);
  }
  return new MyGreeterApiDriver(config.myGreeter.backendApiUrl);
}

function createJsonPlaceholderDriver(config: TestConfig, mode: ExternalSystemMode): JsonPlaceholderDriver {
  if (mode === 'stub') return new JsonPlaceholderStubDriver(config.externalSystems.jsonPlaceholder.url);
  return new JsonPlaceholderRealDriver(config.externalSystems.jsonPlaceholder.url);
}

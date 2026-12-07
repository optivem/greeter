import { bindChannels } from '@optivem/optivem-testing';
import { bindTestEach } from '../../../../src/testkit/fixtures/bindTestEach.js';
import { withAppAt } from '../../../../src/testkit/fixtures/withApp.js';
import { ChannelType } from '../../../../src/testkit/channel/channel-type.js';

const _test = withAppAt('acceptance');
const test = Object.assign(_test, {
    each: bindTestEach(_test),
    eachAlsoFirstRow: bindTestEach(_test, [ChannelType.API], [ChannelType.UI]),
});
const { forChannels } = bindChannels(test);
export { test, forChannels };
export { ChannelType } from '../../../../src/testkit/channel/channel-type.js';
export { expect } from '@playwright/test';

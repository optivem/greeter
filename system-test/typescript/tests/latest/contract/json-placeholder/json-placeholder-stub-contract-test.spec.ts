import { test } from '../base/fixtures.js';
import { registerJsonPlaceholderContractTests } from './BaseJsonPlaceholderContractTest.js';

test.use({ externalSystemMode: 'stub' });

registerJsonPlaceholderContractTests(test);

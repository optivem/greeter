import { test } from '../fixtures.js';
import { registerJsonPlaceholderContractTests } from './BaseJsonPlaceholderContractTest.js';

test.use({ externalSystemMode: 'real' });

registerJsonPlaceholderContractTests(test);

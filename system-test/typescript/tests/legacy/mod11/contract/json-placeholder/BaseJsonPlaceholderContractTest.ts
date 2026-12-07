import type { ContractTest } from '../base/BaseExternalSystemContractTest.js';

export function registerJsonPlaceholderContractTests(test: ContractTest): void {
  test('shouldBeAbleToGetUser', async ({ scenario }) => {
    await scenario.given().user().withId('1').withName('Leanne Graham').then().user('1').hasUserId('1').hasName('Leanne Graham');
  });

  test('shouldBeAbleToGetAnotherUser', async ({ scenario }) => {
    await scenario.given().user().withId('2').withName('Ervin Howell').then().user('2').hasUserId('2').hasName('Ervin Howell');
  });

  test('shouldReportUnknownUser', async ({ scenario }) => {
    await scenario.given().user().withId('9999').thatDoesNotExist().then().jsonPlaceholder().hasNoUser('9999');
  });
}

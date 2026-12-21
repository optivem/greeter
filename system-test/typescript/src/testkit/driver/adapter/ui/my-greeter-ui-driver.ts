import type { Browser } from '@playwright/test';
import type { Result } from '../../../common/result.js';
import { success, failure } from '../../../common/result.js';
import type { GoToMyGreeterRequest } from '../../port/dtos/GoToMyGreeterRequest.js';
import type { GoToMyGreeterResponse } from '../../port/dtos/GoToMyGreeterResponse.js';
// optivem-sample:begin
import type { GreetRequest } from '../../port/dtos/GreetRequest.js';
import type { GreetResponse } from '../../port/dtos/GreetResponse.js';
// optivem-sample:end
import type { SystemError } from '../../port/dtos/errors/SystemError.js';
import type { MyGreeterDriver } from '../../port/my-greeter-driver.js';
import { MyGreeterUiClient } from './client/MyGreeterUiClient.js';
// optivem-sample:begin
import { GreetingPage } from './client/pages/GreetingPage.js';
// optivem-sample:end

export class MyGreeterUiDriver implements MyGreeterDriver {
  private readonly client: MyGreeterUiClient;

  constructor(baseUrl: string, browser: Browser) {
    this.client = new MyGreeterUiClient(baseUrl, browser);
  }

  async goToMyGreeter(_request: GoToMyGreeterRequest): Promise<Result<GoToMyGreeterResponse, SystemError>> {
    const result = await this.client.openGreetingPage();
    if (result.success) return success({});
    return failure(result.error);
  }

  // optivem-sample:begin
  async greet(request: GreetRequest): Promise<Result<GreetResponse, SystemError>> {
    const pageResult = await this.client.openGreetingPage();
    if (!pageResult.success) return failure(pageResult.error);

    const greetingPage = pageResult.value;
    await greetingPage.inputUserId(request.userId);
    await greetingPage.clickGreet();

    const notificationResult = await greetingPage.getResult();
    if (notificationResult.success) {
      return success({ message: GreetingPage.getMessage(notificationResult.value) });
    }
    return failure(notificationResult.error);
  }
  // optivem-sample:end

  async close(): Promise<void> {
    await this.client.close();
  }
}

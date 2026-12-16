import { Controller, Get } from '@nestjs/common';

/** /health is the probe for the system tests and the Docker HEALTHCHECK. */
@Controller()
export class HealthController {
  @Get('health')
  checkHealth() {
    return { status: 'UP' };
  }
}

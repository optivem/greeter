import { Controller, Get, Param } from '@nestjs/common';
import { GreetingResponse } from '../../core/dtos/greeting-response.dto';
import { GreetingService } from '../../core/services/greeting.service';

/** Greeting is public: every route is reachable. */
@Controller('api/greetings')
export class GreetingController {
  constructor(private readonly greetingService: GreetingService) {}

  @Get(':userId')
  greet(@Param('userId') userId: string): Promise<GreetingResponse> {
    return this.greetingService.greet(userId);
  }
}

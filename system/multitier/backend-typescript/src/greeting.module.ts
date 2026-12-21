import { Module } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { GreetingController } from './api/controller/greeting.controller';
import { GreetingService } from './core/services/greeting.service';
import { JsonPlaceholderGateway } from './core/services/external/jsonplaceholder.gateway';
import { Greeting } from './core/entities/greeting.entity';

// The greeting sample (UC-001): its controller, service, gateway and entity registration.
@Module({
  imports: [TypeOrmModule.forFeature([Greeting])],
  controllers: [GreetingController],
  providers: [GreetingService, JsonPlaceholderGateway],
})
export class GreetingModule {}

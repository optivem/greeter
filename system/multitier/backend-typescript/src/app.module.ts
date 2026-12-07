import { Module } from '@nestjs/common';
import { ConfigModule, ConfigService } from '@nestjs/config';
import { TypeOrmModule } from '@nestjs/typeorm';
import { HealthController } from './api/controller/health.controller';
import { GreetingController } from './api/controller/greeting.controller';
import { StatusController } from './api/controller/status.controller';
import { OpenApiController } from './api/controller/openapi.controller';
import { GreetingService } from './core/services/greeting.service';
import { StatusService } from './core/services/status.service';
import { JsonPlaceholderGateway } from './core/services/external/jsonplaceholder.gateway';
import { Greeting } from './core/entities/greeting.entity';

// Environment values are strings; a port that is not a number fails at startup, not on first connect.
function parsePort(value: string): number {
  const port = Number(value);
  if (!Number.isInteger(port) || port <= 0) {
    throw new Error(
      `POSTGRES_DB_PORT must be a positive integer, got: ${value}`,
    );
  }
  return port;
}

@Module({
  imports: [
    ConfigModule.forRoot({
      isGlobal: true,
    }),
    TypeOrmModule.forRootAsync({
      imports: [ConfigModule],
      inject: [ConfigService],
      useFactory: (configService: ConfigService) => {
        const host = configService.get<string>('POSTGRES_DB_HOST', 'localhost');
        const port = parsePort(
          configService.get<string>('POSTGRES_DB_PORT', '5432'),
        );
        const database = configService.get<string>('POSTGRES_DB_NAME', 'app');
        const username = configService.get<string>('POSTGRES_DB_USER', 'app');
        const password = configService.get<string>(
          'POSTGRES_DB_PASSWORD',
          'app',
        );
        return {
          type: 'postgres' as const,
          host,
          port,
          database,
          username,
          password,
          entities: [Greeting],
          synchronize: false,
          logging: configService.get<string>('NODE_ENV') !== 'production',
        };
      },
    }),
    TypeOrmModule.forFeature([Greeting]),
  ],
  controllers: [
    HealthController,
    StatusController,
    GreetingController,
    OpenApiController,
  ],
  providers: [GreetingService, StatusService, JsonPlaceholderGateway],
})
export class AppModule {}

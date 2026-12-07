import { Injectable } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { GreetingResponse } from '../dtos/greeting-response.dto';
import { Greeting } from '../entities/greeting.entity';
import { UnknownUserException } from '../exceptions/unknown-user.exception';
import { ValidationException } from '../exceptions/validation.exception';
import { JsonPlaceholderGateway } from './external/jsonplaceholder.gateway';

// A JSONPlaceholder user id: digits only, at most 9 of them (so it fits an int and a BIGINT).
const USER_ID_PATTERN = /^[0-9]{1,9}$/;

export const USER_ID_INVALID = 'User id must be a positive integer';

@Injectable()
export class GreetingService {
  constructor(
    private readonly jsonPlaceholder: JsonPlaceholderGateway,
    @InjectRepository(Greeting)
    private readonly greetingRepository: Repository<Greeting>,
  ) {}

  /** Greets the user by the name JSONPlaceholder has for the id, and records the greeting served. */
  async greet(userId: string): Promise<GreetingResponse> {
    if (!USER_ID_PATTERN.test(userId)) {
      throw new ValidationException('userId', USER_ID_INVALID);
    }

    const name = await this.jsonPlaceholder.getUserName(userId);
    if (name === null) {
      throw new UnknownUserException(userId);
    }

    await this.greetingRepository.save(
      this.greetingRepository.create({
        userId,
        userName: name,
        greetedAt: new Date(),
      }),
    );
    return { message: `Hello, ${name}!` };
  }
}

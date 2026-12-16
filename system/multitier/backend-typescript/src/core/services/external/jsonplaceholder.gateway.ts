import { Injectable } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { JsonPlaceholderUserResponse } from '../../dtos/external/jsonplaceholder-user-response.dto';
import { errorMessage, fetchJson, isNotFound } from './fetch-json';
import { JsonPlaceholderUnavailableException } from '../../exceptions/jsonplaceholder-unavailable.exception';

// Plain request timeout, so a slow JSONPlaceholder cannot hang a request.
const REQUEST_TIMEOUT_MS = 5000;

/** The user directory: JSONPlaceholder's `GET <base>/users/{id}`. */
@Injectable()
export class JsonPlaceholderGateway {
  private readonly baseUrl: string;

  constructor(private readonly configService: ConfigService) {
    this.baseUrl = this.configService
      .get<string>(
        'JSONPLACEHOLDER_API_URL',
        'https://jsonplaceholder.typicode.com',
      )
      .replace(/\/+$/, '');
  }

  /** The user's name, or null when JSONPlaceholder reports there is no such user (404). */
  async getUserName(userId: string): Promise<string | null> {
    const url = `${this.baseUrl}/users/${encodeURIComponent(userId)}`;
    try {
      const user = await fetchJson(
        url,
        JsonPlaceholderUserResponse,
        AbortSignal.timeout(REQUEST_TIMEOUT_MS),
      );
      return user.name;
    } catch (e) {
      if (isNotFound(e)) {
        return null;
      }
      throw new JsonPlaceholderUnavailableException(
        `Failed to fetch user ${userId}. ${errorMessage(e)}`,
        { cause: e },
      );
    }
  }
}

import { IsString } from 'class-validator';

// Only the field the greeting uses is required; anything else in the response (address, company, ...) is ignored.
export class JsonPlaceholderUserResponse {
  @IsString()
  name!: string;
}

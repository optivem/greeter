import { NextResponse, type NextRequest } from 'next/server';
import { JsonPlaceholderUnavailableError } from '@/lib/external';
import { internalErrorResponse, jsonPlaceholderUnavailableResponse, notFoundResponse, validationErrorResponse } from '@/lib/errors';
import { greet, userNotFoundDetail } from '@/lib/greetings';
import { parseUserId } from '@/lib/validation';

export const dynamic = 'force-dynamic';

/** Greets the user JSONPlaceholder has under this id: {"message": "Hello, <name>!"}. */
export async function GET(_request: NextRequest, { params }: { params: Promise<{ userId: string }> }) {
  try {
    const parsed = parseUserId((await params).userId);
    if (!parsed.ok) {
      return validationErrorResponse(parsed.errors);
    }
    const greeting = await greet(parsed.value);
    if (!greeting) {
      return notFoundResponse(userNotFoundDetail(parsed.value));
    }
    return NextResponse.json(greeting);
  } catch (error) {
    if (error instanceof JsonPlaceholderUnavailableError) {
      return jsonPlaceholderUnavailableResponse(error);
    }
    return internalErrorResponse(error);
  }
}

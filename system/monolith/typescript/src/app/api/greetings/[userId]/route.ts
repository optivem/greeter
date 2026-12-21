import { NextResponse, type NextRequest } from 'next/server';
import { errorResponse } from '@/lib/errors';
import { greet } from '@/lib/greetings';

export const dynamic = 'force-dynamic';

/** Greets the user JSONPlaceholder has under this id: {"message": "Hello, <name>!"}. */
export async function GET(_request: NextRequest, { params }: { params: Promise<{ userId: string }> }) {
  try {
    return NextResponse.json(await greet((await params).userId));
  } catch (error) {
    return errorResponse(error);
  }
}

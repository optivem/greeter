import { type NextRequest, NextResponse } from 'next/server';
import { findCustomerProfile, upsertCustomerProfile } from '@/lib/db';
import { PUBLIC_CALLER } from '@/lib/caller';
import { parseUpdateProfileRequest } from '@/lib/validation';
import { toProfileResponse } from '@/lib/profile';
import { isRecord } from '@/lib/type-guards';
import {
  badRequestResponse,
  internalErrorResponse,
  validationErrorResponse,
} from '@/lib/errors';

// UC-010 Manage Profile: the public caller reads and saves the one profile.

export async function GET() {
  try {
    const caller = PUBLIC_CALLER;
    return NextResponse.json(toProfileResponse(await findCustomerProfile(caller.subject), caller));
  } catch (error) {
    return internalErrorResponse(error);
  }
}

export async function PUT(request: NextRequest) {
  try {
    const caller = PUBLIC_CALLER;

    const body: unknown = await request.json().catch(() => undefined);
    if (!isRecord(body)) {
      return badRequestResponse('Invalid request format');
    }

    const parsed = parseUpdateProfileRequest(body);
    if (!parsed.ok) {
      return validationErrorResponse(parsed.errors);
    }

    const saved = await upsertCustomerProfile({ owner: caller.subject, ...parsed.value });
    return NextResponse.json(toProfileResponse(saved, caller));
  } catch (error) {
    return internalErrorResponse(error);
  }
}

/**
 * Who a request acts for. There is no sign-in, so every request is made by {@link PUBLIC_CALLER}: one shared
 * public caller that owns the orders and the profile, and may see and manage all of them.
 */
export interface Caller {
  subject: string;
  username: string;
  admin: boolean;
  email: string | null;
  firstName: string | null;
  lastName: string | null;
  country: string | null;
}

export const PUBLIC_CALLER: Caller = {
  subject: 'public',
  username: 'public',
  admin: true,
  email: null,
  firstName: null,
  lastName: null,
  country: null,
};

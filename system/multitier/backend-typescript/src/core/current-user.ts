/**
 * The caller the services act for. There is no sign-in, so every request is made by {@link PUBLIC_USER}:
 * one shared public caller that owns the orders and the profile, and may see and manage all of them.
 */
export interface CurrentUser {
  subject: string;
  username: string;
  admin: boolean;
  email: string | null;
  firstName: string | null;
  lastName: string | null;
  country: string | null;
}

export const PUBLIC_USER: CurrentUser = {
  subject: 'public',
  username: 'public',
  admin: true,
  email: null,
  firstName: null,
  lastName: null,
  country: null,
};

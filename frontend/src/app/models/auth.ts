export interface AuthUser {
  email: string;
  /** IANA zone, "auto" for automatic detection, or null when the account never chose one. */
  timeZone?: string | null;
  admin?: boolean;
}

export const AUTO_TIME_ZONE = 'auto';

export const PASSWORD_RULE = /^(?=.*\d).{8,}$/;
export const EMAIL_RULE = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;

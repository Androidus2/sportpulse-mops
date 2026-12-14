export interface AuthUser {
  email: string;
}

export const PASSWORD_RULE = /^(?=.*\d).{8,}$/;
export const EMAIL_RULE = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;

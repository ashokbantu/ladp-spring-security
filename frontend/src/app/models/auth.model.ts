export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInMs: number;
  username: string;
  roles: string[];
}

export interface WelcomeResponse {
  username: string;
  roles: string[];
  message: string;
}

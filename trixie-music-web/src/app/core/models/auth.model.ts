export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  profilePicture?: File | null;
}

export interface LoginResponse {
  token: string;
}

export interface UserProfile {
  id: string;
  username: string;
  email: string;
  pfpRoute: string | null;
  active: boolean;
  roles: string[];
}

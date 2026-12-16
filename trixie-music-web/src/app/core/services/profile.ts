import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { JSendResponse } from '../models/common.model';

export interface UserProfileData {
  id: string;
  username: string;
  email: string;
  pfpRoute: string | null;
  roles: string[];
}

@Injectable({ providedIn: 'root' })
export class ProfileService {
  private readonly http = inject(HttpClient);
  private readonly api = `${environment.apiUrl}/users`;

  getMyProfile(): Observable<JSendResponse<UserProfileData>> {
    return this.http.get<JSendResponse<UserProfileData>>(`${this.api}/me`);
  }

  updateMyProfile(username: string, email: string, profilePicture?: File | null): Observable<JSendResponse<string>> {
    const formData = new FormData();
    formData.append('username', username.trim());
    formData.append('email', email.trim());
    if (profilePicture) {
      formData.append('profilePicture', profilePicture);
    }
    return this.http.put<JSendResponse<string>>(`${this.api}/me`, formData);
  }

  deleteMyProfilePicture(): Observable<JSendResponse<string>> {
    return this.http.delete<JSendResponse<string>>(`${this.api}/me/profile-picture`);
  }
}

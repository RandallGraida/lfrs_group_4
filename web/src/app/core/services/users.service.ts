import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { UserModel } from '../../features/auth/models/user.model';
import { AuthService } from '../../features/auth/services/auth.service';

@Injectable({ providedIn: 'root' })
export class UsersService {
  constructor(
    private readonly http: HttpClient,
    private readonly authService: AuthService,
  ) {}

  getByEmail(email: string): Observable<UserModel> {
    return this.http.get<UserModel>(`${environment.apiBaseUrl}/api/users/by-email?email=${encodeURIComponent(email)}`);
  }

  updateProfile(user: UserModel): Observable<UserModel> {
    return this.http.put<UserModel>(`${environment.apiBaseUrl}/api/users/profile`, user).pipe(
      tap((updatedUser) => this.authService.setCurrentUser(updatedUser)),
    );
  }
}

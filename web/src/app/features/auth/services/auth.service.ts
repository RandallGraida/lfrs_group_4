import { HttpClient } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { AuthSessionModel } from '../models/auth-session.model';
import { UserModel } from '../models/user.model';
import { environment } from '../../../../environments/environment';

type LoginPayload = { email: string; password: string };

@Injectable({ providedIn: 'root' })
export class AuthService {
  constructor(private readonly http: HttpClient) {}

  private readonly tokenSignal = signal<string | null>(null);
  private readonly userSignal = signal<UserModel | null>(null);

  readonly accessToken = this.tokenSignal.asReadonly();
  readonly currentUser = this.userSignal.asReadonly();

  signIn(payload: LoginPayload): Observable<AuthSessionModel> {
    return this.http.post<AuthSessionModel>(`${environment.apiBaseUrl}/api/auth/login`, payload).pipe(
      tap((session) => {
        this.tokenSignal.set(session.accessToken);
        this.userSignal.set(session.user);
      }),
    );
  }

  signOut(): void {
    this.tokenSignal.set(null);
    this.userSignal.set(null);
  }
}

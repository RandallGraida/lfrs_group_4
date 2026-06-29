import { HttpClient } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { AuthSessionModel } from '../models/auth-session.model';
import { UserModel } from '../models/user.model';
import { environment } from '../../../../environments/environment';

type LoginPayload = { email: string; password: string };
type SignupPayload = Omit<UserModel, 'id'>;

@Injectable({ providedIn: 'root' })
export class AuthService {
  private static readonly storageKey = 'lfrs.web.session';

  constructor(private readonly http: HttpClient) {}

  private readonly tokenSignal = signal<string | null>(null);
  private readonly userSignal = signal<UserModel | null>(null);

  readonly accessToken = this.tokenSignal.asReadonly();
  readonly currentUser = this.userSignal.asReadonly();

  restoreSession(): void {
    const raw = localStorage.getItem(AuthService.storageKey);
    if (!raw) {
      return;
    }

    try {
      const session = JSON.parse(raw) as AuthSessionModel;
      this.tokenSignal.set(session.accessToken);
      this.userSignal.set(session.user);
    } catch {
      localStorage.removeItem(AuthService.storageKey);
    }
  }

  signIn(payload: LoginPayload): Observable<AuthSessionModel> {
    return this.http.post<AuthSessionModel>(`${environment.apiBaseUrl}/api/auth/login`, payload).pipe(
      tap((session) => this.storeSession(session)),
    );
  }

  signUp(payload: SignupPayload): Observable<AuthSessionModel> {
    return this.http.post<AuthSessionModel>(`${environment.apiBaseUrl}/api/auth/signup`, payload).pipe(
      tap((session) => this.storeSession(session)),
    );
  }

  setCurrentUser(user: UserModel): void {
    const token = this.tokenSignal();
    this.userSignal.set(user);
    if (token) {
      localStorage.setItem(
        AuthService.storageKey,
        JSON.stringify({ user, accessToken: token } satisfies AuthSessionModel),
      );
    }
  }

  isAuthenticated(): boolean {
    return !!this.tokenSignal() && !!this.userSignal();
  }

  isAdmin(): boolean {
    return this.currentUser()?.role === 'Administrator';
  }

  signOut(): void {
    this.tokenSignal.set(null);
    this.userSignal.set(null);
    localStorage.removeItem(AuthService.storageKey);
  }

  private storeSession(session: AuthSessionModel): void {
    this.tokenSignal.set(session.accessToken);
    this.userSignal.set(session.user);
    localStorage.setItem(AuthService.storageKey, JSON.stringify(session));
  }
}

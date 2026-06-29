import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('stores the session after sign in and clears it on sign out', () => {
    service.signIn({
      email: 'alex@example.com',
      password: 'secret123',
    }).subscribe();

    const request = httpMock.expectOne('http://localhost:8080/api/auth/login');
    expect(request.request.method).toBe('POST');
    request.flush({
      user: {
        id: 1,
        name: 'Alex',
        email: 'alex@example.com',
      },
      accessToken: 'token-123',
    });

    expect(service.accessToken()).toBe('token-123');
    expect(service.currentUser()?.email).toBe('alex@example.com');

    service.signOut();

    expect(service.accessToken()).toBeNull();
    expect(service.currentUser()).toBeNull();
  });

  it('restores a persisted session from localStorage', () => {
    localStorage.setItem(
      'lfrs.web.session',
      JSON.stringify({
        user: {
          id: 2,
          name: 'Jamie',
          email: 'jamie@example.com',
          role: 'Administrator',
        },
        accessToken: 'persisted-token',
      }),
    );

    service.restoreSession();

    expect(service.accessToken()).toBe('persisted-token');
    expect(service.currentUser()?.role).toBe('Administrator');
  });
});

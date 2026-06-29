import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { AuthService } from '../../services/auth.service';
import { LoginPageComponent } from './login-page.component';

describe('LoginPageComponent', () => {
  let fixture: ComponentFixture<LoginPageComponent>;
  let authService: Pick<AuthService, 'signIn'>;
  let router: Router;

  beforeEach(async () => {
    authService = {
      signIn: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [LoginPageComponent, RouterTestingModule.withRoutes([])],
      providers: [
        { provide: AuthService, useValue: authService },
      ],
    }).compileComponents();

    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);

    fixture = TestBed.createComponent(LoginPageComponent);
    fixture.detectChanges();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('shows a validation message for incomplete input', () => {
    fixture.componentInstance.submit();

    expect(fixture.componentInstance.errorMessage).toBe('Enter a valid email and password.');
  });

  it('navigates to the dashboard after a successful sign in', () => {
    vi.mocked(authService.signIn).mockReturnValue(
      of({
        user: {
          id: 1,
          name: 'Alex',
          email: 'alex@example.com',
        },
        accessToken: 'token-123',
      }),
    );

    fixture.componentInstance.form.setValue({
      email: 'alex@example.com',
      password: 'secret123',
    });

    fixture.componentInstance.submit();

    expect(authService.signIn).toHaveBeenCalledWith({
      email: 'alex@example.com',
      password: 'secret123',
    });
    expect(router.navigateByUrl).toHaveBeenCalledWith('/dashboard');
  });
});

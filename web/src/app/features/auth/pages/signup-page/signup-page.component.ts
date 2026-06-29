import { NgIf } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  standalone: true,
  selector: 'lfrs-signup-page',
  imports: [ReactiveFormsModule, NgIf, RouterLink],
  templateUrl: './signup-page.component.html',
})
export class SignupPageComponent {
  private readonly fb = inject(FormBuilder);

  readonly form = this.fb.nonNullable.group({
    name: ['', [Validators.required]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
    studentNo: ['', [Validators.required]],
    program: ['', [Validators.required]],
    section: ['', [Validators.required]],
  });

  errorMessage = '';

  constructor(
    private readonly authService: AuthService,
    private readonly router: Router,
  ) {}

  submit(): void {
    if (this.form.invalid) {
      this.errorMessage = 'Complete all required account fields.';
      return;
    }

    this.authService
      .signUp({
        ...this.form.getRawValue(),
        role: 'Standard User',
      })
      .subscribe({
        next: () => this.router.navigateByUrl('/dashboard'),
        error: () => {
          this.errorMessage = 'Signup failed. Check the form values and try again.';
        },
      });
  }
}

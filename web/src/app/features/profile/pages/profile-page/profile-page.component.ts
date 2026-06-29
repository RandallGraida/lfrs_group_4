import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { UsersService } from '../../../../core/services/users.service';
import { AuthService } from '../../../auth/services/auth.service';

@Component({
  standalone: true,
  selector: 'lfrs-profile-page',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './profile-page.component.html',
})
export class ProfilePageComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly usersService = inject(UsersService);

  readonly form = this.fb.nonNullable.group({
    id: [0],
    name: ['', [Validators.required]],
    email: ['', [Validators.required, Validators.email]],
    studentNo: ['', [Validators.required]],
    program: ['', [Validators.required]],
    section: ['', [Validators.required]],
    role: ['Standard User'],
    password: [''],
    avatarPath: [''],
  });

  successMessage = '';
  errorMessage = '';

  ngOnInit(): void {
    const user = this.authService.currentUser();
    if (!user) {
      return;
    }

    this.form.patchValue({
      id: user.id,
      name: user.name,
      email: user.email,
      studentNo: user.studentNo ?? '',
      program: user.program ?? '',
      section: user.section ?? '',
      role: user.role ?? 'Standard User',
      password: user.password ?? '',
      avatarPath: user.avatarPath ?? '',
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.errorMessage = 'Complete all profile fields before saving.';
      this.successMessage = '';
      return;
    }

    this.usersService.updateProfile(this.form.getRawValue()).subscribe({
      next: () => {
        this.successMessage = 'Profile updated.';
        this.errorMessage = '';
      },
      error: () => {
        this.errorMessage = 'Profile update failed.';
        this.successMessage = '';
      },
    });
  }
}

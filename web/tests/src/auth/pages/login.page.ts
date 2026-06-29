import { Page, expect } from '@playwright/test';
import { mockSuccessfulLogin } from '../api/auth-api.mock';

export class LoginPage {
  readonly page: Page;

  constructor(page: Page) {
    this.page = page;
  }

  async goto() {
    await this.page.goto('/login');
  }

  async signIn(email: string, password: string) {
    await mockSuccessfulLogin(this.page, { email, password });
    await this.goto();
    await this.page.getByTestId('login-email').fill(email);
    await this.page.getByTestId('login-password').fill(password);
    await this.page.getByTestId('login-submit').click();
    await this.page.waitForURL('**/dashboard');
  }
}

import { expect, Locator, Page } from '@playwright/test';

export class AppShellPage {
  readonly page: Page;
  readonly dashboardLink: Locator;
  readonly itemsLink: Locator;
  readonly signInLink: Locator;

  constructor(page: Page) {
    this.page = page;
    this.dashboardLink = page.getByTestId('nav-dashboard');
    this.itemsLink = page.getByTestId('nav-items');
    this.signInLink = page.getByTestId('nav-login');
  }

  async goto(path = '/dashboard') {
    await this.page.goto(path);
    await this.page.waitForLoadState('networkidle');
  }

  async signIn(email: string, password: string) {
    await this.page.route('**/api/auth/login', async (route) => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          user: {
            id: 1,
            name: 'Test User',
            email,
            password,
            role: 'Standard User',
          },
          accessToken: 'test-token',
        }),
      });
    });

    await this.page.goto('/login');
    await this.page.getByTestId('login-email').fill(email);
    await this.page.getByTestId('login-password').fill(password);
    await this.page.getByTestId('login-submit').click();
    await this.page.waitForURL('**/dashboard');
  }

  async expectShell() {
    await expect(this.page.getByTestId('app-shell')).toBeVisible();
    await expect(this.dashboardLink).toBeVisible();
    await expect(this.itemsLink).toBeVisible();
    await expect(this.signInLink).toBeVisible();
  }
}

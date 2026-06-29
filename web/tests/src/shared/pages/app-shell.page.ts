import { expect, Locator, Page } from '@playwright/test';

export class AppShellPage {
  readonly page: Page;
  readonly dashboardLink: Locator;
  readonly itemsLink: Locator;
  readonly signInLink: Locator;
  readonly signOutButton: Locator;

  constructor(page: Page) {
    this.page = page;
    this.dashboardLink = page.getByTestId('nav-dashboard');
    this.itemsLink = page.getByTestId('nav-items');
    this.signInLink = page.getByTestId('nav-login');
    this.signOutButton = page.getByTestId('nav-logout');
  }

  async goto(path = '/dashboard') {
    await this.page.goto(path);
    await this.page.waitForLoadState('networkidle');
  }

  async expectShell(state: 'guest' | 'authenticated' = 'guest') {
    await expect(this.page.getByTestId('app-shell')).toBeVisible();
    await expect(this.dashboardLink).toBeVisible();
    await expect(this.itemsLink).toBeVisible();

    if (state === 'guest') {
      await expect(this.signInLink).toBeVisible();
      return;
    }

    await expect(this.signOutButton).toBeVisible();
  }
}

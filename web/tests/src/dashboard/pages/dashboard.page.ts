import { Page, Locator, expect } from '@playwright/test';

export class DashboardPage {
  readonly page: Page;
  readonly dashboardPanel: Locator;

  constructor(page: Page) {
    this.page = page;
    this.dashboardPanel = page.getByTestId('dashboard-panel');
  }

  async goto() {
    await this.page.goto('/dashboard');
  }

  async expectDashboardVisible() {
    await expect(this.dashboardPanel).toBeVisible();
    await expect(this.page.getByRole('heading', { name: 'Dashboard' })).toBeVisible();
  }
}

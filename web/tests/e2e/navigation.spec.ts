import { expect, test } from '@playwright/test';
import { AppShellPage } from '../support/pages/app-shell.po';

test.describe('Angular shell acceptance and black-box flows', () => {
  test('renders the dashboard navigation and pages', async ({ page }) => {
    const shell = new AppShellPage(page);

    await shell.goto('/dashboard');
    await shell.expectShell();
    await expect(page.getByTestId('dashboard-panel')).toBeVisible();

    await shell.itemsLink.click();
    await expect(page).toHaveURL(/\/items$/);
    await expect(page.getByTestId('items-panel')).toBeVisible();
  });

  test('signs in and routes to the dashboard', async ({ page }) => {
    const shell = new AppShellPage(page);

    await shell.signIn('test@example.com', 'password123');
    await expect(page).toHaveURL(/\/dashboard$/);
    await expect(page.getByTestId('dashboard-panel')).toBeVisible();
  });
});

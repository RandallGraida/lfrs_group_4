import { expect, test } from '@playwright/test';
import { AppShellPage } from '../support/pages/app-shell.po';

test.describe('Smoke', () => {
  test('boots and shows the dashboard shell', async ({ page }) => {
    const shell = new AppShellPage(page);

    await shell.goto('/dashboard');
    await shell.expectShell();
    await expect(page.getByTestId('dashboard-panel')).toBeVisible();
  });
});

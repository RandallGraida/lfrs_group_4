import { expect, test } from '@playwright/test';
import { AppShellPage } from '../support/pages/app-shell.po';

test.describe('Performance', () => {
  test('loads the dashboard shell within a safe local budget', async ({ page }) => {
    const shell = new AppShellPage(page);
    const startedAt = Date.now();

    await shell.goto('/dashboard');
    await shell.expectShell();

    expect(Date.now() - startedAt).toBeLessThan(5000);
  });

  test('switches to items repeatedly without errors', async ({ page }) => {
    const shell = new AppShellPage(page);

    for (let index = 0; index < 5; index += 1) {
      await shell.goto('/dashboard');
      await shell.itemsLink.click();
      await expect(page.getByTestId('items-panel')).toBeVisible();
    }
  });
});

import { expect, test } from '@playwright/test';
import { AppShellPage } from '../support/pages/app-shell.po';

test.describe('Regression', () => {
  test('keeps dashboard and items navigation working after shell changes', async ({ page }) => {
    const shell = new AppShellPage(page);

    await shell.goto('/dashboard');
    await shell.expectShell();

    await shell.itemsLink.click();
    await expect(page).toHaveURL(/\/items$/);
    await expect(page.getByTestId('items-panel')).toBeVisible();

    await shell.dashboardLink.click();
    await expect(page).toHaveURL(/\/dashboard$/);
    await expect(page.getByTestId('dashboard-panel')).toBeVisible();
  });
});

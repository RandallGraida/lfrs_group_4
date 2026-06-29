import { expect, test } from '@playwright/test';
import { AppShellPage } from '../support/pages/app-shell.po';

test.describe('Load', () => {
  test('handles repeated shell navigation in one browser session', async ({ page }) => {
    const shell = new AppShellPage(page);

    for (let index = 0; index < 10; index += 1) {
      await shell.goto('/dashboard');
      await shell.itemsLink.click();
      await expect(page).toHaveURL(/\/items$/);
    }
  });
});

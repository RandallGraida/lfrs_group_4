import { expect, test } from '@playwright/test';
import { AppShellPage } from '../support/pages/app-shell.po';

test.describe('Stress', () => {
  test('keeps the shell stable under rapid route changes', async ({ page }) => {
    const shell = new AppShellPage(page);

    for (let index = 0; index < 8; index += 1) {
      await shell.goto(index % 2 === 0 ? '/dashboard' : '/items');
      await shell.expectShell();
    }

    await expect(page.getByTestId('items-panel')).toBeVisible();
  });
});

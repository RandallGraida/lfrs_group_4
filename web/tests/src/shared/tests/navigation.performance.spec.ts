import { test, expect } from '../fixtures/test.fixture';

test.describe('Performance', () => {
  test('loads the dashboard shell within a safe local budget', async ({ appShellPage }) => {
    const startedAt = Date.now();

    await appShellPage.goto('/dashboard');
    await appShellPage.expectShell();

    expect(Date.now() - startedAt).toBeLessThan(5000);
  });

  test('switches to items repeatedly without errors', async ({ appShellPage, itemsPage }) => {
    for (let index = 0; index < 5; index += 1) {
      await appShellPage.goto('/dashboard');
      await appShellPage.itemsLink.click();
      await expect(itemsPage.itemsPanel).toBeVisible();
    }
  });
});

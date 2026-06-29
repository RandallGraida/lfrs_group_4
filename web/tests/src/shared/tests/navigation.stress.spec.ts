import { test, expect } from '../fixtures/test.fixture';

test.describe('Stress', () => {
  test('keeps the shell stable under rapid route changes', async ({ appShellPage, itemsPage }) => {
    for (let index = 0; index < 8; index += 1) {
      await appShellPage.goto(index % 2 === 0 ? '/dashboard' : '/items');
      await appShellPage.expectShell();
    }

    await expect(itemsPage.itemsPanel).toBeVisible();
  });
});

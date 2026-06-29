import { test, expect } from '../fixtures/test.fixture';

test.describe('Load', () => {
  test('handles repeated shell navigation in one browser session', async ({ appShellPage }) => {
    for (let index = 0; index < 10; index += 1) {
      await appShellPage.goto('/dashboard');
      await appShellPage.itemsLink.click();
      await expect(appShellPage.page).toHaveURL(/\/items$/);
    }
  });
});

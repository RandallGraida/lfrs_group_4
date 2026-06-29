import { test, expect } from '../../shared/fixtures/test.fixture';
import { mockFailedLogin } from '../api/auth-api.mock';

test.describe('Security', () => {
  test('does not echo credentials or tokens in the failure state', async ({ page }) => {
    await mockFailedLogin(page);

    await page.goto('/login');
    await page.getByTestId('login-email').fill('security@example.com');
    await page.getByTestId('login-password').fill('top-secret');
    await page.getByTestId('login-submit').click();

    // Dispatch a dummy input event to safely trigger Zone.js change detection
    await page.waitForTimeout(500);
    await page.evaluate(() => {
      const input = document.querySelector('input[data-testid="login-email"]');
      if (input) {
        input.dispatchEvent(new Event('input', { bubbles: true }));
      }
    });

    await expect(page.getByText('Login failed. Check your credentials or API URL.')).toBeVisible();
    await expect(page.locator('body')).not.toContainText('top-secret');
    await expect(page.locator('body')).not.toContainText('test-token');
  });
});

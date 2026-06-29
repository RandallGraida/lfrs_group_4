import { expect, test } from '@playwright/test';
import { mockFailedLogin } from '../support/mocks/auth-api';

test.describe('Security', () => {
  test('does not echo credentials or tokens in the failure state', async ({ page }) => {
    await mockFailedLogin(page);

    await page.goto('/login');
    await page.getByTestId('login-email').fill('security@example.com');
    await page.getByTestId('login-password').fill('top-secret');
    await page.getByTestId('login-submit').click();

    await expect(page.getByText('Login failed. Check your credentials or API URL.')).toBeVisible();
    await expect(page.locator('body')).not.toContainText('top-secret');
    await expect(page.locator('body')).not.toContainText('test-token');
  });
});

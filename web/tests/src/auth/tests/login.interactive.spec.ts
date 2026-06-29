import { test, expect } from '../../shared/fixtures/test.fixture';
import { mockSuccessfulLogin } from '../api/auth-api.mock';

test.describe('Interactive', () => {
  test('supports a keyboard-first sign in flow', async ({ page, appShellPage }) => {
    await mockSuccessfulLogin(page, {
      email: 'interactive@example.com',
      password: 'keyboard-pass',
    });

    await page.goto('/login');
    await page.getByTestId('login-email').fill('interactive@example.com');
    await page.getByTestId('login-password').fill('keyboard-pass');
    await page.getByTestId('login-submit').click();

    await expect(page).toHaveURL(/\/dashboard$/);
    await appShellPage.expectShell('authenticated');
  });
});

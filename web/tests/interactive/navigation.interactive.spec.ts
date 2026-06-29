import { expect, test } from '@playwright/test';
import { AppShellPage } from '../support/pages/app-shell.po';
import { mockSuccessfulLogin } from '../support/mocks/auth-api';

test.describe('Interactive', () => {
  test('supports a keyboard-first sign in flow', async ({ page }) => {
    const shell = new AppShellPage(page);

    await mockSuccessfulLogin(page, {
      email: 'interactive@example.com',
      password: 'keyboard-pass',
    });

    await page.goto('/login');
    await page.getByTestId('login-email').fill('interactive@example.com');
    await page.getByTestId('login-password').fill('keyboard-pass');
    await page.getByTestId('login-submit').click();

    await expect(page).toHaveURL(/\/dashboard$/);
    await shell.expectShell('authenticated');
  });
});

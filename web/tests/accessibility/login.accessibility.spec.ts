import { expect, test } from '@playwright/test';
import { AppShellPage } from '../support/pages/app-shell.po';
import { mockSuccessfulLogin } from '../support/mocks/auth-api';

test.describe('Accessibility', () => {
  test('keeps the login form and shell accessible', async ({ page }) => {
    const shell = new AppShellPage(page);

    await shell.goto('/dashboard');
    await shell.expectShell();

    await page.goto('/login');
    await expect(page.getByRole('heading', { name: 'Sign in' })).toBeVisible();
    await expect(page.getByLabel('Email')).toBeVisible();
    await expect(page.getByLabel('Password')).toHaveAttribute('type', 'password');

    await mockSuccessfulLogin(page);
    await page.getByTestId('login-email').fill('a11y@example.com');
    await page.getByTestId('login-password').fill('password123');
    await page.getByTestId('login-submit').click();

    await expect(page.getByRole('heading', { name: 'Dashboard' })).toBeVisible();
  });
});

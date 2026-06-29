import { test, expect } from '../../shared/fixtures/test.fixture';
import { mockSuccessfulLogin } from '../api/auth-api.mock';

test.describe('Accessibility', () => {
  test('keeps the login form and shell accessible', async ({ page, appShellPage }) => {
    await appShellPage.goto('/dashboard');
    await appShellPage.expectShell();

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

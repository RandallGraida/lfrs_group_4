import { expect, test } from '@playwright/test';
import { AppShellPage } from '../support/pages/app-shell.po';

test.describe('Sanity', () => {
  test('renders the login flow and responds to basic keyboard navigation', async ({ page }) => {
    const shell = new AppShellPage(page);

    await page.goto('/login');
    await expect(page.getByRole('heading', { name: 'Sign in' })).toBeVisible();

    await page.keyboard.press('Tab');
    await expect(page.getByTestId('login-email')).toBeFocused();

    await page.keyboard.press('Tab');
    await expect(page.getByTestId('login-password')).toBeFocused();

    await shell.goto('/dashboard');
    await shell.expectShell();
  });
});

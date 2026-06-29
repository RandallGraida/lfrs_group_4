import { test, expect } from '../fixtures/test.fixture';

test.describe('Sanity', () => {
  test('renders the login flow and responds to basic keyboard navigation', async ({ page, appShellPage }) => {
    await page.goto('/');
    await expect(page).toHaveURL(/\/login$/);
    await expect(page.getByTestId('login-panel')).toBeVisible();

    await page.goto('/login');
    await expect(page.getByRole('heading', { name: 'Sign in' })).toBeVisible();

    await page.keyboard.press('Tab');
    await expect(page.getByTestId('login-email')).toBeFocused();

    await page.keyboard.press('Tab');
    await expect(page.getByTestId('login-password')).toBeFocused();

    await appShellPage.goto('/dashboard');
    await appShellPage.expectShell();
  });
});

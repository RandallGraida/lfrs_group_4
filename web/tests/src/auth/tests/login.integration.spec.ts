import { test, expect } from '../../shared/fixtures/test.fixture';

test.describe('Login integration', () => {
  test('posts the login payload and renders the dashboard', async ({ page }) => {
    let capturedPayload: Record<string, string> | null = null;

    await page.route('**/api/auth/login', async (route) => {
      capturedPayload = route.request().postDataJSON() as Record<string, string>;
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          user: {
            id: 'user-1',
            name: 'Integration User',
            email: 'integration@example.com',
          },
          accessToken: 'integration-token',
        }),
      });
    });

    await page.goto('/login');
    await page.getByTestId('login-email').fill('integration@example.com');
    await page.getByTestId('login-password').fill('integration-pass');
    await page.getByTestId('login-submit').click();

    await expect(page).toHaveURL(/\/dashboard$/);
    expect(capturedPayload).toEqual({
      email: 'integration@example.com',
      password: 'integration-pass',
    });
  });
});

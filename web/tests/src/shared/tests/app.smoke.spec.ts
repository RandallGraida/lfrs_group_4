import { test, expect } from '../fixtures/test.fixture';

test.describe('Smoke', () => {
  test('boots and shows the dashboard shell', async ({ appShellPage, dashboardPage }) => {
    await appShellPage.goto('/dashboard');
    await appShellPage.expectShell();
    await expect(dashboardPage.dashboardPanel).toBeVisible();
  });
});

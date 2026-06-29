import { expect, Page } from '@playwright/test';

export async function signInLive(page: Page, email: string, password: string): Promise<void> {
  const metricsLoaded = page.waitForResponse((response) =>
    response.url().includes('/api/items/dashboard-metrics') && response.ok(),
  );
  const trendsLoaded = page.waitForResponse((response) =>
    response.url().includes('/api/reports/trends') && response.ok(),
  );
  const recentItemsLoaded = page.waitForResponse((response) =>
    response.url().includes('/api/items?page=1&size=5') && response.ok(),
  );

  await page.goto('/login');
  await page.getByTestId('login-email').fill(email);
  await page.getByTestId('login-password').fill(password);
  await page.getByTestId('login-submit').click();

  await metricsLoaded;
  await trendsLoaded;
  await recentItemsLoaded;
  await expect(page).toHaveURL(/\/dashboard$/);
}

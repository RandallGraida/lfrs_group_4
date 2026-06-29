import { test, expect } from '../../shared/fixtures/test.fixture';
import { waitForBackendReady } from '../../shared/utils/backend';

test.setTimeout(180_000);

test.describe('LFRS full-stack journey @fullstack', () => {
  test('logs in, loads live backend data, and submits a report', async ({ page, request, appShellPage, itemsPage, dashboardPage }) => {
    const uniqueTitle = `Live E2E Report ${Date.now()}`;

    await waitForBackendReady(request);

    await page.goto('/login');
    await page.getByTestId('login-email').fill('randall.graida@gmail.com');
    await page.getByTestId('login-password').fill('randall123');

    const metricsLoaded = page.waitForResponse((response) =>
      response.url().includes('/api/items/dashboard-metrics') && response.ok(),
    );
    const trendsLoaded = page.waitForResponse((response) =>
      response.url().includes('/api/reports/trends') && response.ok(),
    );
    const recentItemsLoaded = page.waitForResponse((response) =>
      response.url().includes('/api/items?page=1&size=5') && response.ok(),
    );

    await page.getByTestId('login-submit').click();
    await metricsLoaded;
    await trendsLoaded;
    await recentItemsLoaded;

    await expect(page).toHaveURL(/\/dashboard$/);
    await dashboardPage.expectDashboardVisible();

    const itemsLoaded = page.waitForResponse((response) =>
      response.url().includes('/api/items?page=1&size=10') && response.ok(),
    );
    const categoriesLoaded = page.waitForResponse((response) =>
      response.url().includes('/api/categories') && response.ok(),
    );

    await appShellPage.itemsLink.click();
    await itemsLoaded;
    await categoriesLoaded;

    await expect(page).toHaveURL(/\/items$/);
    await expect(itemsPage.itemsPanel).toBeVisible();

    await itemsPage.reportButton.click();
    await expect(page.getByText('Report a New Item')).toBeVisible();

    await itemsPage.fillReportForm({
      title: uniqueTitle,
      location: 'Campus Library',
      categoryLabel: 'Electronics',
      description: 'Black backpack with a silver zipper and a blue keychain.'
    });

    const reportCreated = page.waitForResponse((response) =>
      response.url().includes('/api/items') && response.request().method() === 'POST' && response.ok(),
    );
    await itemsPage.submitReport();
    await reportCreated;

    await expect(page.getByText('Report registered successfully!')).toBeVisible();

    await appShellPage.dashboardLink.click();
    await expect(page).toHaveURL(/\/dashboard$/);
    await dashboardPage.expectDashboardVisible();

    await appShellPage.signOutButton.click();
    await expect(page).toHaveURL(/\/login$/);
    await expect(page.getByTestId('login-panel')).toBeVisible();
  });
});

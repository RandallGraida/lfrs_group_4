import { test, expect } from '../fixtures/test.fixture';

test.describe('Angular shell acceptance and black-box flows', () => {
  test('renders the dashboard navigation and pages', async ({ appShellPage, dashboardPage, itemsPage }) => {
    await appShellPage.goto('/dashboard');
    await appShellPage.expectShell();
    await expect(dashboardPage.dashboardPanel).toBeVisible();

    await appShellPage.itemsLink.click();
    await expect(itemsPage.page).toHaveURL(/\/items$/);
    await expect(itemsPage.itemsPanel).toBeVisible();
  });

  test('signs in and routes to the dashboard', async ({ loginPage }) => {
    await loginPage.signIn('test@example.com', 'password123');
    await expect(loginPage.page).toHaveURL(/\/dashboard$/);
    await expect(loginPage.page.getByTestId('dashboard-panel')).toBeVisible();
  });

  test('keeps dashboard and items navigation working after shell changes', async ({ appShellPage, itemsPage, dashboardPage }) => {
    await appShellPage.goto('/dashboard');
    await appShellPage.expectShell();

    await appShellPage.itemsLink.click();
    await expect(itemsPage.page).toHaveURL(/\/items$/);
    await expect(itemsPage.itemsPanel).toBeVisible();

    await appShellPage.dashboardLink.click();
    await expect(dashboardPage.page).toHaveURL(/\/dashboard$/);
    await expect(dashboardPage.dashboardPanel).toBeVisible();
  });
});

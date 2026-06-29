import { test, expect } from '../../shared/fixtures/test.fixture';
import { signInLive } from '../../auth/fixtures/auth.helper';
import { waitForBackendReady } from '../../shared/utils/backend';

test.setTimeout(180_000);

test.describe('LFRS dashboard smoke coverage @fullstack', () => {
  test('authenticates and lands on the live dashboard', async ({ page, request, dashboardPage }) => {
    await waitForBackendReady(request);
    await signInLive(page, 'john.doe@example.com', 'john123');

    await dashboardPage.expectDashboardVisible();
    await expect(page.getByRole('heading', { name: 'Recent Reports' })).toBeVisible();
  });
});

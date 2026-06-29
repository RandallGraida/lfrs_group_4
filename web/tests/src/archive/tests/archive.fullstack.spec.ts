import { test, expect } from '../../shared/fixtures/test.fixture';
import { signInLive } from '../../auth/fixtures/auth.helper';
import { waitForBackendReady } from '../../shared/utils/backend';

test.setTimeout(180_000);

test.describe('LFRS admin archive coverage @fullstack', () => {
  test('loads the admin archive through the live Angular route', async ({ page, request, archivePage }) => {
    await waitForBackendReady(request);
    await signInLive(page, 'randall.graida@gmail.com', 'randall123');

    const archiveLoaded = page.waitForResponse((response) =>
      response.url().includes('/api/archived-items?page=1&size=20') && response.ok(),
    );
    await page.getByTestId('nav-archive').click();
    await archiveLoaded;

    await expect(page).toHaveURL(/\/archive$/);
    await archivePage.expectArchiveVisible();
    await expect(page.getByText('No archived items found.')).toBeVisible();
    await expect(page.getByText('Page 1 of')).toBeVisible();
  });
});

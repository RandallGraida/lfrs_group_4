import { test, expect } from '../../shared/fixtures/test.fixture';
import { signInLive } from '../../auth/fixtures/auth.helper';
import { waitForBackendReady } from '../../shared/utils/backend';

test.setTimeout(180_000);

test.describe('LFRS full-stack profile coverage @fullstack', () => {
  test('updates the profile through the live Angular form and persists it in Spring', async ({ page, request, profilePage }) => {
    const email = 'john.doe@example.com';
    const updatedName = `John Doe ${Date.now()}`;
    const updatedStudentNo = `2023-${Date.now().toString().slice(-5)}`;
    const updatedProgram = 'BSIT';
    const updatedSection = '4B';

    await waitForBackendReady(request);
    await signInLive(page, email, 'john123');

    await page.getByTestId('nav-profile').click();
    await expect(page).toHaveURL(/\/profile$/);
    await expect(page.getByRole('heading', { name: 'Profile' })).toBeVisible();

    await profilePage.fillProfile({
      fullName: updatedName,
      studentNo: updatedStudentNo,
      program: updatedProgram,
      section: updatedSection
    });

    const profileSaved = page.waitForResponse((response) =>
      response.url().includes('/api/users/profile') && response.request().method() === 'PUT' && response.ok(),
    );
    await profilePage.saveProfile();
    await profileSaved;

    const storedProfile = await request.get(`http://127.0.0.1:8080/api/users/by-email?email=${encodeURIComponent(email)}`);
    expect(storedProfile.ok()).toBe(true);
    const storedBody = await storedProfile.json();
    expect(storedBody.name).toBe(updatedName);
    expect(storedBody.studentNo).toBe(updatedStudentNo);
    expect(storedBody.program).toBe(updatedProgram);
    expect(storedBody.section).toBe(updatedSection);
  });
});

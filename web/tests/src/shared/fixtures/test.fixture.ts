import { test as base } from '@playwright/test';
import { AppShellPage } from '../pages/app-shell.page';
import { LoginPage } from '../../auth/pages/login.page';
import { DashboardPage } from '../../dashboard/pages/dashboard.page';
import { ItemsPage } from '../../items/pages/items.page';
import { ProfilePage } from '../../profile/pages/profile.page';
import { ArchivePage } from '../../archive/pages/archive.page';

type TestFixtures = {
  appShellPage: AppShellPage;
  loginPage: LoginPage;
  dashboardPage: DashboardPage;
  itemsPage: ItemsPage;
  profilePage: ProfilePage;
  archivePage: ArchivePage;
};

export const test = base.extend<TestFixtures>({
  appShellPage: async ({ page }, use) => {
    await use(new AppShellPage(page));
  },
  loginPage: async ({ page }, use) => {
    await use(new LoginPage(page));
  },
  dashboardPage: async ({ page }, use) => {
    await use(new DashboardPage(page));
  },
  itemsPage: async ({ page }, use) => {
    await use(new ItemsPage(page));
  },
  profilePage: async ({ page }, use) => {
    await use(new ProfilePage(page));
  },
  archivePage: async ({ page }, use) => {
    await use(new ArchivePage(page));
  },
});

export { expect } from '@playwright/test';

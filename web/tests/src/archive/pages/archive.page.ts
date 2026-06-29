import { Page, Locator, expect } from '@playwright/test';

export class ArchivePage {
  readonly page: Page;

  constructor(page: Page) {
    this.page = page;
  }

  async goto() {
    await this.page.goto('/archive');
  }

  async expectArchiveVisible() {
    await expect(this.page.getByRole('heading', { name: 'Archived items' })).toBeVisible();
  }
}

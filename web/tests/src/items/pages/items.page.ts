import { Page, Locator, expect } from '@playwright/test';

export class ItemsPage {
  readonly page: Page;
  readonly itemsPanel: Locator;
  readonly reportButton: Locator;
  readonly titleInput: Locator;
  readonly locationInput: Locator;
  readonly categorySelect: Locator;
  readonly descriptionInput: Locator;
  readonly submitButton: Locator;

  constructor(page: Page) {
    this.page = page;
    this.itemsPanel = page.getByTestId('items-panel');
    this.reportButton = page.getByRole('button', { name: 'Report a New Item' });
    this.titleInput = page.getByLabel('Item Title *');
    this.locationInput = page.getByLabel('Location Found/Lost *');
    this.categorySelect = page.getByLabel('Category *');
    this.descriptionInput = page.getByLabel('Detailed Description *');
    this.submitButton = page.getByRole('button', { name: 'Submit Lost Report' });
  }

  async goto() {
    await this.page.goto('/items');
  }

  async fillReportForm(data: {
    title: string;
    location: string;
    categoryLabel: string;
    description: string;
  }) {
    await this.titleInput.fill(data.title);
    await this.locationInput.fill(data.location);
    await this.categorySelect.selectOption({ label: data.categoryLabel });
    await this.descriptionInput.fill(data.description);
  }

  async submitReport() {
    await this.submitButton.click();
  }
}

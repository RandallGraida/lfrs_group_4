import { Page, Locator, expect } from '@playwright/test';

export class ProfilePage {
  readonly page: Page;
  readonly fullNameInput: Locator;
  readonly studentNoInput: Locator;
  readonly programInput: Locator;
  readonly sectionInput: Locator;
  readonly saveButton: Locator;

  constructor(page: Page) {
    this.page = page;
    this.fullNameInput = page.getByLabel('Full name');
    this.studentNoInput = page.getByLabel('Student number');
    this.programInput = page.getByLabel('Program');
    this.sectionInput = page.getByLabel('Section');
    this.saveButton = page.getByRole('button', { name: 'Save profile' });
  }

  async goto() {
    await this.page.goto('/profile');
  }

  async fillProfile(data: {
    fullName: string;
    studentNo: string;
    program: string;
    section: string;
  }) {
    await this.fullNameInput.fill(data.fullName);
    await this.studentNoInput.fill(data.studentNo);
    await this.programInput.fill(data.program);
    await this.sectionInput.fill(data.section);
  }

  async saveProfile() {
    await this.saveButton.click();
  }
}

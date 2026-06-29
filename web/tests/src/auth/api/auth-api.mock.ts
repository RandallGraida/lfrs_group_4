import { Page } from '@playwright/test';

type LoginOptions = {
  email?: string;
  password?: string;
  userName?: string;
  accessToken?: string;
  status?: number;
};

export async function mockSuccessfulLogin(page: Page, options: LoginOptions = {}) {
  const email = options.email ?? 'test@example.com';
  const password = options.password ?? 'password123';
  const userName = options.userName ?? 'Test User';
  const accessToken = options.accessToken ?? 'test-token';

  await page.route('**/api/auth/login', async (route) => {
    if (route.request().method() === 'OPTIONS') {
      await route.fulfill({
        status: 200,
        headers: {
          'Access-Control-Allow-Origin': '*',
          'Access-Control-Allow-Methods': 'POST, GET, OPTIONS',
          'Access-Control-Allow-Headers': 'Content-Type, Authorization',
        },
      });
      return;
    }

    await route.fulfill({
      status: options.status ?? 200,
      contentType: 'application/json',
      headers: {
        'Access-Control-Allow-Origin': '*',
      },
      body: JSON.stringify({
        user: {
          id: 'user-1',
          name: userName,
          email,
          password,
          role: 'Standard User',
        },
        accessToken,
      }),
    });
  });
}

export async function mockFailedLogin(page: Page, status = 401) {
  await page.route('**/api/auth/login', async (route) => {
    if (route.request().method() === 'OPTIONS') {
      await route.fulfill({
        status: 200,
        headers: {
          'Access-Control-Allow-Origin': '*',
          'Access-Control-Allow-Methods': 'POST, GET, OPTIONS',
          'Access-Control-Allow-Headers': 'Content-Type, Authorization',
        },
      });
      return;
    }

    await route.fulfill({
      status,
      contentType: 'application/json',
      headers: {
        'Access-Control-Allow-Origin': '*',
      },
      body: JSON.stringify({
        message: 'Invalid credentials',
      }),
    });
  });
}

import { expect, APIRequestContext } from '@playwright/test';

export async function waitForBackendReady(request: APIRequestContext): Promise<void> {
  await expect.poll(async () => {
    try {
      const response = await request.get('http://127.0.0.1:8080/api/categories');
      return response.ok();
    } catch {
      return false;
    }
  }, { timeout: 120_000 }).toBe(true);
}

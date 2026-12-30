import { expect } from '@playwright/test';
import { createBdd, test as base } from 'playwright-bdd';
import { ShopApi } from '../support/shopApi';

export const test = base.extend<{ shopApi: ShopApi }>({
  // "auto" installs the stubs for every scenario, even if no step asks for them.
  shopApi: [
    async ({ page }, provide) => {
      const shopApi = new ShopApi();
      await shopApi.install(page);
      await provide(shopApi);
      expect(shopApi.unexpectedRequests, 'API calls without a stub').toEqual([]);
    },
    { auto: true },
  ],
});

export const { Given, When, Then } = createBdd(test);

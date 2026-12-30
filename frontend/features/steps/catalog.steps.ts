import { expect } from '@playwright/test';
import type { DataTable } from 'playwright-bdd';
import { Given, Then, When } from './fixtures';

Given('the shop sells:', ({ shopApi }, table: DataTable) => {
  shopApi.items = table.hashes().map((row, index) => ({
    id: `00000000-0000-4000-8000-${String(index + 1).padStart(12, '0')}`,
    name: row['product'],
    quantity: Number(row['in stock']),
    description: row['description'],
  }));
});

When('a visitor follows a link to the {string}', async ({ page, shopApi }, name: string) => {
  await page.goto(`/items/${shopApi.itemNamed(name).id}`);
});

When('she opens the collection', async ({ page }) => {
  await page.goto('/items');
});

When('she is browsing the collection', async ({ page }) => {
  await page.goto('/items');
  await expect(page.getByRole('main').getByRole('heading', { level: 3 }).first()).toBeVisible();
});

// Navigates inside the app (no page load), like a real shopper with an open tab.
When('she views the details of the {string}', async ({ page }, name: string) => {
  await page.getByRole('searchbox', { name: 'Search products' }).fill(name);
  await expect(page.getByRole('main').getByRole('heading', { level: 3 })).toHaveText([name]);
  await page.getByRole('button', { name: 'View Details' }).click();
});

When('she searches for {string}', async ({ page }, query: string) => {
  await page.getByRole('searchbox', { name: 'Search products' }).fill(query);
});

When('she shows only products in stock', async ({ page }) => {
  await page.getByRole('button', { name: 'In stock only' }).click();
});

Then('she sees exactly these products:', async ({ page }, table: DataTable) => {
  await expect(page.getByRole('main').getByRole('heading', { level: 3 })).toHaveText(table.raw().flat());
});

Then('she sees the details of the {string}', async ({ page, shopApi }, name: string) => {
  const item = shopApi.itemNamed(name);
  await expect(page.getByRole('heading', { level: 1, name: item.name })).toBeVisible();
  await expect(page.getByText(item.description)).toBeVisible();
  await expect(page.getByText(`In Stock (${item.quantity} available)`)).toBeVisible();
});

import { expect, type Page } from '@playwright/test';
import { Given, Then, When } from './fixtures';

const MARIA = { username: 'maria', password: 'maria-secret' };

async function signIn(page: Page, username: string, password: string) {
  await page.getByLabel('Username').fill(username);
  await page.getByLabel('Password', { exact: true }).fill(password);
  await page.getByRole('button', { name: 'Sign in' }).click();
}

Given('Maria has an account', ({ shopApi }) => {
  shopApi.addAccount(MARIA.username, MARIA.password);
});

Given('Maria is signed in', async ({ page, shopApi }) => {
  const account = shopApi.addAccount(MARIA.username, MARIA.password);
  const session = { token: shopApi.issueToken(account), userId: account.userId, username: account.username };
  // Seeds the stored session, so catalog scenarios do not repeat the sign-in journey.
  // The init script runs on every page load. Seed only the first one,
  // otherwise a reload would restore a session the app has just cleared.
  await page.addInitScript((value) => {
    if (!sessionStorage.getItem('bdd_session_seeded')) {
      sessionStorage.setItem('bdd_session_seeded', 'true');
      localStorage.setItem('onlineshop_auth', JSON.stringify(value));
    }
  }, session);
});

Given('a visitor is on the sign-in page', async ({ page }) => {
  await page.goto('/login');
});

Given('a visitor is on the create-account page', async ({ page }) => {
  await page.goto('/register');
});

When('her session expires', ({ shopApi }) => {
  shopApi.expireSessions();
});

When('Maria signs in', async ({ page }) => {
  await signIn(page, MARIA.username, MARIA.password);
});

When('they sign in as {string} with the password {string}', async ({ page }, username: string, password: string) => {
  await signIn(page, username, password);
});

When('they create the account {string} with the password {string}', async ({ page }, username: string, password: string) => {
  await page.getByLabel('Username').fill(username);
  await page.getByLabel('Password', { exact: true }).fill(password);
  await page.getByLabel('Confirm password').fill(password);
  await page.getByRole('button', { name: 'Create account' }).click();
});

Then('they are asked to sign in', async ({ page }) => {
  await expect(page.getByRole('heading', { name: 'Welcome back.' })).toBeVisible();
});

Then('they are still asked to sign in', async ({ page }) => {
  await expect(page.getByRole('heading', { name: 'Welcome back.' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Sign out' })).toBeHidden();
});

// Notifications (toasts) are exposed to assistive technology as status messages.
Then('they are told {string}', async ({ page }, message: string) => {
  await expect(page.getByRole('status').filter({ hasText: message })).toBeVisible();
});

Then('the shop greets {string}', async ({ page }, username: string) => {
  await expect(page.getByRole('navigation', { name: 'Primary' })).toContainText(`Welcome, ${username}`);
});

import { defineConfig, devices } from '@playwright/test';
import { defineBddConfig } from 'playwright-bdd';
import { API_URL } from './features/support/shopApi';

// bddgen turns the .feature files into Playwright specs inside .features-gen/.
const testDir = defineBddConfig({
  features: 'features/*.feature',
  steps: 'features/steps/*.ts',
});

// A dedicated port, so tests never reuse a dev server that points at a real backend.
// Set BDD_PORT to run several worktrees at the same time.
const port = Number(process.env.BDD_PORT ?? 4317);
const appUrl = `http://127.0.0.1:${port}`;

export default defineConfig({
  testDir,
  fullyParallel: true,
  forbidOnly: !!process.env.CI,
  reporter: [['list'], ['html', { open: 'never' }]],
  use: {
    baseURL: appUrl,
    trace: 'retain-on-failure',
  },
  projects: [{ name: 'chromium', use: { ...devices['Desktop Chrome'] } }],
  webServer: {
    command: `npm run dev -- --host 127.0.0.1 --port ${port} --strictPort`,
    url: appUrl,
    reuseExistingServer: false,
    env: { VITE_API_URL: API_URL },
  },
});

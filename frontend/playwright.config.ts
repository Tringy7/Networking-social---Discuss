import { defineConfig, devices } from '@playwright/test';

export default defineConfig({
  testDir: './tests/e2e',
  outputDir: './test-results/playwright-artifacts',
  fullyParallel: false,
  workers: 1,
  retries: 0,
  timeout: 45_000,
  reporter: process.argv.includes('--list')
    ? [['list']]
    : [['list'], ['html', { open: 'never' }], ['json', { outputFile: 'test-results/playwright.json' }]],
  use: { baseURL: 'http://localhost:5173', trace: 'retain-on-failure', screenshot: 'only-on-failure' },
  projects: [{ name: 'chromium', use: { ...devices['Desktop Chrome'] } }],
  webServer: [
    {
      command: 'mvn -B test-compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=com.discuss.discuss.support.BrowserTestApplication -Dexec.classpathScope=test',
      cwd: '../backend',
      // Use a protected API route: 401 confirms the backend is serving requests.
      url: 'http://localhost:18080/notifications',
      timeout: 300_000,
      reuseExistingServer: false,
      stdout: 'pipe',
      stderr: 'pipe',
    },
    {
      command: 'npm run dev -- --host localhost --port 5173 --strictPort',
      url: 'http://localhost:5173',
      env: { VITE_API_URL: 'http://localhost:18080' },
      reuseExistingServer: false,
    },
  ],
});

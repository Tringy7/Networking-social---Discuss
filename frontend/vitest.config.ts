import { defineConfig } from 'vitest/config';
import react from '@vitejs/plugin-react';
import { fileURLToPath } from 'node:url';

export default defineConfig({
  plugins: [react()],
  resolve: { alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) } },
  define: { 'import.meta.env.VITE_API_URL': JSON.stringify('http://localhost:8080') },
  test: {
    environment: 'jsdom',
    setupFiles: ['./tests/support/setup.ts'],
    include: ['tests/unit/**/*.test.{ts,tsx,mjs}', 'tests/integration/**/*.test.{ts,tsx,mjs}'],
    restoreMocks: true,
    reporters: ['default', 'junit', 'json'],
    outputFile: { junit: 'test-results/vitest.xml', json: 'test-results/vitest.json' },
    coverage: {
      provider: 'istanbul',
      include: ['src/**/*.{js,jsx,ts,tsx}'],
      reporter: ['text-summary', 'html', 'json-summary', 'lcov'],
    },
  },
});

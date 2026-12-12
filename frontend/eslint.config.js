import js from '@eslint/js'
import globals from 'globals'
import reactHooks from 'eslint-plugin-react-hooks'
import reactRefresh from 'eslint-plugin-react-refresh'
import { defineConfig, globalIgnores } from 'eslint/config'

export default defineConfig([
  globalIgnores(['dist', 'coverage', 'test-results', 'playwright-report']),
  {
    files: ['**/*.{js,jsx}'],
    extends: [
      js.configs.recommended,
      reactHooks.configs.flat.recommended,
      reactRefresh.configs.vite,
    ],
    rules: {
      'react-refresh/only-export-components': ['error', {
        allowExportNames: ['adminNumber', 'adminDate', 'statusLabels', 'roleLabels', 'adminRoutes', 'useAdminData'],
      }],
    },
    languageOptions: {
      globals: globals.browser,
      parserOptions: { ecmaFeatures: { jsx: true } },
    },
  },
  {
    files: ['src/routes/adminRoutes.jsx'],
    rules: {
      // This module is a route registry containing React.lazy components, not an HMR component module.
      'react-refresh/only-export-components': 'off',
    },
  },
])

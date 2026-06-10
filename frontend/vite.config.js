import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/accounts': 'http://localhost:8080',
      '/transactions': 'http://localhost:8080',
      '/transaction': 'http://localhost:8080',
      '/loans': 'http://localhost:8080',
      '/dashboard': 'http://localhost:8080',
      '/credit-assessments': 'http://localhost:8080',
      '/operation-logs': 'http://localhost:8080',
      '/login': 'http://localhost:8080'
    }
  }
})

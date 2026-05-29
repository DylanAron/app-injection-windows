import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],

  server: {
    host: '0.0.0.0',
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: path => path.replace(/^\/api/, '/api'),
        // Disable timeout for large file uploads
        timeout: 0,
        proxyTimeout: 0,
        // Increase buffer size
        bufferSize: 1024 * 1024 * 10, // 10MB buffer
      },
    },
    // Increase server timeout
    hmr: {
      timeout: 600000, // 10 minutes
    },
  },

  // Increase build memory limit
  build: {
    chunkSizeWarningLimit: 2000,
  },
})

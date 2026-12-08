import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// An empty BACKEND_API_URL counts as unset, so this is deliberately not `??`.
const backendApiUrl = process.env.BACKEND_API_URL;

export default defineConfig({
  plugins: [react()],
  publicDir: 'public',
  build: {
    outDir: 'dist',
    emptyOutDir: true,
    sourcemap: true,
  },
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: backendApiUrl !== undefined && backendApiUrl !== '' ? backendApiUrl : 'http://localhost:8081',
        changeOrigin: true
      }
    }
  }
});

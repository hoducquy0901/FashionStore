import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: { port: 5173, proxy: Object.fromEntries(['/api', '/uploads', '/images', '/payment/vnpay', '/admin', '/css', '/js'].map((path) => [path, 'http://localhost:8081'])) },
  build: { outDir: 'dist' },
});

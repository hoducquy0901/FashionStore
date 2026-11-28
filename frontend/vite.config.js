import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import { fileURLToPath, URL } from 'node:url';

const backend = process.env.BACKEND_URL || 'http://localhost:8080';
const backendProxy = {
  target: backend,
  changeOrigin: true,
  configure(proxy) {
    proxy.on('proxyRes', (proxyResponse) => {
      const location = proxyResponse.headers.location;
      if (!location) return;
      try {
        const redirect = new URL(location, backend);
        if (redirect.origin === new URL(backend).origin) {
          proxyResponse.headers.location = `${redirect.pathname}${redirect.search}${redirect.hash}`;
        }
      } catch {
        // Leave non-URL Location headers unchanged.
      }
    });
  },
};

export default defineConfig(({ command }) => ({
  plugins: [vue()],
  base: command === 'serve' ? '/' : '/vue/',
  server: {
    proxy: {
      '/api': backendProxy,
      '/cart': backendProxy,
      '/checkout': backendProxy,
      '/login': backendProxy,
      '/logout': backendProxy,
      '/register': backendProxy,
      '/orders': backendProxy,
      '/product': backendProxy,
      '/payment': backendProxy,
      '/admin': backendProxy,
      '/vue': backendProxy,
      '/css': backendProxy,
      '/js': backendProxy,
      '/images': backendProxy,
      '/uploads': backendProxy,
    },
  },
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  build: {
    outDir: 'dist',
    emptyOutDir: true,
    cssCodeSplit: false,
    rollupOptions: {
      output: {
        entryFileNames: 'app.js',
        chunkFileNames: 'chunks/[name].js',
        assetFileNames: (asset) => asset.name?.endsWith('.css') ? 'app.css' : 'assets/[name][extname]',
      },
    },
  },
}));

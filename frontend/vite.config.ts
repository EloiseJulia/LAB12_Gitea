import { defineConfig } from 'vitest/config';
import react from '@vitejs/plugin-react';

// Proxy /api to backend (default http://localhost:8080)
export default defineConfig({
    plugins: [react() as any],
    server: {
        proxy: {
            '/api': {
                target: ((import.meta as any).env?.VITE_API_BASE as string) || 'http://localhost:8080',
                changeOrigin: true
            }
        }
    },
    test: {
        globals: true,
        environment: 'jsdom',
        setupFiles: './src/test/setup.ts'
    }
});

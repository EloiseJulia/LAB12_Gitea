import { defineConfig } from 'vitest/config';
import { loadEnv } from 'vite';
import react from '@vitejs/plugin-react';

// Proxy /api to backend (default http://localhost:8080)
export default defineConfig(({ mode }) => {
    const env = loadEnv(mode, process.cwd(), '');
    const apiBase = env.VITE_API_BASE || 'http://localhost:8080';

    return {
        plugins: [react() as any],
        server: {
            proxy: {
                '/api': {
                    target: apiBase,
                    changeOrigin: true
                }
            }
        },
        test: {
            globals: true,
            environment: 'jsdom',
            setupFiles: './src/test/setup.ts'
        }
    };
});

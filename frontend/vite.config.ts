import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Proxy /api to backend (default http://localhost:8080)
export default defineConfig({
    plugins: [react()],
    server: {
        proxy: {
            '/api': {
                target: process.env.VITE_API_BASE || 'http://localhost:8080',
                changeOrigin: true
            }
        }
    }
});

import '@testing-library/jest-dom/vitest';
import { beforeEach, vi } from 'vitest';

// Provide a simple in-memory localStorage for environments where it's missing.
const memoryStorage = () => {
    const store = new Map<string, string>();
    return {
        getItem: (key: string) => (store.has(key) ? store.get(key)! : null),
        setItem: (key: string, value: string) => store.set(key, value),
        removeItem: (key: string) => store.delete(key),
        clear: () => store.clear()
    };
};

if (typeof localStorage === 'undefined' || typeof localStorage.clear !== 'function') {
    Object.defineProperty(globalThis, 'localStorage', {
        value: memoryStorage(),
        writable: true
    });
}

// Clean up per-test to avoid cross-test leakage.
beforeEach(() => {
    localStorage.clear();
    vi.restoreAllMocks();
});

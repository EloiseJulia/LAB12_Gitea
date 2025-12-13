const API_BASE = (import.meta as any).env?.VITE_API_BASE || '';

export function getToken(): string | null {
    return localStorage.getItem('auth_token');
}

export function setToken(token: string) {
    localStorage.setItem('auth_token', token);
}

export function clearToken() {
    localStorage.removeItem('auth_token');
}

async function request<T>(path: string, options: RequestInit = {}, allowRetry = true): Promise<T> {
    const headers = new Headers(options.headers);
    headers.set('Content-Type', 'application/json');
    const token = getToken();
    if (token) {
        headers.set('Authorization', `Bearer ${token}`);
    }

    const resp = await fetch(`${API_BASE}${path}`, { ...options, headers });

    // If we sent a stale/invalid token, clear it and retry once without auth so public endpoints still load.
    if (resp.status === 401 && token && allowRetry) {
        clearToken();
        return request<T>(path, options, false);
    }

    if (!resp.ok) {
        const text = await resp.text();
        throw new Error(text || resp.statusText);
    }
    return resp.json();
}

export async function login(username: string, password: string) {
    const body = JSON.stringify({ username, password });
    const res = await request<{ token: string; expiresInSeconds: number }>(
        '/api/auth/token',
        { method: 'POST', body }
    );
    setToken(res.token);
    return res;
}

export async function fetchMovies() {
    return request('/api/movies');
}

export async function fetchMovie(id: number) {
    return request(`/api/movies/${id}`);
}

export async function fetchRatingsByMovie(movieId: number) {
    return request(`/api/ratings/movie/${movieId}`);
}

export async function addRating(payload: {
    movieId: number;
    userName: string;
    stars: number;
    comment?: string;
}) {
    return request('/api/ratings', {
        method: 'POST',
        body: JSON.stringify(payload)
    });
}

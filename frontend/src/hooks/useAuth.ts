import { useEffect, useState } from 'react';
import { clearToken, getToken, login } from '../api/client';

export function useAuth() {
    const [token, setTokenState] = useState<string | null>(getToken());
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        setTokenState(getToken());
    }, []);

    const signIn = async (username: string, password: string) => {
        setLoading(true);
        setError(null);
        try {
            const res = await login(username, password);
            setTokenState(res.token);
        } catch (e: any) {
            setError(e.message || 'Login failed');
            throw e;
        } finally {
            setLoading(false);
        }
    };

    const signOut = () => {
        clearToken();
        setTokenState(null);
    };

    return { token, loading, error, signIn, signOut };
}

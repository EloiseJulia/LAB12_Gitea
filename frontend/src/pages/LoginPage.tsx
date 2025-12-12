import { FormEvent, useState } from 'react';

type Props = {
    onLogin: (u: string, p: string) => Promise<void>;
    loading: boolean;
    error: string | null;
};

export default function LoginPage({ onLogin, loading, error }: Props) {
    const [username, setUsername] = useState('user');
    const [password, setPassword] = useState('password');
    const [message, setMessage] = useState<string | null>(null);

    const handleSubmit = async (e: FormEvent) => {
        e.preventDefault();
        setMessage(null);
        try {
            await onLogin(username, password);
            setMessage('Signed in. Token saved.');
        } catch (err: any) {
            setMessage(err?.message || 'Sign in failed');
        }
    };

    return (
        <div className="card">
            <h2>Sign In to Get Token</h2>
            <form onSubmit={handleSubmit} className="stack">
                <label className="field">
                    <span>Username</span>
                    <input value={username} onChange={(e) => setUsername(e.target.value)} />
                </label>
                <label className="field">
                    <span>Password</span>
                    <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
                </label>
                <button type="submit" disabled={loading}>
                    {loading ? 'Signing in...' : 'Sign In'}
                </button>
            </form>
            {message && <p className="hint">{message}</p>}
            {error && <p className="error">{error}</p>}
            <p className="hint">Default accounts: user/password or admin/admin</p>
        </div>
    );
}

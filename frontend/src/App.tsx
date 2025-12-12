import { Route, Routes, useNavigate } from 'react-router-dom';
import MoviesPage from './pages/MoviesPage';
import LoginPage from './pages/LoginPage';
import MovieDetailPage from './pages/MovieDetailPage';
import { clearToken, getToken } from './api/client';
import { useAuth } from './hooks/useAuth';

export default function App() {
    const navigate = useNavigate();
    const { token, loading, error, signIn, signOut } = useAuth();

    const handleLogout = () => {
        signOut();
        clearToken();
        navigate('/');
    };

    return (
        <div className="layout">
            <header className="app-bar">
                <div className="brand" onClick={() => navigate('/')}>🎬 Movies</div>
                <div className="spacer" />
                {token || getToken() ? (
                    <button className="button" onClick={handleLogout}>Logout</button>
                ) : (
                    <button className="button ghost" onClick={() => navigate('/login')}>Login</button>
                )}
            </header>
            <main className="container">
                <Routes>
                    <Route path="/" element={<MoviesPage />} />
                    <Route path="/login" element={<LoginPage onLogin={signIn} loading={loading} error={error} />} />
                    <Route path="/movies/:id" element={<MovieDetailPage />} />
                </Routes>
            </main>
        </div>
    );
}

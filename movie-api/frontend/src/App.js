import React, { useState } from 'react';
import { BrowserRouter as Router, Route, Routes, Navigate, useNavigate } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';
import Login from './components/Login';
import MovieList from './components/MovieList';
import Movie from './components/Movie';
import './App.css';

// Custom Header component for navigation and logout
const Header = ({ token, setToken }) => {
    const navigate = useNavigate();

    const handleLogout = () => {
        localStorage.removeItem('token');
        localStorage.removeItem('username');
        setToken(null);
        navigate('/login'); // Redirect to login after logout
    };

    return (
        <header className="app-header">
            <div className="header-content">
                {token && (
                    <button onClick={() => navigate(-1)} className="back-button">
                        &larr; Back
                    </button>
                )}
                <h1 className="app-title">Movie Ratings</h1>
                {token && (
                    <button onClick={handleLogout} className="logout-button">
                        Logout
                    </button>
                )}
            </div>
        </header>
    );
};

function App() {
    const [token, setToken] = useState(localStorage.getItem('token'));

    return (
        <Router>
            <div className="App">
                <Toaster position="top-right" reverseOrder={false} />
                <Header token={token} setToken={setToken} />
                <main className="app-main">
                    <Routes>
                        <Route path="/login" element={!token ? <Login setToken={setToken} /> : <Navigate to="/" />} />
                        <Route path="/movie/:id" element={token ? <Movie /> : <Navigate to="/login" />} />
                        <Route path="/" element={token ? <MovieList /> : <Navigate to="/login" />} />
                    </Routes>
                </main>
            </div>
        </Router>
    );
}

export default App;
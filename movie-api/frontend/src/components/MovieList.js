import React, { useState, useEffect } from 'react';
import { getMovies } from '../services/api';
import MovieCard from './MovieCard';
import Spinner from './Spinner'; // Import the Spinner component

const MovieList = () => {
    const [movies, setMovies] = useState([]);
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(true); // Add loading state

    useEffect(() => {
        const fetchMovies = async () => {
            try {
                const response = await getMovies();
                setMovies(response.data);
            } catch (err) {
                setError('Failed to fetch movies. Are you logged in?');
            } finally {
                setLoading(false); // Set loading to false after fetch
            }
        };
        fetchMovies();
    }, []);

    if (loading) {
        return <Spinner />; // Show spinner while loading
    }

    if (error) {
        return <p className="error">{error}</p>;
    }

    return (
        <div className="movie-list">
            <h2>Movies</h2>
            <div className="movie-list-grid"> {/* Use a grid for movie cards */}
                {movies.map((movie) => (
                    <MovieCard key={movie.id} movie={movie} />
                ))}
            </div>
        </div>
    );
};

export default MovieList;

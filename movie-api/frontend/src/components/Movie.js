import React, { useState, useEffect, useCallback } from 'react';
import { useParams, Link } from 'react-router-dom';
import { getMovie, getRatingsForMovie } from '../services/api';
import AddRatingForm from './AddRatingForm';
import StarRating from './StarRating'; // Import StarRating component
import Spinner from './Spinner'; // Import Spinner component

const Movie = () => {
    const { id } = useParams();
    const [movie, setMovie] = useState(null);
    const [ratings, setRatings] = useState([]);
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(true); // Add loading state

    const fetchMovieData = useCallback(async () => {
        try {
            const movieResponse = await getMovie(id);
            setMovie(movieResponse.data);
            const ratingsResponse = await getRatingsForMovie(id);
            setRatings(ratingsResponse.data);
        } catch (err) {
            setError('Failed to fetch movie details.');
        } finally {
            setLoading(false); // Set loading to false after fetch
        }
    }, [id]);

    useEffect(() => {
        fetchMovieData();
    }, [fetchMovieData]);

    const handleRatingAdded = () => {
        // Refetch all data to show the new rating and updated average
        fetchMovieData();
    };

    if (loading) {
        return <Spinner />; // Show spinner while loading
    }

    if (error) {
        return <p className="error">{error}</p>;
    }

    if (!movie) {
        return <p>Movie not found.</p>; // Handle case where movie is null after loading
    }

    return (
        <div className="movie-detail">
            <div className="movie-detail-header">
                <img src={movie.imageUrl} alt={movie.title} className="detail-poster" />
                <div className="movie-detail-info">
                    <h2>{movie.title}</h2>
                    <p><strong>Director:</strong> {movie.director}</p>
                    <p><strong>Release Year:</strong> {movie.releaseYear}</p>
                    <p><strong>Genre:</strong> {movie.genre}</p>
                    <div className="average-rating-display">
                        <strong>Average Rating:</strong>
                        <StarRating rating={movie.averageRating} editable={false} />
                        <span>{movie.averageRating ? movie.averageRating.toFixed(1) : 'N/A'} ({movie.totalRatings} ratings)</span>
                    </div>
                </div>
            </div>

            <hr />

            <AddRatingForm movieId={id} onRatingAdded={handleRatingAdded} />

            <hr />

            <div className="ratings-section">
                <h3>Ratings</h3>
                {ratings.length > 0 ? (
                    <ul>
                        {ratings.map((rating) => (
                            <li key={rating.id}>
                                <p><strong>{rating.userName}</strong></p>
                                <StarRating rating={rating.stars} editable={false} />
                                <p>{rating.comment}</p>
                            </li>
                        ))}
                    </ul>
                ) : (
                    <p>No ratings yet.</p>
                )}
            </div>
        </div>
    );
};

export default Movie;

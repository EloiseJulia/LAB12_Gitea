import React from 'react';
import { Link } from 'react-router-dom';
import StarRating from './StarRating';

const MovieCard = ({ movie }) => {
  return (
    <div className="movie-card">
      <Link to={`/movie/${movie.id}`}>
        <img src={movie.imageUrl} alt={movie.title} className="movie-poster" />
        <div className="movie-info">
          <h3>{movie.title}</h3>
          <p className="movie-year">{movie.releaseYear}</p>
          <div className="movie-rating-summary">
            <StarRating rating={movie.averageRating} editable={false} />
            <span className="average-rating-text">
              {movie.averageRating ? movie.averageRating.toFixed(1) : 'N/A'} ({movie.totalRatings} ratings)
            </span>
          </div>
        </div>
      </Link>
    </div>
  );
};

export default MovieCard;

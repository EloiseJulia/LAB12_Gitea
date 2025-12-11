import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { getMovieById } from '../services/api';
import RatingForm from './RatingForm';
import RatingList from './RatingList';

const MovieDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [movie, setMovie] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const fetchMovie = async () => {
    try {
      setLoading(true);
      const data = await getMovieById(id);
      setMovie(data);
      setError('');
    } catch (err) {
      setError('Failed to load movie. Please try again later.');
      console.error('Error fetching movie:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchMovie();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  const handleRatingAdded = () => {
    fetchMovie();
  };

  if (loading) {
    return (
      <div className="container mx-auto px-4 py-8">
        <div className="text-center">
          <div className="inline-block animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
          <p className="mt-4 text-gray-600">Loading movie...</p>
        </div>
      </div>
    );
  }

  if (error || !movie) {
    return (
      <div className="container mx-auto px-4 py-8">
        <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded">
          {error || 'Movie not found'}
        </div>
        <button
          onClick={() => navigate('/movies')}
          className="mt-4 px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
        >
          Back to Movies
        </button>
      </div>
    );
  }

  const renderStars = (rating) => {
    if (!rating) return <span className="text-gray-500">No ratings yet</span>;
    
    const fullStars = Math.floor(rating);
    const hasHalfStar = rating % 1 >= 0.5;
    const emptyStars = 5 - fullStars - (hasHalfStar ? 1 : 0);

    return (
      <div className="flex items-center gap-1">
        {[...Array(fullStars)].map((_, i) => (
          <span key={i} className="text-yellow-400 text-2xl">★</span>
        ))}
        {hasHalfStar && <span className="text-yellow-400 text-2xl">☆</span>}
        {[...Array(emptyStars)].map((_, i) => (
          <span key={i} className="text-gray-300 text-2xl">★</span>
        ))}
        <span className="ml-2 text-lg text-gray-600">
          {rating.toFixed(1)} ({movie.totalRatings} {movie.totalRatings === 1 ? 'rating' : 'ratings'})
        </span>
      </div>
    );
  };

  return (
    <div className="container mx-auto px-4 py-8">
      <button
        onClick={() => navigate('/movies')}
        className="mb-4 px-4 py-2 bg-gray-600 text-white rounded hover:bg-gray-700 transition"
      >
        ← Back to Movies
      </button>
      
      <div className="bg-white rounded-lg shadow-lg p-8 mb-6">
        <h1 className="text-4xl font-bold text-gray-900 mb-4">{movie.title}</h1>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-6">
          <div>
            <p className="text-sm text-gray-600 mb-1">Director</p>
            <p className="text-lg font-semibold text-gray-900">{movie.director}</p>
          </div>
          <div>
            <p className="text-sm text-gray-600 mb-1">Release Year</p>
            <p className="text-lg font-semibold text-gray-900">{movie.releaseYear}</p>
          </div>
          <div>
            <p className="text-sm text-gray-600 mb-1">Genre</p>
            <p className="text-lg font-semibold text-gray-900">{movie.genre}</p>
          </div>
          <div>
            <p className="text-sm text-gray-600 mb-1">Average Rating</p>
            {renderStars(movie.averageRating)}
          </div>
        </div>
      </div>

      <RatingForm movieId={movie.id} onRatingAdded={handleRatingAdded} />
      <RatingList movieId={movie.id} />
    </div>
  );
};

export default MovieDetail;


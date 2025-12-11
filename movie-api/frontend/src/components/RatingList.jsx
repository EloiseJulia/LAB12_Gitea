import { useState, useEffect } from 'react';
import { getRatingsByMovie } from '../services/api';

const RatingList = ({ movieId }) => {
  const [ratings, setRatings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!movieId) return;

    const fetchRatings = async () => {
      try {
        setLoading(true);
        const data = await getRatingsByMovie(movieId);
        setRatings(data);
        setError('');
      } catch (err) {
        setError('Failed to load ratings. Please try again later.');
        console.error('Error fetching ratings:', err);
      } finally {
        setLoading(false);
      }
    };
    fetchRatings();
  }, [movieId]);

  const formatDate = (dateString) => {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  const renderStars = (stars) => {
    return (
      <div className="flex items-center gap-1">
        {[...Array(5)].map((_, i) => (
          <span
            key={i}
            className={i < stars ? 'text-yellow-400' : 'text-gray-300'}
          >
            ★
          </span>
        ))}
      </div>
    );
  };

  if (loading) {
    return (
      <div className="text-center py-4">
        <div className="inline-block animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
        <p className="mt-2 text-gray-600">Loading ratings...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded">
        {error}
      </div>
    );
  }

  if (ratings.length === 0) {
    return (
      <div className="bg-gray-50 rounded-lg p-6 text-center">
        <p className="text-gray-600">No ratings yet. Be the first to rate this movie!</p>
      </div>
    );
  }

  return (
    <div className="space-y-4">
      <h3 className="text-xl font-bold text-gray-900 mb-4">
        Ratings ({ratings.length})
      </h3>
      {ratings.map((rating) => (
        <div key={rating.id} className="bg-white rounded-lg shadow p-4">
          <div className="flex justify-between items-start mb-2">
            <div>
              <p className="font-semibold text-gray-900">{rating.userName}</p>
              <p className="text-sm text-gray-500">
                {formatDate(rating.createdAt)}
              </p>
            </div>
            <div className="text-right">
              {renderStars(rating.stars)}
            </div>
          </div>
          {rating.comment && (
            <p className="mt-2 text-gray-700">{rating.comment}</p>
          )}
        </div>
      ))}
    </div>
  );
};

export default RatingList;


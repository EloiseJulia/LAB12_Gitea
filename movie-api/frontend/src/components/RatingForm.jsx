import { useState } from 'react';
import { useAuth } from '../hooks/useAuth';
import { addRating } from '../services/api';

const RatingForm = ({ movieId, onRatingAdded }) => {
  const { username } = useAuth();
  const [stars, setStars] = useState(0);
  const [comment, setComment] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess(false);

    if (stars < 1 || stars > 5) {
      setError('Please select a rating between 1 and 5 stars');
      return;
    }

    setLoading(true);

    try {
      await addRating(movieId, username, stars, comment);
      setSuccess(true);
      setStars(0);
      setComment('');
      if (onRatingAdded) {
        onRatingAdded();
      }
      setTimeout(() => setSuccess(false), 3000);
    } catch (err) {
      setError(
        err.response?.data?.message || 'Failed to add rating. Please try again.'
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="bg-white rounded-lg shadow-md p-6 mb-6">
      <h3 className="text-xl font-bold text-gray-900 mb-4">Add Your Rating</h3>
      <form onSubmit={handleSubmit}>
        {error && (
          <div className="mb-4 bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded">
            {error}
          </div>
        )}
        {success && (
          <div className="mb-4 bg-green-100 border border-green-400 text-green-700 px-4 py-3 rounded">
            Rating added successfully!
          </div>
        )}
        <div className="mb-4">
          <label className="block text-sm font-medium text-gray-700 mb-2">
            Rating (1-5 stars)
          </label>
          <div className="flex gap-2">
            {[1, 2, 3, 4, 5].map((star) => (
              <button
                key={star}
                type="button"
                onClick={() => setStars(star)}
                className={`text-3xl ${
                  star <= stars ? 'text-yellow-400' : 'text-gray-300'
                } hover:text-yellow-400 transition`}
              >
                ★
              </button>
            ))}
          </div>
          {stars > 0 && (
            <p className="mt-2 text-sm text-gray-600">
              Selected: {stars} {stars === 1 ? 'star' : 'stars'}
            </p>
          )}
        </div>
        <div className="mb-4">
          <label htmlFor="comment" className="block text-sm font-medium text-gray-700 mb-2">
            Comment (optional, max 500 characters)
          </label>
          <textarea
            id="comment"
            name="comment"
            rows="4"
            maxLength={500}
            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
            placeholder="Share your thoughts about this movie..."
            value={comment}
            onChange={(e) => setComment(e.target.value)}
          />
          <p className="mt-1 text-xs text-gray-500">
            {comment.length}/500 characters
          </p>
        </div>
        <button
          type="submit"
          disabled={loading || stars === 0}
          className="w-full px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed transition"
        >
          {loading ? 'Submitting...' : 'Submit Rating'}
        </button>
      </form>
    </div>
  );
};

export default RatingForm;


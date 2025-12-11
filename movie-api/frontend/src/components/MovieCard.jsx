import { Link } from 'react-router-dom';

const MovieCard = ({ movie }) => {
  const renderStars = (rating) => {
    if (!rating) return <span className="text-gray-500">No ratings yet</span>;
    
    const fullStars = Math.floor(rating);
    const hasHalfStar = rating % 1 >= 0.5;
    const emptyStars = 5 - fullStars - (hasHalfStar ? 1 : 0);

    return (
      <div className="flex items-center gap-1">
        {[...Array(fullStars)].map((_, i) => (
          <span key={i} className="text-yellow-400">★</span>
        ))}
        {hasHalfStar && <span className="text-yellow-400">☆</span>}
        {[...Array(emptyStars)].map((_, i) => (
          <span key={i} className="text-gray-300">★</span>
        ))}
        <span className="ml-2 text-sm text-gray-600">
          {rating.toFixed(1)} ({movie.totalRatings} {movie.totalRatings === 1 ? 'rating' : 'ratings'})
        </span>
      </div>
    );
  };

  return (
    <div className="bg-white rounded-lg shadow-md hover:shadow-lg transition-shadow p-6">
      <h3 className="text-xl font-bold text-gray-900 mb-2">{movie.title}</h3>
      <div className="space-y-1 text-sm text-gray-600 mb-4">
        <p><span className="font-semibold">Director:</span> {movie.director}</p>
        <p><span className="font-semibold">Year:</span> {movie.releaseYear}</p>
        <p><span className="font-semibold">Genre:</span> {movie.genre}</p>
      </div>
      <div className="mb-4">
        {renderStars(movie.averageRating)}
      </div>
      <Link
        to={`/movies/${movie.id}`}
        className="inline-block w-full text-center px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 transition"
      >
        View Details
      </Link>
    </div>
  );
};

export default MovieCard;


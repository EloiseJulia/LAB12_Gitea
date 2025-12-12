import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { fetchMovies } from '../api/client';
import { Movie } from '../api/types';

export default function MoviesPage() {
    const [movies, setMovies] = useState<Movie[]>([]);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        fetchMovies()
            .then((data) => setMovies(data as Movie[]))
            .catch((e) => setError(e.message || 'Failed to load movies'));
    }, []);

    return (
        <div className="card">
            <div className="card-header">
                <h2>Movies</h2>
                <Link to="/login" className="link">Go to login</Link>
            </div>
            {error && <p className="error">{error}</p>}
            <div className="list">
                {movies.map((m) => (
                    <div key={m.id} className="list-item">
                        <div>
                            <h3>{m.title}</h3>
                            <p>{m.director} · {m.releaseYear} · {m.genre}</p>
                            <p>Average rating: {m.averageRating ?? 'N/A'} ({m.totalRatings} ratings)</p>
                        </div>
                        <Link to={`/movies/${m.id}`} className="button ghost">Details</Link>
                    </div>
                ))}
            </div>
        </div>
    );
}

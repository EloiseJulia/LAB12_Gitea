import { FormEvent, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { addRating, fetchMovie, fetchRatingsByMovie, getToken } from '../api/client';
import { Movie, Rating } from '../api/types';

export default function MovieDetailPage() {
    const { id } = useParams();
    const movieId = Number(id);
    const [movie, setMovie] = useState<Movie | null>(null);
    const [ratings, setRatings] = useState<Rating[]>([]);
    const [error, setError] = useState<string | null>(null);
    const [form, setForm] = useState({ userName: 'demo', stars: 5, comment: '' });
    const [submitting, setSubmitting] = useState(false);

    useEffect(() => {
        if (!movieId) return;
        fetchMovie(movieId)
            .then((data) => setMovie(data as Movie))
            .catch((e) => setError(e.message || 'Failed to load movie'));
        fetchRatingsByMovie(movieId)
            .then((data) => setRatings(data as Rating[]))
            .catch((e) => setError(e.message || 'Failed to load ratings'));
    }, [movieId]);

    const handleSubmit = async (e: FormEvent) => {
        e.preventDefault();
        setSubmitting(true);
        setError(null);
        try {
            await addRating({ movieId, ...form });
            const updated = await fetchRatingsByMovie(movieId);
            setRatings(updated as Rating[]);
            setForm({ ...form, comment: '' });
        } catch (err: any) {
            setError(err?.message || 'Submit failed (maybe login required?)');
        } finally {
            setSubmitting(false);
        }
    };

    if (!movieId) {
        return <p className="error">Invalid movie ID</p>;
    }

    return (
        <div className="card">
            <div className="card-header">
                <div>
                    <h2>{movie?.title || 'Loading...'}</h2>
                    {movie && <p>{movie.director} · {movie.releaseYear} · {movie.genre}</p>}
                </div>
                <Link to="/" className="link">Back to list</Link>
            </div>
            {movie && (
                <p>Average rating: {movie.averageRating ?? 'N/A'} ({movie.totalRatings} ratings)</p>
            )}
            <h3>Ratings</h3>
            <div className="list">
                {ratings.map((r) => (
                    <div key={r.id} className="list-item">
                        <div>
                            <strong>{r.userName}</strong> · {r.stars} stars
                            <p>{r.comment}</p>
                            <small>{new Date(r.createdAt).toLocaleString()}</small>
                        </div>
                    </div>
                ))}
                {ratings.length === 0 && <p className="hint">No ratings yet</p>}
            </div>

            <h3>Add rating</h3>
            {!getToken() && <p className="hint">Please sign in before submitting a rating.</p>}
            <form onSubmit={handleSubmit} className="stack">
                <label className="field">
                    <span>Nickname</span>
                    <input
                        value={form.userName}
                        onChange={(e) => setForm({ ...form, userName: e.target.value })}
                    />
                </label>
                <label className="field">
                    <span>Stars (1-5)</span>
                    <input
                        type="number"
                        min={1}
                        max={5}
                        value={form.stars}
                        onChange={(e) => setForm({ ...form, stars: Number(e.target.value) })}
                    />
                </label>
                <label className="field">
                    <span>Comment</span>
                    <textarea
                        value={form.comment}
                        onChange={(e) => setForm({ ...form, comment: e.target.value })}
                    />
                </label>
                <button type="submit" disabled={submitting}>
                    {submitting ? 'Submitting...' : 'Submit rating'}
                </button>
            </form>
            {error && <p className="error">{error}</p>}
        </div>
    );
}

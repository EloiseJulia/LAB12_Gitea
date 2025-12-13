import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { vi } from 'vitest';
import MoviesPage from '../MoviesPage';

afterEach(() => {
    vi.clearAllMocks();
});

vi.mock('../../api/client', () => {
    const fetchMovies = vi.fn(async () => [
        {
            id: 1,
            title: 'Inception',
            director: 'Christopher Nolan',
            releaseYear: 2010,
            genre: 'Sci-Fi',
            averageRating: 4.8,
            totalRatings: 1200
        }
    ]);

    return {
        __esModule: true,
        fetchMovies
    };
});

test('renders movies list and detail link', async () => {
    render(
        <MemoryRouter future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
            <MoviesPage />
        </MemoryRouter>
    );

    expect(await screen.findByText('Inception')).toBeInTheDocument();
    await waitFor(() => expect(screen.getByText(/Average rating: 4.8/i)).toBeInTheDocument());
    expect(screen.getByRole('link', { name: /Details/i })).toHaveAttribute('href', '/movies/1');
});

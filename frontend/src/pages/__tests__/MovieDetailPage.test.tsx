import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { vi, type Mock } from 'vitest';
import MovieDetailPage from '../MovieDetailPage';

afterEach(() => {
    vi.clearAllMocks();
});

vi.mock('../../api/client', () => ({
    __esModule: true,
    fetchMovie: vi.fn(),
    fetchRatingsByMovie: vi.fn(),
    addRating: vi.fn(),
    getToken: vi.fn().mockReturnValue('token')
}));

test('loads movie detail and submits a rating', async () => {
    const movie = {
        id: 1,
        title: 'Interstellar',
        director: 'Christopher Nolan',
        releaseYear: 2014,
        genre: 'Sci-Fi',
        averageRating: 4.9,
        totalRatings: 2000
    };

    const initialRatings = [
        { id: 1, userName: 'alice', stars: 5, comment: 'Great', createdAt: '2024-01-01T00:00:00Z' }
    ];

    const updatedRatings = [
        ...initialRatings,
        { id: 2, userName: 'demo', stars: 5, comment: 'Amazing movie', createdAt: '2024-01-02T00:00:00Z' }
    ];

    const client = await import('../../api/client');
    (client.fetchMovie as unknown as Mock).mockResolvedValue(movie);
    const ratingsMock = client.fetchRatingsByMovie as unknown as Mock;
    ratingsMock.mockResolvedValueOnce(initialRatings).mockResolvedValue(updatedRatings);
    (client.addRating as unknown as Mock).mockResolvedValue({});

    render(
        <MemoryRouter initialEntries={['/movies/1']} future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
            <Routes>
                <Route path="/movies/:id" element={<MovieDetailPage />} />
            </Routes>
        </MemoryRouter>
    );

    expect(await screen.findByText('Interstellar')).toBeInTheDocument();
    expect(await screen.findByText(/Average rating: 4.9/i)).toBeInTheDocument();

    const user = userEvent.setup();
    await user.type(screen.getByLabelText(/Comment/i), 'Amazing movie');
    await user.click(screen.getByRole('button', { name: /Submit rating/i }));

    await waitFor(() => expect(client.addRating).toHaveBeenCalledWith({
        movieId: 1,
        userName: 'demo',
        stars: 5,
        comment: 'Amazing movie'
    }));

    expect(await screen.findByText('Amazing movie')).toBeInTheDocument();
});

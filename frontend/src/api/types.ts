export type Movie = {
    id: number;
    title: string;
    director: string;
    releaseYear: number;
    genre: string;
    averageRating: number | null;
    totalRatings: number;
};

export type Rating = {
    id: number;
    userName: string;
    stars: number;
    comment?: string;
    createdAt: string;
};

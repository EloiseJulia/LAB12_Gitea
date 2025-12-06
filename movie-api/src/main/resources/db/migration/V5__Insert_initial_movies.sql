-- Insert initial movie data
INSERT INTO movie (title, director, release_year, genre) VALUES
    ('Amelie', 'Jean-Pierre Jeunet', 2001, 'Romance'),
    ('Inception', 'Christopher Nolan', 2010, 'Sci-Fi'),
    ('The Godfather', 'Francis Ford Coppola', 1972, 'Drama')
ON CONFLICT DO NOTHING;


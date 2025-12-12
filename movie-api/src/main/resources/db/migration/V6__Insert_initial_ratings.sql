-- V6: Insert initial ratings and comments
INSERT INTO rating (movie_id, user_name, stars, comment, created_at) VALUES
    -- Amelie (movie_id = 1)
    (1, 'alice', 5, 'A beautiful and whimsical film! The cinematography is stunning.', '2024-01-15 10:30:00'),
    (1, 'bob', 4, 'Very charming movie, loved the Parisian atmosphere.', '2024-01-20 14:45:00'),
    (1, 'charlie', 5, 'One of my all-time favorites. Audrey Tautou is amazing!', '2024-02-01 09:15:00'),
    (1, 'admin', 4, 'Great storytelling and unique visual style.', '2024-02-10 16:20:00'),
    (1, 'alice', 5, 'Rewatched it again, still love it!', '2024-03-05 20:00:00'),
    
    -- Inception (movie_id = 2)
    (2, 'bob', 5, 'Mind-bending masterpiece! Nolan at his best.', '2024-01-18 11:00:00'),
    (2, 'charlie', 5, 'The dream within a dream concept is brilliant.', '2024-01-25 13:30:00'),
    (2, 'alice', 4, 'Amazing visuals but a bit confusing at times.', '2024-02-05 17:45:00'),
    (2, 'admin', 5, 'Perfect blend of action and intellectual storytelling.', '2024-02-15 08:30:00'),
    (2, 'bob', 4, 'The ending still makes me think...', '2024-03-01 21:15:00'),
    (2, 'charlie', 5, 'Hans Zimmer''s score is phenomenal!', '2024-03-10 12:00:00'),
    
    -- The Godfather (movie_id = 3)
    (3, 'admin', 5, 'The greatest film ever made. Period.', '2024-01-10 19:00:00'),
    (3, 'alice', 5, 'Marlon Brando''s performance is legendary.', '2024-01-22 15:30:00'),
    (3, 'bob', 5, 'A masterclass in filmmaking and storytelling.', '2024-02-08 10:45:00'),
    (3, 'charlie', 4, 'Classic movie, though a bit slow at parts.', '2024-02-20 14:00:00'),
    (3, 'alice', 5, 'The cinematography and music are perfect.', '2024-03-08 18:30:00'),
    (3, 'bob', 5, 'An offer you can''t refuse to watch!', '2024-03-15 22:00:00');

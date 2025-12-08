-- V2__add_sample_data.sql
-- Sample data for Movie Rating API

-- Insert sample movies
INSERT INTO movies (title, director, genre, release_date, description) VALUES
('The Shawshank Redemption', 'Frank Darabont', 'Drama', '1994-09-23', 'Two imprisoned men bond over a number of years, finding solace and eventual redemption through acts of common decency.'),
('The Godfather', 'Francis Ford Coppola', 'Crime', '1972-03-24', 'The aging patriarch of an organized crime dynasty transfers control of his clandestine empire to his reluctant son.'),
('The Dark Knight', 'Christopher Nolan', 'Action', '2008-07-18', 'When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological and physical tests of his ability to fight injustice.'),
('Pulp Fiction', 'Quentin Tarantino', 'Crime', '1994-10-14', 'The lives of two mob hitmen, a boxer, a gangster and his wife, and a pair of diner bandits intertwine in four tales of violence and redemption.'),
('Inception', 'Christopher Nolan', 'Sci-Fi', '2010-07-16', 'A thief who steals corporate secrets through the use of dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.');


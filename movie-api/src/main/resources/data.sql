-- 插入初始电影数据
INSERT INTO movies (title, director, release_year, genre) VALUES
('The Shawshank Redemption', 'Frank Darabont', 1994, 'Drama'),
('The Godfather', 'Francis Ford Coppola', 1972, 'Crime'),
('The Dark Knight', 'Christopher Nolan', 2008, 'Action'),
('Pulp Fiction', 'Quentin Tarantino', 1994, 'Crime'),
('Forrest Gump', 'Robert Zemeckis', 1994, 'Drama');

-- 插入一些评分数据
INSERT INTO ratings (movie_id, user_name, stars, comment) VALUES
(1, 'Alice', 5, 'Masterpiece!'),
(1, 'Bob', 4, 'Great movie'),
(2, 'Charlie', 5, 'Classic'),
(3, 'David', 5, 'Best superhero movie');

-- 插入测试用户
INSERT INTO users (username, password) VALUES
('admin', '$2a$10$YourHashedPasswordHere'), -- 密码: admin
('user', '$2a$10$AnotherHashedPassword');   -- 密码: user
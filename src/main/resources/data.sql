-- =============================================================================
-- Book Store E-Commerce (Book Worm) - Initial Seed Data
-- =============================================================================

-- Seed Users (Password: SecureP@ss123)
INSERT INTO users (id, name, email, password, role, created_date)
VALUES
    (1, 'John Doe', 'john.doe@example.com', 'SecureP@ss123', 'CUSTOMER', CURRENT_TIMESTAMP),
    (2, 'Admin User', 'admin@bookworm.example.com', 'AdminP@ss123', 'ADMIN', CURRENT_TIMESTAMP)
ON CONFLICT (email) DO NOTHING;

-- Seed Categories
INSERT INTO categories (id, name, description)
VALUES
    (1, 'Science Fiction', 'Books featuring futuristic science, space exploration, and time travel.'),
    (2, 'Self-Help', 'Books focused on personal growth, productivity, and mindfulness.'),
    (3, 'Mystery & Thriller', 'Engaging suspense, detective investigations, and crime stories.'),
    (4, 'Fiction & Literature', 'Classic and contemporary literary novels.'),
    (5, 'Technology & Programming', 'Software architecture, algorithms, and development guides.')
ON CONFLICT (name) DO NOTHING;

-- Seed Books
INSERT INTO books (id, title, author, price, category_id, publisher, stock, description, format, language, cover_image_url, created_date)
VALUES
    (101, 'The Art of Focus', 'Arjun Patel', 399.00, 2, 'Penguin India', 45, 'Practical guide to mastering focus & boosting productivity every day.', 'Paperback', 'English', 'https://images.example.com/books/art-of-focus.jpg', CURRENT_TIMESTAMP),
    (102, 'Galactic Odyssey', 'Aero Sterling', 549.00, 1, 'HarperCollins', 20, 'An epic interstellar journey across uncharted star systems.', 'Hardcover', 'English', 'https://images.example.com/books/galactic-odyssey.jpg', CURRENT_TIMESTAMP),
    (103, 'The Silent Witness', 'Elena Rostova', 299.00, 3, 'Rupa Publications', 30, 'A gripping detective thriller set in the misty hills of Shimla.', 'Paperback', 'English', 'https://images.example.com/books/silent-witness.jpg', CURRENT_TIMESTAMP),
    (104, 'Clean Code Architecture', 'Robert Miller', 899.00, 5, 'O''Reilly Media', 15, 'Mastering maintainable, testable, and robust enterprise software.', 'Paperback', 'English', 'https://images.example.com/books/clean-code.jpg', CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

-- Seed Carts for users
INSERT INTO carts (id, user_id, created_date)
VALUES
    (301, 1, CURRENT_TIMESTAMP)
ON CONFLICT (user_id) DO NOTHING;

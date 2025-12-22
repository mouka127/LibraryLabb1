package ahmedmax.labb4.librarylabb1.model;

import ahmedmax.labb4.librarylabb1.model.exceptions.ConnectionException;
import ahmedmax.labb4.librarylabb1.model.exceptions.SelectException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDb implements BookDbInterface {
    private Connection conn;
    private static final String URL = "jdbc:mysql://localhost:3306/library_db";
    private static final String USER = "library_client";
    private static final String PASS = "pass123";

    @Override
    public boolean connect() throws ConnectionException {
        try {
            conn = DriverManager.getConnection(URL, USER, PASS);
            return true;
        } catch (SQLException e) {
            throw new ConnectionException("Kunde inte ansluta till databasen: " + e.getMessage());
        }
    }

    @Override
    public void disconnect() throws ConnectionException {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            throw new ConnectionException("Fel vid stängning av databasanslutning: " + e.getMessage());
        }
    }

    @Override
    public List<Book> findByTitle(String title) throws SelectException {
        String query = "SELECT book_id, title, isbn, publisher, rating FROM Book WHERE title LIKE ?";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setString(1, "%" + title + "%");
            return executeBookQuery(statement);
        } catch (SQLException e) {
            throw new SelectException("Fel vid hämtning av titel: " + e.getMessage());
        }
    }

    @Override
    public List<Book> findByAuthor(String name) throws SelectException {
        String query = "SELECT b.book_id, b.title, b.isbn, b.publisher, b.rating " +
                "FROM Book b, Book_Author ba, Author a " +
                "WHERE b.book_id = ba.book_id " +
                "AND ba.author_id = a.author_id " +
                "AND a.name LIKE ?";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setString(1, "%" + name + "%");
            return executeBookQuery(statement);
        } catch (SQLException e) {
            throw new SelectException("Fel vid hämtning av författare: " + e.getMessage());
        }
    }

    @Override
    public List<Book> findByIsbn(String isbn) throws SelectException {
        String query = "SELECT book_id, title, isbn, publisher, rating FROM Book WHERE isbn = ?";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setString(1, isbn);
            return executeBookQuery(statement);
        } catch (SQLException e) {
            throw new SelectException("Fel vid hämtning av ISBN: " + e.getMessage());
        }
    }

    @Override
    public List<Book> findByGenre(String genre) throws SelectException {
        String query = "SELECT b.book_id, b.title, b.isbn, b.publisher, b.rating " +
                "FROM Book b, Book_Genre bg, Genre g " +
                "WHERE b.book_id = bg.book_id " +
                "AND bg.genre_id = g.genre_id " +
                "AND g.name = ?";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setString(1, genre);
            return executeBookQuery(statement);
        } catch (SQLException e) {
            throw new SelectException("Fel vid hämtning av genre: " + e.getMessage());
        }
    }

    @Override
    public List<Book> findByRating(double minRating) throws SelectException {
        String query = "SELECT book_id, title, isbn, publisher, rating FROM Book WHERE rating >= ? ORDER BY rating DESC";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setDouble(1, minRating);
            return executeBookQuery(statement);
        } catch (SQLException e) {
            throw new SelectException("Fel vid sökning av rating: " + e.getMessage());
        }
    }

    @Override
    public List<Author> getAllAuthors() throws SQLException {
        List<Author> authors = new ArrayList<>();
        String query = "SELECT author_id, name, age, nationality FROM Author ORDER BY name";

        try (Statement statement = conn.createStatement();
             ResultSet rs = statement.executeQuery(query)) {

            while (rs.next()) {
                Author author = new Author(rs.getInt("author_id"), rs.getString("name"), rs.getInt("age"), rs.getString("nationality"));
                authors.add(author);
            }
        }
        return authors;
    }

    @Override
    public List<String> getAllGenres() throws SQLException {
        List<String> genres = new ArrayList<>();
        String query = "SELECT name FROM Genre ORDER BY name";

        try (Statement statement = conn.createStatement();
             ResultSet rs = statement.executeQuery(query)) {

            while (rs.next()) {
                genres.add(rs.getString("name"));
            }
        }
        return genres;
    }

    @Override
    public int getGenreId(String name) throws SQLException {
        String query = "SELECT genre_id FROM Genre WHERE name = ?";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setString(1, name);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("genre_id");
                }
            }
        }
        return -1;
    }

    @Override
    public List<Author> getAuthorsForBook(int bookId) throws SelectException {
        List<Author> authors = new ArrayList<>();
        String query = "SELECT a.author_id, a.name, a.age, a.nationality " +
                "FROM Author a, Book_Author ba " +
                "WHERE a.author_id = ba.author_id " +
                "AND ba.book_id = ?";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setInt(1, bookId);
            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                Author author = new Author(rs.getInt("author_id"), rs.getString("name"), rs.getInt("age"), rs.getString("nationality"));
                authors.add(author);
            }
            rs.close();
        } catch (SQLException e) {
            throw new SelectException("Kunde inte hämta författare för boken: " + e.getMessage());
        }
        return authors;
    }

    @Override
    public boolean addBook(Book book, List<Integer> authorIds, List<Integer> genreIds) throws SQLException {
        String insertBook = "INSERT INTO Book(title, isbn, publisher, rating) VALUES (?, ?, ?, 0.0)";
        int bookId;

        conn.setAutoCommit(false);

        try {
            try (PreparedStatement statement = conn.prepareStatement(insertBook, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, book.getTitle());
                statement.setString(2, book.getIsbn());
                statement.setString(3, book.getPublisher());
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        bookId = keys.getInt(1);
                    } else {
                        throw new SQLException("Kunde inte hämta bookId");
                    }
                }
            }

            String linkAuthor = "INSERT INTO Book_Author(book_id, author_id) VALUES (?, ?)";
            try (PreparedStatement statement = conn.prepareStatement(linkAuthor)) {
                for (int authorId : authorIds) {
                    statement.setInt(1, bookId);
                    statement.setInt(2, authorId);
                    statement.executeUpdate();
                }
            }

            String linkGenre = "INSERT INTO Book_Genre(book_id, genre_id) VALUES (?, ?)";
            try (PreparedStatement statement = conn.prepareStatement(linkGenre)) {
                for (int genreId : genreIds) {
                    statement.setInt(1, bookId);
                    statement.setInt(2, genreId);
                    statement.executeUpdate();
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    @Override
    public boolean rateBook(int bookId, int rating) throws SQLException {
        String query = "UPDATE Book SET rating = ? WHERE book_id = ?";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setInt(1, rating);
            statement.setInt(2, bookId);
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        }
    }

    @Override
    public boolean addBookWithNewAuthors(Book book, List<String> authorNames, List<Integer> genreIds) throws SQLException {
        conn.setAutoCommit(false);

        try {
            String insertBook = "INSERT INTO Book(title, isbn, publisher, rating) VALUES (?, ?, ?, 0.0)";
            int bookId;

            try (PreparedStatement statement = conn.prepareStatement(insertBook, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, book.getTitle());
                statement.setString(2, book.getIsbn());
                statement.setString(3, book.getPublisher());
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        bookId = keys.getInt(1);
                    } else {
                        throw new SQLException("Kunde inte hämta bookId");
                    }
                }
            }

            List<Integer> authorIds = new ArrayList<>();

            for (String authorName : authorNames) {
                int authorId = getOrCreateAuthor(authorName);
                authorIds.add(authorId);
            }

            String linkAuthor = "INSERT INTO Book_Author(book_id, author_id) VALUES (?, ?)";
            try (PreparedStatement statement = conn.prepareStatement(linkAuthor)) {
                for (int authorId : authorIds) {
                    statement.setInt(1, bookId);
                    statement.setInt(2, authorId);
                    statement.executeUpdate();
                }
            }

            String linkGenre = "INSERT INTO Book_Genre(book_id, genre_id) VALUES (?, ?)";
            try (PreparedStatement statement = conn.prepareStatement(linkGenre)) {
                for (int genreId : genreIds) {
                    statement.setInt(1, bookId);
                    statement.setInt(2, genreId);
                    statement.executeUpdate();
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private int getOrCreateAuthor(String authorName) throws SQLException {
        String selectQuery = "SELECT author_id FROM Author WHERE name = ?";

        try (PreparedStatement ps = conn.prepareStatement(selectQuery)) {
            ps.setString(1, authorName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("author_id");
                }
            }
        }

        String insertQuery = "INSERT INTO Author(name, age, nationality) VALUES (?, 0, ?)";

        try (PreparedStatement ps = conn.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, authorName);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                } else {
                    throw new SQLException("Kunde inte hämta genererat författar-ID");
                }
            }
        }
    }

    private List<Book> executeBookQuery(PreparedStatement statement) throws SQLException {
        List<Book> books = new ArrayList<>();

        try (ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Book book = new Book();
                book.setBookId(rs.getInt("book_id"));
                book.setTitle(rs.getString("title"));
                book.setIsbn(rs.getString("isbn"));
                book.setPublisher(rs.getString("publisher"));
                book.setRating(rs.getDouble("rating"));

                books.add(book);
            }
        }

        for (Book book : books) {
            addAuthorsToBook(book);
            addGenresToBook(book);
        }

        return books;
    }

    private void addAuthorsToBook(Book book) throws SQLException {
        String query = "SELECT a.author_id, a.name, a.age, a.nationality " +
                "FROM Author a, Book_Author ba " +
                "WHERE a.author_id = ba.author_id " +
                "AND ba.book_id = ?";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setInt(1, book.getBookId());

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Author author = new Author(rs.getInt("author_id"), rs.getString("name"), rs.getInt("age"), rs.getString("nationality"));
                    book.addAuthor(author);
                }
            }
        }
    }

    private void addGenresToBook(Book book) throws SQLException {
        String query = "SELECT g.name " +
                "FROM Genre g, Book_Genre bg " +
                "WHERE g.genre_id = bg.genre_id " +
                "AND bg.book_id = ?";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setInt(1, book.getBookId());

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    book.addGenre(rs.getString("name"));
                }
            }
        }
    }
}
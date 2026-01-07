package ahmedmax.labb4.librarylabb1.model;

import ahmedmax.labb4.librarylabb1.model.exceptions.ConnectionException;
import ahmedmax.labb4.librarylabb1.model.exceptions.SelectException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of BookDbInterface for MySQL database.
 * Handles all database operations with resource management.
 */
public class BookDb implements BookDbInterface {
    private Connection conn;
    private static final String URL = "jdbc:mysql://localhost:3306/library_db";
    private static final String USER = "library_client";
    private static final String PASS = "pass123";

    /**
     * Makes connection to the database.
     * @return true if connection successful
     * @throws ConnectionException if connection fails
     */
    @Override
    public boolean connect() throws ConnectionException {
        try {
            conn = DriverManager.getConnection(URL, USER, PASS);
            return true;
        } catch (SQLException e) {
            throw new ConnectionException("Kunde inte ansluta till databasen: " + e.getMessage());
        }
    }

    /**
     * Closes the database connection.
     * @throws ConnectionException if disconnection fails
     */
    @Override
    public void disconnect() throws ConnectionException {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("Databasanslutning stängd.");
            }
        } catch (SQLException e) {
            throw new ConnectionException("Fel vid stängning av databasanslutning: " + e.getMessage());
        }
    }

    /**
     * Searches for books by title using pattern matching.
     * @param title the title to search for
     * @return list of matching books
     * @throws SelectException if query fails
     */
    @Override
    public List<Book> findByTitle(String title) throws SelectException {
        String query = "SELECT book_id, title, isbn, publisher, rating FROM Book WHERE title LIKE ?";
        PreparedStatement statement = null;
        ResultSet rs = null;

        try {
            statement = conn.prepareStatement(query);
            statement.setString(1, "%" + title + "%");
            rs = statement.executeQuery();
            return executeBookQuery(rs);
        } catch (SQLException e) {
            throw new SelectException("Fel vid hämtning av titel: " + e.getMessage());
        } finally {
            closeResultSet(rs);
            closeStatement(statement);
        }
    }

    /**
     * Searches for books by author name.
     * @param name the author's name to search for
     * @return list of books by the author
     * @throws SelectException if query fails
     */
    @Override
    public List<Book> findByAuthor(String name) throws SelectException {
        String query = "SELECT b.book_id, b.title, b.isbn, b.publisher, b.rating " +
                "FROM Book b, Book_Author ba, Author a " +
                "WHERE b.book_id = ba.book_id " +
                "AND ba.author_id = a.author_id " +
                "AND a.name LIKE ?";
        PreparedStatement statement = null;
        ResultSet rs = null;

        try {
            statement = conn.prepareStatement(query);
            statement.setString(1, "%" + name + "%");
            rs = statement.executeQuery();
            return executeBookQuery(rs);
        } catch (SQLException e) {
            throw new SelectException("Fel vid hämtning av författare: " + e.getMessage());
        } finally {
            closeResultSet(rs);
            closeStatement(statement);
        }
    }

    /**
     * Searches for a book by ISBN.
     * @param isbn the ISBN to search for
     * @return list containing the book
     * @throws SelectException if query fails
     */
    @Override
    public List<Book> findByIsbn(String isbn) throws SelectException {
        String query = "SELECT book_id, title, isbn, publisher, rating FROM Book WHERE isbn LIKE ?";
        PreparedStatement statement = null;
        ResultSet rs = null;

        try {
            statement = conn.prepareStatement(query);
            statement.setString(1, isbn);
            rs = statement.executeQuery();
            return executeBookQuery(rs);
        } catch (SQLException e) {
            throw new SelectException("Fel vid hämtning av ISBN: " + e.getMessage());
        } finally {
            closeResultSet(rs);
            closeStatement(statement);
        }
    }

    /**
     * Searches for books by genre.
     * @param genre the genre name to search for
     * @return list of books in the specified genre
     * @throws SelectException if query fails
     */
    @Override
    public List<Book> findByGenre(String genre) throws SelectException {
        String query = "SELECT b.book_id, b.title, b.isbn, b.publisher, b.rating " +
                "FROM Book b, Book_Genre bg, Genre g " +
                "WHERE b.book_id = bg.book_id " +
                "AND bg.genre_id = g.genre_id " +
                "AND g.name LIKE ?";
        PreparedStatement statement = null;
        ResultSet rs = null;

        try {
            statement = conn.prepareStatement(query);
            statement.setString(1, genre);
            rs = statement.executeQuery();
            return executeBookQuery(rs);
        } catch (SQLException e) {
            throw new SelectException("Fel vid hämtning av genre: " + e.getMessage());
        } finally {
            closeResultSet(rs);
            closeStatement(statement);
        }
    }

    /**
     * Searches for books with minimum rating.
     * @param minRating the minimum rating
     * @return list of books with rating >= minRating
     * @throws SelectException if query fails
     */
    @Override
    public List<Book> findByRating(double minRating) throws SelectException {
        String query = "SELECT book_id, title, isbn, publisher, rating FROM Book WHERE rating >= ? ORDER BY rating DESC";
        PreparedStatement statement = null;
        ResultSet rs = null;

        try {
            statement = conn.prepareStatement(query);
            statement.setDouble(1, minRating);
            rs = statement.executeQuery();
            return executeBookQuery(rs);
        } catch (SQLException e) {
            throw new SelectException("Fel vid sökning av rating: " + e.getMessage());
        } finally {
            closeResultSet(rs);
            closeStatement(statement);
        }
    }

    /**
     * Retrieves all authors from the database.
     * @return list of all authors
     * @throws SQLException if query fails
     */
    @Override
    public List<Author> getAllAuthors() throws SQLException {
        List<Author> authors = new ArrayList<>();
        String query = "SELECT author_id, name, age, nationality FROM Author ORDER BY name";
        Statement statement = null;
        ResultSet rs = null;

        try {
            statement = conn.createStatement();
            rs = statement.executeQuery(query);

            while (rs.next()) {
                Author author = new Author(rs.getInt("author_id"), rs.getString("name"), rs.getInt("age"), rs.getString("nationality"));
                authors.add(author);
            }
        } finally {
            closeResultSet(rs);
            closeStatement(statement);
        }
        return authors;
    }

    /**
     * Retrieves all genre names from the database.
     * @return list of all unique genre names
     * @throws SQLException if query fails
     */
    @Override
    public List<Genre> getAllGenres() throws SQLException {
        List<Genre> genres = new ArrayList<>();
        String query = "SELECT genre_id, name FROM Genre ORDER BY name";
        Statement statement = null;
        ResultSet rs = null;

        try {
            statement = conn.createStatement();
            rs = statement.executeQuery(query);

            while (rs.next()) {
                Genre genre = new Genre();
                genre.setGenreId(rs.getInt("genre_id"));
                genre.setName(rs.getString("name"));
                genres.add(genre);
            }
        } finally {
            closeResultSet(rs);
            closeStatement(statement);
        }
        return genres;
    }

    /**
     * Gets the genre ID for a given genre name.
     * @param name the genre name
     * @return genre ID, or -1 if not found
     * @throws SQLException if query fails
     */
    @Override
    public int getGenreId(String name) throws SQLException {
        String query = "SELECT genre_id FROM Genre WHERE name = ?";
        PreparedStatement statement = null;
        ResultSet rs = null;

        try {
            statement = conn.prepareStatement(query);
            statement.setString(1, name);
            rs = statement.executeQuery();

            if (rs.next()) {
                return rs.getInt("genre_id");
            }
            return -1;
        } finally {
            closeResultSet(rs);
            closeStatement(statement);
        }
    }

    /**
     * Gets all authors for a specific book.
     * @param bookId the book's ID
     * @return list of authors for the book
     * @throws SelectException if query fails
     */
    @Override
    public List<Author> getAuthorsForBook(int bookId) throws SelectException {
        List<Author> authors = new ArrayList<>();
        String query = "SELECT a.author_id, a.name, a.age, a.nationality " +
                "FROM Author a, Book_Author ba " +
                "WHERE a.author_id = ba.author_id " +
                "AND ba.book_id = ?";
        PreparedStatement statement = null;
        ResultSet rs = null;

        try {
            statement = conn.prepareStatement(query);
            statement.setInt(1, bookId);
            rs = statement.executeQuery();

            while (rs.next()) {
                Author author = new Author(rs.getInt("author_id"), rs.getString("name"), rs.getInt("age"), rs.getString("nationality"));
                authors.add(author);
            }
        } catch (SQLException e) {
            throw new SelectException("Kunde inte hämta författare för boken: " + e.getMessage());
        } finally {
            closeResultSet(rs);
            closeStatement(statement);
        }
        return authors;
    }

    /**
     * Adds a new book to the database.
     * @param book the book to add
     * @param authorIds list of author IDs for the book
     * @param genreIds list of genre IDs for the book
     * @return true if successful
     * @throws SQLException if insert fails
     */
    @Override
    public boolean addBook(Book book, List<Integer> authorIds, List<Integer> genreIds) throws SQLException {
        String insertBook = "INSERT INTO Book(title, isbn, publisher, rating) VALUES (?, ?, ?, 0.0)";
        int bookId;

        conn.setAutoCommit(false);
        PreparedStatement bookStatement = null;
        PreparedStatement authorStatement = null;
        PreparedStatement genreStatement = null;
        ResultSet keys = null;

        try {
            bookStatement = conn.prepareStatement(insertBook, Statement.RETURN_GENERATED_KEYS);
            bookStatement.setString(1, book.getTitle());
            bookStatement.setString(2, book.getIsbn());
            bookStatement.setString(3, book.getPublisher());
            bookStatement.executeUpdate();

            // hämta genererade bookId
            keys = bookStatement.getGeneratedKeys();
            if (keys.next()) {
                bookId = keys.getInt(1);
            } else {
                throw new SQLException("Kunde inte hämta bookId");
            }
            closeResultSet(keys);

            // länka författare
            String linkAuthor = "INSERT INTO Book_Author(book_id, author_id) VALUES (?, ?)";
            authorStatement = conn.prepareStatement(linkAuthor);
            for (int authorId : authorIds) {
                authorStatement.setInt(1, bookId);
                authorStatement.setInt(2, authorId);
                authorStatement.executeUpdate();
            }

            // länka genrer
            String linkGenre = "INSERT INTO Book_Genre(book_id, genre_id) VALUES (?, ?)";
            genreStatement = conn.prepareStatement(linkGenre);
            for (int genreId : genreIds) {
                genreStatement.setInt(1, bookId);
                genreStatement.setInt(2, genreId);
                genreStatement.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            // Stäng resurser
            closeResultSet(keys);
            closeStatement(genreStatement);
            closeStatement(authorStatement);
            closeStatement(bookStatement);
            conn.setAutoCommit(true);
        }
    }

    /**
     * Rates a book and updates its rating.
     * @param bookId the book's ID
     * @param rating the new rating (1-5)
     * @return true if update successful
     * @throws SQLException if update fails
     */
    @Override
    public boolean rateBook(int bookId, int rating) throws SQLException {
        String query = "UPDATE Book SET rating = ? WHERE book_id = ?";
        PreparedStatement statement = null;

        try {
            statement = conn.prepareStatement(query);
            statement.setInt(1, rating);
            statement.setInt(2, bookId);
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        } finally {
            closeStatement(statement);
        }
    }

    /**
     * Retrieves all books from the database.
     * @return list of all books
     */
    @Override
    public List<Book> getAllBooks() throws SQLException{
        String query = "SELECT book_id, title, isbn, publisher, rating FROM Book ORDER BY title";
        PreparedStatement statement = null;
        ResultSet rs = null;

        try {
            statement = conn.prepareStatement(query);
            rs = statement.executeQuery();
            return executeBookQuery(rs);
        } finally {
            closeResultSet(rs);
            closeStatement(statement);
        }
    }

    /**
     * Converts ResultSet to List of Book objects.
     * Loads authors and genres for each book.
     * @param rs the ResultSet from a book query
     * @return list of Book objects
     * @throws SQLException if fails
     */
    private List<Book> executeBookQuery(ResultSet rs) throws SQLException {
        List<Book> books = new ArrayList<>();

        while (rs.next()) {
            Book book = new Book();
            book.setBookId(rs.getInt("book_id"));
            book.setTitle(rs.getString("title"));
            book.setIsbn(rs.getString("isbn"));
            book.setPublisher(rs.getString("publisher"));
            book.setRating(rs.getDouble("rating"));

            books.add(book);
        }

        // ladda upp relaterad data
        for (Book book : books) {
            addAuthorsToBook(book);
            addGenresToBook(book);
        }

        return books;
    }

    /**
     * Loads authors for a specific book.
     * @param book the book to load authors for
     * @throws SQLException if query fails
     */
    private void addAuthorsToBook(Book book) throws SQLException {
        String query = "SELECT a.author_id, a.name, a.age, a.nationality " +
                "FROM Author a, Book_Author ba " +
                "WHERE a.author_id = ba.author_id " +
                "AND ba.book_id = ?";
        PreparedStatement statement = null;
        ResultSet rs = null;

        try {
            statement = conn.prepareStatement(query);
            statement.setInt(1, book.getBookId());
            rs = statement.executeQuery();

            while (rs.next()) {
                Author author = new Author(rs.getInt("author_id"), rs.getString("name"), rs.getInt("age"), rs.getString("nationality"));
                book.addAuthor(author);
            }
        } finally {
            closeResultSet(rs);
            closeStatement(statement);
        }
    }

    /**
     * Loads genres for a specific book.
     * @param book the book to load genres for
     * @throws SQLException if query fails
     */
    private void addGenresToBook(Book book) throws SQLException {
        String query = "SELECT g.genre_id, g.name " +
                "FROM Genre g, Book_Genre bg " +
                "WHERE g.genre_id = bg.genre_id " +
                "AND bg.book_id = ?";
        PreparedStatement statement = null;
        ResultSet rs = null;

        try {
            statement = conn.prepareStatement(query);
            statement.setInt(1, book.getBookId());
            rs = statement.executeQuery();

            while (rs.next()) {
                Genre genre = new Genre();
                genre.setGenreId(rs.getInt("genre_id"));
                genre.setName(rs.getString("name"));
                book.addGenre(genre);
            }
        } finally {
            closeResultSet(rs);
            closeStatement(statement);
        }
    }

    /**
     * Closes a Statement if not null.
     * @param statement the Statement to close
     */
    private void closeStatement(Statement statement) {
        if (statement != null) {
            try {
                statement.close();
            } catch (SQLException e) {
                System.err.println("Fel vid stängning av Statement: " + e.getMessage());
            }
        }
    }

    /**
     * Closes a ResultSet if not null.
     * @param rs the ResultSet to close
     */
    private void closeResultSet(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                System.err.println("Fel vid stängning av ResultSet: " + e.getMessage());
            }
        }
    }
}
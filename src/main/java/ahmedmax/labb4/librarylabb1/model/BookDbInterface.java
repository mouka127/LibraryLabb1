package ahmedmax.labb4.librarylabb1.model;

import ahmedmax.labb4.librarylabb1.model.exceptions.ConnectionException;
import ahmedmax.labb4.librarylabb1.model.exceptions.SelectException;

import java.sql.SQLException;
import java.util.List;

public interface BookDbInterface {
    boolean connect() throws ConnectionException;
    void disconnect() throws ConnectionException;

    List<Book> findByTitle(String title) throws SelectException;
    List<Book> findByAuthor(String name) throws SelectException;
    List<Book> findByIsbn(String isbn) throws SelectException;
    List<Book> findByGenre(String genre) throws SelectException;
    List<Book> findByRating(double minRating) throws SelectException;

    List<Author> getAllAuthors() throws SQLException;
    List<String> getAllGenres() throws SQLException;

    int getGenreId(String name) throws SQLException;

    List<Author> getAuthorsForBook(int bookId) throws SelectException;

    boolean addBook(Book book, List<Integer> authorIds, List<Integer> genreIds) throws SQLException;
    boolean rateBook(int bookId, int rating) throws SQLException;
    boolean addBookWithNewAuthors(Book book, List<String> authorNames, List<Integer> genreIds) throws SQLException;
}
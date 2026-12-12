package com.kutuphane.dao.catalog;

import com.kutuphane.dao.BaseDao;
import com.kutuphane.model.catalog.Book;
import com.kutuphane.model.catalog.BookSearchResult;
import com.kutuphane.service.catalog.search.BookSearchContext;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Data access for books, including catalog search and copy summaries. */
public class BookDao extends BaseDao<BookSearchResult> {

    private static final String SEARCH_SELECT = "SELECT b.id, b.isbn, b.title, b.author, b.publisher, "
            + "b.publish_year, b.category, b.description, "
            + "COUNT(bc.id) AS total_copies, "
            + "SUM(CASE WHEN bc.status = 'ON_LOAN' THEN 1 ELSE 0 END) AS on_loan_copies, "
            + "SUM(CASE WHEN bc.status = 'AVAILABLE' THEN 1 ELSE 0 END) AS available_copies, "
            + "GROUP_CONCAT(DISTINCT bc.shelf_location ORDER BY bc.shelf_location SEPARATOR ', ') "
            + "AS shelf_locations "
            + "FROM books b LEFT JOIN book_copies bc ON bc.book_id = b.id ";

    private static final String GROUP_BY = " GROUP BY b.id, b.isbn, b.title, b.author, b.publisher, "
            + "b.publish_year, b.category, b.description";

    @Override
    protected String getTableName() {
        return "books";
    }

    @Override
    protected BookSearchResult mapRow(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setPublisher(rs.getString("publisher"));
        int publishYear = rs.getInt("publish_year");
        book.setPublishYear(rs.wasNull() ? null : publishYear);
        book.setCategory(rs.getString("category"));
        book.setDescription(rs.getString("description"));

        BookSearchResult result = new BookSearchResult();
        result.setBook(book);
        result.setTotalCopies(rs.getInt("total_copies"));
        result.setOnLoanCopies(rs.getInt("on_loan_copies"));
        result.setAvailableCopies(rs.getInt("available_copies"));
        result.setShelfLocations(rs.getString("shelf_locations"));
        return result;
    }

    /** Searches using the selected strategy and returns one aggregated row per book. */
    public List<BookSearchResult> search(BookSearchContext context, String text) {
        String sql = SEARCH_SELECT + "WHERE " + context.getWhereClause() + GROUP_BY + " ORDER BY b.title";
        return queryList(sql, context.search(text));
    }

    @Override
    public Optional<BookSearchResult> findById(int id) {
        String sql = SEARCH_SELECT + "WHERE b.id = ?" + GROUP_BY;
        return queryOne(sql, id);
    }

    public Optional<Book> findBookById(int id) {
        return findById(id).map(BookSearchResult::getBook);
    }

    @Override
    public List<BookSearchResult> findAll() {
        return queryList(SEARCH_SELECT + GROUP_BY + " ORDER BY b.title");
    }

    /** Inserts a book and writes the generated identifier back to the model. */
    public int insert(Book book) {
        int id = executeInsert("INSERT INTO books (isbn, title, author, publisher, publish_year, category, description) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                book.getIsbn(), book.getTitle(), book.getAuthor(), book.getPublisher(),
                book.getPublishYear(), book.getCategory(), book.getDescription());
        book.setId(id);
        return id;
    }

    public boolean update(Book book) {
        return executeUpdate("UPDATE books SET isbn = ?, title = ?, author = ?, publisher = ?, "
                        + "publish_year = ?, category = ?, description = ? WHERE id = ?",
                book.getIsbn(), book.getTitle(), book.getAuthor(), book.getPublisher(),
                book.getPublishYear(), book.getCategory(), book.getDescription(), book.getId()) > 0;
    }

    public boolean existsByIsbn(String normalizedIsbn, int excludedBookId) {
        return queryInt("SELECT COUNT(*) FROM books WHERE REPLACE(isbn, '-', '') = ? AND id <> ?",
                normalizedIsbn, excludedBookId) > 0;
    }

    public boolean hasCopies(int bookId) {
        return queryInt("SELECT COUNT(*) FROM book_copies WHERE book_id = ?", bookId) > 0;
    }
}

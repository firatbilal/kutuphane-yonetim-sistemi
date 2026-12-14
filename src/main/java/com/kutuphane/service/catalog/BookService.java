package com.kutuphane.service.catalog;

import com.kutuphane.dao.catalog.BookDao;
import com.kutuphane.exception.BusinessException;
import com.kutuphane.exception.DataAccessException;
import com.kutuphane.exception.ValidationException;
import com.kutuphane.model.catalog.Book;
import com.kutuphane.model.catalog.BookSearchResult;
import com.kutuphane.service.catalog.search.AuthorSearch;
import com.kutuphane.service.catalog.search.BookSearchContext;
import com.kutuphane.service.catalog.search.CategorySearch;
import com.kutuphane.service.catalog.search.IsbnSearch;
import com.kutuphane.service.catalog.search.SearchStrategy;
import com.kutuphane.service.catalog.search.TitleSearch;

import java.time.Year;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Catalog business rules for books. */
public class BookService {

    private final BookDao bookDao;
    private final Map<String, SearchStrategy> searchStrategies;

    public BookService() {
        this.bookDao = new BookDao();

        SearchStrategy title = new TitleSearch();
        SearchStrategy author = new AuthorSearch();
        SearchStrategy isbn = new IsbnSearch();
        SearchStrategy category = new CategorySearch();
        this.searchStrategies = Map.of(
                "başlık", title, "title", title,
                "yazar", author, "author", author,
                "isbn", isbn,
                "kategori", category, "category", category
        );
    }

    public Optional<Book> findById(int id) {
        return bookDao.findBookById(id);
    }

    public List<BookSearchResult> search(String criteria, String text) {
        if (criteria == null) {
            throw new ValidationException("Arama ölçütü seçilmelidir.");
        }
        SearchStrategy strategy = searchStrategies.get(criteria.trim().toLowerCase(Locale.ROOT));
        if (strategy == null) {
            throw new ValidationException("Geçersiz kitap arama ölçütü.");
        }
        return bookDao.search(new BookSearchContext(strategy), text == null ? "" : text.strip());
    }

    public int addBook(Book book) {
        normalizeAndValidate(book, 0);
        return bookDao.insert(book);
    }

    public boolean updateBook(Book book) {
        if (book == null || book.getId() <= 0 || bookDao.findBookById(book.getId()).isEmpty()) {
            throw new ValidationException("Güncellenecek kitap bulunamadı.");
        }
        normalizeAndValidate(book, book.getId());
        return bookDao.update(book);
    }

    public boolean deleteBook(int bookId) {
        if (bookDao.findBookById(bookId).isEmpty()) {
            return false;
        }
        if (bookDao.hasCopies(bookId)) {
            throw new BusinessException("Kopyaları bulunan kitap silinemez.");
        }
        try {
            return bookDao.deleteById(bookId);
        } catch (DataAccessException e) {
            if (e.isConstraintViolation()) {
                throw new BusinessException("Bu kitaba ait rezervasyon kayıtları olduğu için kitap silinemez.");
            }
            throw e;
        }
    }

    private void normalizeAndValidate(Book book, int excludedBookId) {
        if (book == null) {
            throw new ValidationException("Kitap bilgisi boş olamaz.");
        }

        String isbn = book.getIsbn() == null ? "" : book.getIsbn().trim().replace("-", "");
        if (!isbn.matches("(?:\\d{10}|\\d{13})")) {
            throw new ValidationException("ISBN yalnızca 10 veya 13 rakamdan oluşmalıdır.");
        }
        if (bookDao.existsByIsbn(isbn, excludedBookId)) {
            throw new ValidationException("Bu ISBN başka bir kitapta kayıtlı.");
        }

        book.setIsbn(isbn);
        book.setTitle(requireText(book.getTitle(), "Kitap başlığı"));
        book.setAuthor(requireText(book.getAuthor(), "Yazar"));
        book.setCategory(requireText(book.getCategory(), "Kategori"));

        if (book.getPublisher() != null) {
            book.setPublisher(book.getPublisher().trim());
        }
        if (book.getDescription() != null) {
            book.setDescription(book.getDescription().trim());
        }

        Integer publishYear = book.getPublishYear();
        if (publishYear != null && (publishYear < 1450 || publishYear > Year.now().getValue())) {
            throw new ValidationException("Yayın yılı 1450 ile içinde bulunulan yıl arasında olmalıdır.");
        }
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " zorunludur.");
        }
        return value.trim();
    }
}

package com.kutuphane.ui.catalog;

import com.kutuphane.app.SceneNavigator;
import com.kutuphane.app.ViewPaths;
import com.kutuphane.config.SessionManager;
import com.kutuphane.model.catalog.Book;
import com.kutuphane.model.catalog.BookSearchResult;
import com.kutuphane.service.catalog.BookService;
import com.kutuphane.util.AlertUtil;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class BookManagementController {

    @FXML private TableView<BookSearchResult> booksTable;
    @FXML private TableColumn<BookSearchResult, String> titleColumn;
    @FXML private TableColumn<BookSearchResult, String> authorColumn;
    @FXML private TableColumn<BookSearchResult, String> isbnColumn;
    @FXML private TableColumn<BookSearchResult, String> categoryColumn;
    @FXML private TableColumn<BookSearchResult, Number> totalColumn;
    @FXML private TableColumn<BookSearchResult, Number> availableColumn;

    private final BookService bookService = new BookService();

    @FXML
    private void initialize() {
        SessionManager.getInstance().requireStaff();
        titleColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getBook().getTitle()));
        authorColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getBook().getAuthor()));
        isbnColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getBook().getIsbn()));
        categoryColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getBook().getCategory()));
        totalColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getTotalCopies()));
        availableColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getAvailableCopies()));
        refreshBooks();
    }

    @FXML
    private void refreshBooks() {
        try {
            booksTable.setItems(FXCollections.observableArrayList(bookService.search("title", "")));
        } catch (RuntimeException e) {
            AlertUtil.showException(e);
        }
    }

    @FXML
    private void showDetails() {
        BookSearchResult result = booksTable.getSelectionModel().getSelectedItem();
        if (result == null) {
            AlertUtil.warning("Önce listeden bir kitap seçin.");
            return;
        }
        var book = result.getBook();
        AlertUtil.info("Başlık: " + book.getTitle()
                + "\nYazar: " + book.getAuthor()
                + "\nISBN: " + book.getIsbn()
                + "\nKategori: " + book.getCategory()
                + "\nToplam kopya: " + result.getTotalCopies()
                + "\nÖdünçte: " + result.getOnLoanCopies()
                + "\nUygun: " + result.getAvailableCopies());
    }

    @FXML
    private void addBook() {
        BookFormController controller = SceneNavigator.getInstance().openDialog(
                ViewPaths.BOOK_FORM, "Yeni kitap", form -> form.setBook(null));
        if (controller != null && controller.isSaved()) {
            refreshBooks();
        }
    }

    @FXML
    private void editSelected() {
        BookSearchResult selected = booksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.warning("Düzenlemek için bir kitap seçin.");
            return;
        }
        try {
            bookService.findById(selected.getBook().getId()).ifPresentOrElse(
                    this::openEditDialog,
                    () -> AlertUtil.warning("Düzenlenecek kitap bulunamadı."));
        } catch (RuntimeException e) {
            AlertUtil.showException(e);
        }
    }

    private void openEditDialog(Book book) {
        BookFormController controller = SceneNavigator.getInstance().openDialog(
                ViewPaths.BOOK_FORM, "Kitabı düzenle", form -> form.setBook(book));
        if (controller != null && controller.isSaved()) {
            refreshBooks();
        }
    }

    @FXML
    private void deleteSelected() {
        BookSearchResult selected = booksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.warning("Silmek için bir kitap seçin.");
            return;
        }
        String title = selected.getBook().getTitle();
        if (!AlertUtil.confirm("'" + title + "' kitabını silmek istiyor musunuz?")) {
            return;
        }
        try {
            bookService.deleteBook(selected.getBook().getId());
            refreshBooks();
            AlertUtil.info("Kitap silindi.");
        } catch (RuntimeException e) {
            AlertUtil.showException(e);
        }
    }
}

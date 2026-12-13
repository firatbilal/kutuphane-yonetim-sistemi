package com.kutuphane.ui.catalog;

import com.kutuphane.config.SessionManager;
import com.kutuphane.exception.BusinessException;
import com.kutuphane.exception.DataAccessException;
import com.kutuphane.service.circulation.ReservationService;
import com.kutuphane.ui.circulation.NotificationsViewController;
import javafx.scene.control.Button;
import com.kutuphane.model.catalog.BookCopy;
import com.kutuphane.model.catalog.BookSearchResult;
import com.kutuphane.service.catalog.BookService;
import com.kutuphane.service.catalog.CopyService;
import com.kutuphane.service.catalog.search.AuthorSearch;
import com.kutuphane.service.catalog.search.CategorySearch;
import com.kutuphane.service.catalog.search.IsbnSearch;
import com.kutuphane.service.catalog.search.SearchStrategy;
import com.kutuphane.service.catalog.search.TitleSearch;
import com.kutuphane.util.AlertUtil;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.util.List;

public class BookSearchController {
    @FXML private Button reserveButton;

    @FXML private ComboBox<SearchStrategy> criteriaCombo;
    @FXML private TextField textField;
    @FXML private TableView<BookSearchResult> resultsTable;
    @FXML private TableColumn<BookSearchResult, String> titleColumn;
    @FXML private TableColumn<BookSearchResult, String> authorColumn;
    @FXML private TableColumn<BookSearchResult, String> isbnColumn;
    @FXML private TableColumn<BookSearchResult, String> categoryColumn;
    @FXML private TableColumn<BookSearchResult, Number> totalCopiesColumn;
    @FXML private TableColumn<BookSearchResult, Number> onLoanCopiesColumn;
    @FXML private TableColumn<BookSearchResult, Number> availableCopiesColumn;
    @FXML private TableColumn<BookSearchResult, String> shelfColumn;

    private final BookService bookService = new BookService();
    private final CopyService copyService = new CopyService();

    @FXML
    private void initialize() {
        SessionManager.getInstance().requireLogin();
        reserveButton.setVisible(!SessionManager.getInstance().isStaff());
        reserveButton.managedProperty().bind(reserveButton.visibleProperty());
        reserveButton.disableProperty().bind(resultsTable.getSelectionModel().selectedItemProperty().isNull());
        criteriaCombo.setItems(FXCollections.observableArrayList(
                new TitleSearch(), new AuthorSearch(), new IsbnSearch(), new CategorySearch()));
        criteriaCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(SearchStrategy strategy) {
                return strategy == null ? "" : strategy.getDisplayName();
            }

            @Override
            public SearchStrategy fromString(String value) {
                return null;
            }
        });
        criteriaCombo.getSelectionModel().selectFirst();

        titleColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getBook().getTitle()));
        authorColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getBook().getAuthor()));
        isbnColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getBook().getIsbn()));
        categoryColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getBook().getCategory()));
        totalCopiesColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getTotalCopies()));
        onLoanCopiesColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getOnLoanCopies()));
        availableCopiesColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getAvailableCopies()));
        shelfColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue().getShelfLocations() == null ? "—" : cell.getValue().getShelfLocations()));
    }

    @FXML
    private void reserve() {
        var result = resultsTable.getSelectionModel().getSelectedItem();
        if (result == null || SessionManager.getInstance().isStaff()) return;
        try {
            int memberId = SessionManager.getInstance().requireLogin().getId();
            new ReservationService().createReservation(memberId, result.getBook().getId());
            resultsTable.fireEvent(new javafx.event.Event(NotificationsViewController.UNREAD_CHANGED));
            AlertUtil.info("Rezervasyon sıraya alındı. Sıranızı Rezervasyonlarım ekranından izleyebilirsiniz.");
        } catch (BusinessException e) {
            AlertUtil.error(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.error(AlertUtil.friendlyMessage(e));
        }
    }

    @FXML
    private void handleSearch() {
        SearchStrategy strategy = criteriaCombo.getValue();
        if (strategy == null) {
            AlertUtil.warning("Arama ölçütü seçin.");
            return;
        }
        try {
            resultsTable.setItems(FXCollections.observableArrayList(
                    bookService.search(strategy.getDisplayName(), textField.getText())));
        } catch (RuntimeException e) {
            AlertUtil.showException(e);
        }
    }

    @FXML
    private void showBookDetails() {
        BookSearchResult result = resultsTable.getSelectionModel().getSelectedItem();
        if (result == null) {
            AlertUtil.warning("Önce listeden bir kitap seçin.");
            return;
        }
        var book = result.getBook();
        AlertUtil.info("Başlık: " + book.getTitle()
                + "\nYazar: " + book.getAuthor()
                + "\nISBN: " + book.getIsbn()
                + "\nYayınevi: " + valueOrDash(book.getPublisher())
                + "\nYayın yılı: " + (book.getPublishYear() == null ? "—" : book.getPublishYear())
                + "\nKategori: " + book.getCategory()
                + "\nAçıklama: " + valueOrDash(book.getDescription()));
    }

    @FXML
    private void showCopyDetails() {
        BookSearchResult result = resultsTable.getSelectionModel().getSelectedItem();
        if (result == null) {
            AlertUtil.warning("Önce listeden bir kitap seçin.");
            return;
        }
        try {
            List<BookCopy> copies = copyService.findAvailableCopies(result.getBook().getId());
            if (copies.isEmpty()) {
                AlertUtil.info("Bu kitap için şu anda uygun kopya yok.");
                return;
            }
            String details = copies.stream()
                    .map(copy -> copy.getBarcode() + " — Raf: " + valueOrDash(copy.getShelfLocation()))
                    .reduce((left, right) -> left + "\n" + right)
                    .orElse("");
            AlertUtil.info("Uygun kopyalar:\n" + details);
        } catch (RuntimeException e) {
            AlertUtil.showException(e);
        }
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }
}

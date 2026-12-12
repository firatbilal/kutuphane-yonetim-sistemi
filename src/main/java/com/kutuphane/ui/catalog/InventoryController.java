package com.kutuphane.ui.catalog;

import com.kutuphane.config.SessionManager;
import com.kutuphane.model.catalog.BookCopy;
import com.kutuphane.model.catalog.BookSearchResult;
import com.kutuphane.model.catalog.state.CopyStatus;
import com.kutuphane.service.catalog.BookService;
import com.kutuphane.service.catalog.CopyService;
import com.kutuphane.util.AlertUtil;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.util.List;
import java.util.function.IntConsumer;

public class InventoryController {

    @FXML private TextField bookFilterField;
    @FXML private ComboBox<BookSearchResult> bookCombo;
    @FXML private TextField quantityField;
    @FXML private TextField shelfField;
    @FXML private TextField barcodeField;
    @FXML private TableView<BookCopy> copiesTable;
    @FXML private TableColumn<BookCopy, String> barcodeColumn;
    @FXML private TableColumn<BookCopy, String> statusColumn;
    @FXML private TableColumn<BookCopy, String> shelfColumn;
    @FXML private TextField shelfEditField;
    @FXML private Button lendButton;
    @FXML private Button giveBackButton;
    @FXML private Button reserveButton;
    @FXML private Button releaseButton;
    @FXML private Button damagedButton;
    @FXML private Button lostButton;
    @FXML private Button restoreButton;

    private final BookService bookService = new BookService();
    private final CopyService copyService = new CopyService();

    @FXML
    private void initialize() {
        SessionManager.getInstance().requireStaff();
        barcodeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getBarcode()));
        statusColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getStatus()));
        shelfColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getShelfLocation()));
        bookCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(BookSearchResult result) {
                return result == null ? "" : result.getBook().getTitle() + " (" + result.getBook().getId() + ")";
            }

            @Override
            public BookSearchResult fromString(String value) {
                return null;
            }
        });
        bookCombo.getSelectionModel().selectedItemProperty().addListener(
                (observable, previous, selected) -> updateCopyActionAvailability());
        copiesTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, previous, selected) -> updateCopyActionAvailability());
        updateCopyActionAvailability();
        loadBooks();
    }

    @FXML
    private void loadBooks() {
        try {
            String text = bookFilterField.getText() == null ? "" : bookFilterField.getText().trim();
            List<BookSearchResult> results = bookService.search("title", text);
            bookCombo.setItems(FXCollections.observableArrayList(results));
        } catch (RuntimeException e) {
            AlertUtil.showException(e);
        }
    }

    @FXML
    private void loadCopies() {
        BookSearchResult selectedBook = bookCombo.getValue();
        if (selectedBook == null) {
            AlertUtil.warning("Önce bir kitap seçin.");
            return;
        }
        try {
            copiesTable.setItems(FXCollections.observableArrayList(
                    copyService.findByBookId(selectedBook.getBook().getId())));
        } catch (RuntimeException e) {
            AlertUtil.showException(e);
        }
    }

    @FXML
    private void addCopies() {
        BookSearchResult selectedBook = bookCombo.getValue();
        if (selectedBook == null) {
            AlertUtil.warning("Kopya eklemek için önce kitap seçin.");
            return;
        }
        try {
            int quantity = Integer.parseInt(quantityField.getText().trim());
            copyService.addCopies(selectedBook.getBook().getId(), quantity, shelfField.getText());
            quantityField.clear();
            loadCopies();
            AlertUtil.info("Kopyalar eklendi.");
        } catch (NumberFormatException e) {
            AlertUtil.warning("Adet alanına geçerli bir tam sayı girin.");
        } catch (RuntimeException e) {
            AlertUtil.showException(e);
        }
    }

    @FXML
    private void findByBarcode() {
        String barcode = barcodeField.getText() == null ? "" : barcodeField.getText().trim();
        if (barcode.isEmpty()) {
            AlertUtil.warning("Aramak için barkod girin.");
            return;
        }
        try {
            copyService.findByBarcode(barcode).ifPresentOrElse(
                    copy -> copiesTable.setItems(FXCollections.observableArrayList(copy)),
                    () -> AlertUtil.info("Bu barkodla eşleşen kopya bulunamadı."));
        } catch (RuntimeException e) {
            AlertUtil.showException(e);
        }
    }

    @FXML
    private void updateShelf() {
        BookCopy selected = selectedCopy();
        if (selected == null) {
            AlertUtil.warning("Rafını güncellemek için bir kopya seçin.");
            return;
        }
        try {
            selected.setShelfLocation(shelfEditField.getText());
            copyService.updateCopy(selected);
            replaceSelectedWithLatest(selected.getId());
            AlertUtil.info("Raf bilgisi güncellendi.");
        } catch (RuntimeException e) {
            AlertUtil.showException(e);
        }
    }

    @FXML private void lend() { performTransition(copyService::lend); }
    @FXML private void giveBack() { performTransition(copyService::giveBack); }
    @FXML private void reserve() { performTransition(copyService::reserve); }
    @FXML private void releaseReservation() { performTransition(copyService::releaseReservation); }
    @FXML private void markDamaged() { performTransition(copyService::markDamaged); }
    @FXML private void markLost() { performTransition(copyService::markLost); }
    @FXML private void restore() { performTransition(copyService::restore); }

    private void performTransition(IntConsumer operation) {
        BookCopy selected = selectedCopy();
        if (selected == null) {
            AlertUtil.warning("Durum işlemi için bir kopya seçin.");
            return;
        }
        try {
            operation.accept(selected.getId());
            replaceSelectedWithLatest(selected.getId());
        } catch (RuntimeException e) {
            AlertUtil.showException(e);
        }
    }

    private void replaceSelectedWithLatest(int copyId) {
        copyService.findById(copyId).ifPresent(copy -> {
            copiesTable.getItems().set(copiesTable.getSelectionModel().getSelectedIndex(), copy);
            copiesTable.getSelectionModel().select(copy);
            shelfEditField.setText(copy.getShelfLocation());
        });
    }

    private BookCopy selectedCopy() {
        return copiesTable.getSelectionModel().getSelectedItem();
    }

    private void updateCopyActionAvailability() {
        BookCopy copy = selectedCopy();
        boolean hasCopy = copy != null;
        CopyStatus status = hasCopy ? copy.getState().getStatus() : null;

        lendButton.setDisable(!hasCopy || (status != CopyStatus.AVAILABLE && status != CopyStatus.RESERVED));
        giveBackButton.setDisable(!hasCopy || status != CopyStatus.ON_LOAN);
        reserveButton.setDisable(!hasCopy || status != CopyStatus.AVAILABLE);
        releaseButton.setDisable(!hasCopy || status != CopyStatus.RESERVED);
        damagedButton.setDisable(!hasCopy || (status != CopyStatus.AVAILABLE
                && status != CopyStatus.ON_LOAN && status != CopyStatus.RESERVED));
        lostButton.setDisable(!hasCopy || (status != CopyStatus.AVAILABLE
                && status != CopyStatus.ON_LOAN && status != CopyStatus.RESERVED));
        restoreButton.setDisable(!hasCopy || (status != CopyStatus.LOST && status != CopyStatus.DAMAGED));
    }
}

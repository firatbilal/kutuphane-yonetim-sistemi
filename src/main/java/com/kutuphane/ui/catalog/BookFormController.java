package com.kutuphane.ui.catalog;

import com.kutuphane.config.SessionManager;
import com.kutuphane.exception.ValidationException;
import com.kutuphane.model.catalog.Book;
import com.kutuphane.service.catalog.BookService;
import com.kutuphane.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Window;

public class BookFormController {

    @FXML private Label formTitle;
    @FXML private TextField isbnField;
    @FXML private TextField titleField;
    @FXML private TextField authorField;
    @FXML private TextField publisherField;
    @FXML private TextField publishYearField;
    @FXML private TextField categoryField;
    @FXML private TextArea descriptionArea;

    private final BookService bookService = new BookService();
    private Book editingBook;
    private boolean saved;

    @FXML
    private void initialize() {
        SessionManager.getInstance().requireStaff();
    }

    public void setBook(Book book) {
        editingBook = book;
        if (book == null) {
            formTitle.setText("Yeni Kitap");
            return;
        }
        formTitle.setText("Kitabı Düzenle");
        isbnField.setText(book.getIsbn());
        titleField.setText(book.getTitle());
        authorField.setText(book.getAuthor());
        publisherField.setText(book.getPublisher());
        publishYearField.setText(book.getPublishYear() == null ? "" : book.getPublishYear().toString());
        categoryField.setText(book.getCategory());
        descriptionArea.setText(book.getDescription());
    }

    public boolean isSaved() {
        return saved;
    }

    @FXML
    private void save() {
        try {
            Book book = editingBook == null ? new Book() : editingBook;
            book.setIsbn(isbnField.getText());
            book.setTitle(titleField.getText());
            book.setAuthor(authorField.getText());
            book.setPublisher(publisherField.getText());
            book.setPublishYear(parsePublishYear(publishYearField.getText()));
            book.setCategory(categoryField.getText());
            book.setDescription(descriptionArea.getText());

            if (editingBook == null) {
                bookService.addBook(book);
            } else {
                bookService.updateBook(book);
            }
            saved = true;
            close();
        } catch (RuntimeException e) {
            AlertUtil.showException(e);
        }
    }

    @FXML
    private void cancel() {
        close();
    }

    private Integer parsePublishYear(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Yayın yılı tam sayı olmalıdır.");
        }
    }

    private void close() {
        Window window = isbnField.getScene().getWindow();
        window.hide();
    }
}

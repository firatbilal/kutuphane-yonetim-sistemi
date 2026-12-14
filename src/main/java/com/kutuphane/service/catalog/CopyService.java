package com.kutuphane.service.catalog;

import com.kutuphane.config.SessionManager;
import com.kutuphane.dao.catalog.BookCopyDao;
import com.kutuphane.dao.catalog.BookDao;
import com.kutuphane.exception.BusinessException;
import com.kutuphane.exception.ValidationException;
import com.kutuphane.model.catalog.BookCopy;
import com.kutuphane.model.catalog.state.AvailableState;
import com.kutuphane.model.catalog.state.CopyStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Catalog business rules for physical copies and their state transitions. */
public class CopyService {

    private final BookCopyDao copyDao;
    private final BookDao bookDao;

    public CopyService() {
        this.copyDao = new BookCopyDao();
        this.bookDao = new BookDao();
    }

    public Optional<BookCopy> findById(int id) {
        return copyDao.findById(id);
    }

    public Optional<BookCopy> findByBarcode(String barcode) {
        return copyDao.findByBarcode(barcode);
    }

    public List<BookCopy> findByBookId(int bookId) {
        return copyDao.findByBookId(bookId);
    }

    public List<BookCopy> findAvailableCopies(int bookId) {
        return copyDao.findAvailableByBookId(bookId);
    }

    public int addCopy(BookCopy copy) {
        if (copy == null) {
            throw new ValidationException("Kopya bilgisi boş olamaz.");
        }
        validateBookExists(copy.getBookId());
        copy.setBarcode(requireBarcode(copy.getBarcode()));
        ensureBarcodeAvailable(copy.getBarcode(), 0);
        copy.setState(new AvailableState());
        return copyDao.insert(copy);
    }

    /** Adds the requested number of copies with sequential bookId-number barcodes. */
    public List<BookCopy> addCopies(int bookId, int quantity, String shelfLocation) {
        validateBookExists(bookId);
        if (quantity <= 0) {
            throw new ValidationException("Eklenecek kopya adedi pozitif olmalıdır.");
        }

        int sequence = copyDao.nextBarcodeSequence(bookId);
        List<BookCopy> copies = new ArrayList<>(quantity);
        for (int i = 0; i < quantity; i++) {
            BookCopy copy = new BookCopy();
            copy.setBookId(bookId);
            copy.setBarcode(bookId + "-" + (sequence + i));
            copy.setShelfLocation(shelfLocation == null ? null : shelfLocation.trim());
            copyDao.insert(copy);
            copies.add(copy);
        }
        return copies;
    }

    public boolean updateCopy(BookCopy copy) {
        if (copy == null || copy.getId() <= 0) {
            throw new ValidationException("Güncellenecek kopya bilgisi geçersiz.");
        }
        BookCopy existing = requireCopy(copy.getId());
        validateBookExists(copy.getBookId());
        copy.setBarcode(requireBarcode(copy.getBarcode()));
        ensureBarcodeAvailable(copy.getBarcode(), copy.getId());

        // Status is preserved here; status changes must go through State transitions.
        copy.setState(existing.getState());
        if (copy.getShelfLocation() != null) {
            copy.setShelfLocation(copy.getShelfLocation().trim());
        }
        return copyDao.update(copy);
    }

    public boolean deleteCopy(int copyId) {
        BookCopy copy = requireCopy(copyId);
        CopyStatus status = copy.getState().getStatus();
        if (status == CopyStatus.ON_LOAN || status == CopyStatus.RESERVED) {
            throw new BusinessException("Ödünçteki veya rezerve edilmiş kopya silinemez.");
        }
        if (copyDao.hasLoanHistory(copyId)) {
            throw new BusinessException("Ödünç geçmişi bulunan kopya silinemez.");
        }
        if (copyDao.hasActiveReservation(copyId)) {
            throw new BusinessException("Aktif rezervasyona bağlı kopya silinemez.");
        }
        return copyDao.deleteById(copyId);
    }

    public void lend(int copyId) {
        transition(copyId, BookCopy::lend);
    }

    public void giveBack(int copyId) {
        transition(copyId, BookCopy::giveBack);
    }

    public void reserve(int copyId) {
        transition(copyId, BookCopy::reserve);
    }

    public void releaseReservation(int copyId) {
        transition(copyId, BookCopy::releaseReservation);
    }

    public void markDamaged(int copyId) {
        transition(copyId, BookCopy::markDamaged);
    }

    public void markLost(int copyId) {
        transition(copyId, BookCopy::markLost);
    }

    public void restore(int copyId) {
        transition(copyId, BookCopy::restore);
    }

    /** Envanter ekranı: yalnızca raftaki (AVAILABLE) kopya hasarlı işaretlenebilir. */
    public void markDamagedOnShelf(int copyId) {
        requireOnShelf(copyId);
        markDamaged(copyId);
    }

    /** Envanter ekranı: yalnızca raftaki (AVAILABLE) kopya kayıp işaretlenebilir. */
    public void markLostOnShelf(int copyId) {
        requireOnShelf(copyId);
        markLost(copyId);
    }

    /** Envanter ekranı: hasarlı/kayıp kopyayı rafa döndürür. */
    public void restoreToShelf(int copyId) {
        SessionManager.getInstance().requireStaff();
        restore(copyId);
    }

    // Ödünçteki kopya iade ekranından, ayrılmış kopya rezervasyon ekranından işlenmeli;
    // aksi hâlde ödünç/rezervasyon kaydı açık kalır.
    private void requireOnShelf(int copyId) {
        SessionManager.getInstance().requireStaff();
        CopyStatus status = requireCopy(copyId).getState().getStatus();
        if (status == CopyStatus.ON_LOAN) {
            throw new BusinessException("Ödünçteki kopya için önce İade Al ekranını kullanın (gerekirse \"Hasarlı iade\" seçin).");
        }
        if (status == CopyStatus.RESERVED) {
            throw new BusinessException("Bu kopya bir üyeye ayrılmış. Önce Rezervasyonlar ekranından rezervasyonu iptal edin.");
        }
    }

    private void transition(int copyId, CopyTransition operation) {
        BookCopy copy = requireCopy(copyId);
        operation.apply(copy);
        if (!copyDao.update(copy)) {
            throw new BusinessException("Kopya durumu veritabanına kaydedilemedi.");
        }
    }

    private BookCopy requireCopy(int copyId) {
        return copyDao.findById(copyId)
                .orElseThrow(() -> new ValidationException("Kopya bulunamadı."));
    }

    private void validateBookExists(int bookId) {
        if (bookDao.findBookById(bookId).isEmpty()) {
            throw new ValidationException("Kopyanın bağlı olduğu kitap bulunamadı.");
        }
    }

    private String requireBarcode(String barcode) {
        if (barcode == null || barcode.trim().isEmpty()) {
            throw new ValidationException("Barkod zorunludur.");
        }
        return barcode.trim();
    }

    private void ensureBarcodeAvailable(String barcode, int excludedCopyId) {
        Optional<BookCopy> existing = copyDao.findByBarcode(barcode);
        if (existing.isPresent() && existing.get().getId() != excludedCopyId) {
            throw new ValidationException("Bu barkod başka bir kopyada kayıtlı.");
        }
    }

    @FunctionalInterface
    private interface CopyTransition {
        void apply(BookCopy copy);
    }
}

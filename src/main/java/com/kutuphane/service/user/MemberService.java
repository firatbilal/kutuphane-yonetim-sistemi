package com.kutuphane.service.user;

import com.kutuphane.config.SessionManager;
import com.kutuphane.dao.user.UserDao;
import com.kutuphane.exception.BusinessException;
import com.kutuphane.exception.DataAccessException;
import com.kutuphane.factory.UserFactory;
import com.kutuphane.model.user.Member;
import com.kutuphane.model.user.Role;
import com.kutuphane.model.user.User;
import com.kutuphane.model.circulation.ReservationStatus;
import com.kutuphane.service.circulation.LoanService;
import com.kutuphane.service.circulation.ReservationService;
import com.kutuphane.util.PasswordHasher;
import com.kutuphane.util.Validators;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Üye işlemleri: ekleme, listeleme, arama, güncelleme, pasifleştirme, silme (CRUD)
 * ve üyenin kendi iletişim bilgilerini güncellemesi.
 *
 * Fırat ve Akif de bu sınıfın findById ve search metotlarını kullanır.
 */
public class MemberService {

    private final UserDao userDao = new UserDao();
    private final LoanService loanService = new LoanService();

    // ------------------------------------------------------------------
    // READ (okuma)
    // ------------------------------------------------------------------

    /** id'si verilen üye. Kayıt yoksa veya personelse boş döner. */
    public Optional<Member> findById(int id) {
        return userDao.findById(id)
                .filter(user -> user instanceof Member)
                .map(user -> (Member) user);
    }

    /** Tüm üyeler (aktif ve pasif), numaraya göre sıralı. */
    public List<Member> findAll() {
        return toMembers(userDao.findByRole(Role.MEMBER));
    }

    /** Ad, soyad veya numaraya göre arama. Arama kutusu boşsa tüm üyeler. */
    public List<Member> search(String text) {
        if (text == null || text.isBlank()) {
            return findAll();
        }
        return toMembers(userDao.searchByRole(Role.MEMBER, text.trim()));
    }

    // ------------------------------------------------------------------
    // CREATE (ekleme) - yalnızca personel
    // ------------------------------------------------------------------

    public Member createMember(String firstName, String lastName, String username,
                               String email, String phone, String password) {
        SessionManager.getInstance().requireStaff();

        String cleanFirstName = Validators.requireText(firstName, "Ad", 50);
        String cleanLastName = Validators.requireText(lastName, "Soyad", 50);
        String cleanUsername = Validators.requireUsername(username);
        String cleanEmail = Validators.requireEmail(email);
        String cleanPhone = Validators.normalizePhone(phone);
        Validators.requirePassword(password);
        ensureUnique(cleanUsername, cleanEmail, 0);

        // FACTORY: doğru türde nesne + sıradaki üye numarası (ör. U0004)
        Member member = (Member) UserFactory.createNew(Role.MEMBER, userDao.nextSequence(Role.MEMBER));
        member.setFirstName(cleanFirstName);
        member.setLastName(cleanLastName);
        member.setUsername(cleanUsername);
        member.setEmail(cleanEmail);
        member.setPhone(cleanPhone);
        member.setPasswordHash(PasswordHasher.hash(password));

        userDao.insert(member);
        return member;
    }

    // ------------------------------------------------------------------
    // UPDATE (güncelleme)
    // ------------------------------------------------------------------

    /** Personelin üye bilgilerini güncellemesi. newPassword boşsa şifre değişmez. */
    public Member updateMember(int memberId, String firstName, String lastName, String username,
                               String email, String phone, String newPassword) {
        SessionManager.getInstance().requireStaff();
        Member member = findById(memberId)
                .orElseThrow(() -> new BusinessException("Üye bulunamadı."));

        String cleanFirstName = Validators.requireText(firstName, "Ad", 50);
        String cleanLastName = Validators.requireText(lastName, "Soyad", 50);
        String cleanUsername = Validators.requireUsername(username);
        String cleanEmail = Validators.requireEmail(email);
        String cleanPhone = Validators.normalizePhone(phone);
        ensureUnique(cleanUsername, cleanEmail, memberId);

        member.setFirstName(cleanFirstName);
        member.setLastName(cleanLastName);
        member.setUsername(cleanUsername);
        member.setEmail(cleanEmail);
        member.setPhone(cleanPhone);
        userDao.update(member);

        if (newPassword != null && !newPassword.isEmpty()) {
            Validators.requirePassword(newPassword);
            String hash = PasswordHasher.hash(newPassword);
            userDao.updatePassword(memberId, hash);
            member.setPasswordHash(hash);
        }
        return member;
    }

    /** Giriş yapmış kullanıcının KENDİ e-posta ve telefonunu güncellemesi. */
    public void updateOwnContactInfo(String email, String phone) {
        User currentUser = SessionManager.getInstance().requireLogin();
        String cleanEmail = Validators.requireEmail(email);
        String cleanPhone = Validators.normalizePhone(phone);
        if (userDao.existsByEmail(cleanEmail, currentUser.getId())) {
            throw new BusinessException("Bu e-posta adresi başka bir kullanıcıya ait.");
        }
        // Yalnızca oturumdaki kullanıcının id'si kullanılır: kimse başkasının bilgisini değiştiremez.
        userDao.updateContact(currentUser.getId(), cleanEmail, cleanPhone);
        currentUser.setEmail(cleanEmail);
        currentUser.setPhone(cleanPhone);
    }

    /** Üyeyi pasifleştirir: kayıt silinmez ama üye giriş yapamaz. */
    public void deactivate(int memberId) {
        SessionManager.getInstance().requireStaff();
        Member member = findById(memberId)
                .orElseThrow(() -> new BusinessException("Üye bulunamadı."));
        ensureNoOpenLoans(member);
        ensureNoActiveReservations(member);
        userDao.setActive(memberId, false);
    }

    /** Pasif üyeyi yeniden aktif yapar. */
    public void activate(int memberId) {
        SessionManager.getInstance().requireStaff();
        findById(memberId).orElseThrow(() -> new BusinessException("Üye bulunamadı."));
        userDao.setActive(memberId, true);
    }

    // ------------------------------------------------------------------
    // DELETE (silme)
    // ------------------------------------------------------------------

    /**
     * Üyeyi kalıcı olarak siler.
     * Elinde kitap veya ödenmemiş cezası olan üye silinemez.
     * Geçmiş ödünç/rezervasyon kaydı olan üyeyi veritabanı (yabancı anahtar) silmeye izin vermez;
     * bu durumda kullanıcıya pasifleştirmesi önerilir.
     */
    public void deleteMember(int memberId) {
        SessionManager.getInstance().requireStaff();
        Member member = findById(memberId)
                .orElseThrow(() -> new BusinessException("Üye bulunamadı."));
        ensureNoOpenLoans(member);
        try {
            userDao.deleteById(memberId);
        } catch (DataAccessException e) {
            if (e.isConstraintViolation()) {
                throw new BusinessException("Bu üyenin geçmiş ödünç veya rezervasyon kayıtları olduğu için "
                        + "silinemez. Bunun yerine üyeyi pasifleştirebilirsiniz.");
            }
            throw e;
        }
    }

    // ------------------------------------------------------------------
    // Yardımcı metotlar
    // ------------------------------------------------------------------

    private void ensureUnique(String username, String email, int excludeId) {
        if (userDao.existsByUsername(username, excludeId)) {
            throw new BusinessException("'" + username + "' kullanıcı adı başka bir kullanıcıya ait.");
        }
        if (userDao.existsByEmail(email, excludeId)) {
            throw new BusinessException("'" + email + "' e-posta adresi başka bir kullanıcıya ait.");
        }
    }

    /** Akif'in LoanService'ine sorar: üyenin elinde kitap veya ödenmemiş ceza var mı? */
    private void ensureNoOpenLoans(Member member) {
        int activeLoans = loanService.countActiveLoans(member.getId());
        if (activeLoans > 0) {
            throw new BusinessException(member.getFullName() + " adlı üyenin iade etmediği " + activeLoans
                    + " kitap var. Önce kitapların iade edilmesi gerekir.");
        }
        BigDecimal unpaidFine = loanService.getUnpaidFineTotal(member.getId());
        if (unpaidFine.compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException(member.getFullName() + " adlı üyenin ödenmemiş "
                    + unpaidFine.toPlainString() + " TL cezası var.");
        }
    }

    /**
     * Pasif üye giriş yapamaz; bekleyen rezervasyonu kalırsa kitabın sırasını sonsuza kadar tutar
     * ve diğer üyeler o kitabı alamaz. Bu yüzden önce rezervasyonların iptal edilmesi istenir.
     */
    private void ensureNoActiveReservations(Member member) {
        long active = new ReservationService().list(member.getId()).stream()
                .filter(r -> r.getStatus() == ReservationStatus.WAITING || r.getStatus() == ReservationStatus.READY)
                .count();
        if (active > 0) {
            throw new BusinessException(member.getFullName() + " adlı üyenin " + active
                    + " aktif rezervasyonu var. Önce Rezervasyonlar ekranından iptal edin.");
        }
    }

    private List<Member> toMembers(List<User> users) {
        return users.stream()
                .filter(user -> user instanceof Member)
                .map(user -> (Member) user)
                .toList();
    }
}

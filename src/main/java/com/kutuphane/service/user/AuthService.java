package com.kutuphane.service.user;

import com.kutuphane.config.SessionManager;
import com.kutuphane.dao.user.UserDao;
import com.kutuphane.exception.BusinessException;
import com.kutuphane.exception.ValidationException;
import com.kutuphane.model.user.User;
import com.kutuphane.util.PasswordHasher;
import com.kutuphane.util.Validators;

/**
 * Giriş, çıkış ve şifre değiştirme işlemleri.
 *
 * Katmanlı mimari: ekran (controller) -> servis -> DAO -> veritabanı.
 * İş kuralları (şifre doğru mu, hesap aktif mi?) ekranda değil burada yazılır.
 */
public class AuthService {

    private final UserDao userDao = new UserDao();

    /**
     * Kullanıcı adı, e-posta veya kullanıcı numarası + şifre ile giriş yapar.
     * Başarılıysa kullanıcıyı oturuma (SessionManager) kaydeder ve döndürür.
     */
    public User login(String loginText, String password) {
        String login = Validators.requireText(loginText, "Kullanıcı adı / e-posta / numara", 100);
        if (password == null || password.isEmpty()) {
            throw new ValidationException("Şifre boş bırakılamaz.");
        }

        User user = userDao.findByLogin(login).orElse(null);
        // Güvenlik: kullanıcı adının mı şifrenin mi yanlış olduğunu söylemeyiz.
        if (user == null || !PasswordHasher.matches(password, user.getPasswordHash())) {
            throw new BusinessException("Kullanıcı bilgileri hatalı.");
        }
        if (!user.isActive()) {
            throw new BusinessException("Hesabınız pasif durumda. Lütfen kütüphane personeline başvurun.");
        }

        SessionManager.getInstance().login(user);
        return user;
    }

    public void logout() {
        SessionManager.getInstance().logout();
    }

    /** Giriş yapmış kullanıcının kendi şifresini değiştirmesi. */
    public void changePassword(String currentPassword, String newPassword, String newPasswordRepeat) {
        User user = SessionManager.getInstance().requireLogin();
        if (!PasswordHasher.matches(currentPassword, user.getPasswordHash())) {
            throw new BusinessException("Mevcut şifreniz hatalı.");
        }
        Validators.requirePassword(newPassword);
        if (!newPassword.equals(newPasswordRepeat)) {
            throw new ValidationException("Yeni şifre ile tekrarı aynı değil.");
        }
        String newHash = PasswordHasher.hash(newPassword);
        userDao.updatePassword(user.getId(), newHash);
        user.setPasswordHash(newHash);
    }
}

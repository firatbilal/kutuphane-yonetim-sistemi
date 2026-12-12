package com.kutuphane.config;

import com.kutuphane.exception.AuthorizationException;
import com.kutuphane.model.user.Role;
import com.kutuphane.model.user.User;

/**
 * ===================== SINGLETON DESENİ (3/3) =====================
 *
 * O an giriş yapmış kullanıcıyı (oturumu) tutan TEK nesne.
 *
 * Problem: Giriş yapan kullanıcı her ekranda lazım (adını yazmak, yetki kontrolü,
 * "yalnızca kendi kayıtlarını görsün" kuralı). Singleton olmasaydı kullanıcı nesnesini
 * ekrandan ekrana parametre olarak taşımak zorunda kalırdık.
 *
 * Bu sınıf Singleton'ın "erken (eager)" yazımını kullanır: nesne, sınıf yüklenirken
 * bir kez oluşturulur. Veritabanına ihtiyacı olmadığı için tembel oluşturmaya gerek yoktur
 * ve Java bu yazımın thread-safe olmasını kendisi garanti eder.
 * (DatabaseConnection ve SystemSettings ise "tembel (lazy)" yazımı kullanır.)
 * ===================================================================
 */
public final class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();

    private User currentUser;

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    /** Giriş başarılı olunca AuthService çağırır. */
    public void login(User user) {
        this.currentUser = user;
    }

    public void logout() {
        this.currentUser = null;
    }

    /** Giriş yapmış kullanıcı; kimse giriş yapmamışsa null. */
    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isStaff() {
        return currentUser != null && currentUser.getRole() == Role.STAFF;
    }

    /** Giriş yapılmamışsa hata fırlatır; yapılmışsa kullanıcıyı döndürür. */
    public User requireLogin() {
        if (currentUser == null) {
            throw new AuthorizationException("Bu işlem için önce giriş yapmalısınız.");
        }
        return currentUser;
    }

    /**
     * Personel ekranları açılırken çağrılır. Kullanıcı personel değilse ekran açılmaz.
     * (Menü zaten rolüne göre çizilir; bu kontrol ikinci bir güvenlik katmanıdır.)
     */
    public void requireStaff() {
        requireLogin();
        if (!isStaff()) {
            throw new AuthorizationException("Bu ekrana yalnızca kütüphane personeli erişebilir.");
        }
    }
}

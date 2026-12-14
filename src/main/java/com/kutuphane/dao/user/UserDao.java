package com.kutuphane.dao.user;

import com.kutuphane.dao.BaseDao;
import com.kutuphane.factory.UserFactory;
import com.kutuphane.model.user.Role;
import com.kutuphane.model.user.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * users tablosunun veri erişim sınıfı.
 * Ortak işlemler (findById, findAll, deleteById) BaseDao'dan miras gelir;
 * burada yalnızca kullanıcılara özel sorgular yazılır.
 */
public class UserDao extends BaseDao<User> {

    @Override
    protected String getTableName() {
        return "users";
    }

    /**
     * Bir tablo satırını User nesnesine çevirir.
     * FACTORY burada kullanılır: "role" kolonundaki yazıya göre Member ya da Staff üretilir.
     */
    @Override
    protected User mapRow(ResultSet rs) throws SQLException {
        User user = UserFactory.create(rs.getString("role"));
        user.setId(rs.getInt("id"));
        user.setUserNo(rs.getString("user_no"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setPhone(rs.getString("phone"));
        user.setActive(rs.getBoolean("active"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        user.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        return user;
    }

    /** Girişte kullanılır: kullanıcı adı, e-posta VEYA kullanıcı numarası ile arar. */
    public Optional<User> findByLogin(String loginText) {
        return queryOne("SELECT * FROM users WHERE username = ? OR email = ? OR user_no = ?",
                loginText, loginText, loginText);
    }

    /** Belirli roldeki tüm kullanıcılar, numaraya göre sıralı. */
    public List<User> findByRole(Role role) {
        return queryList("SELECT * FROM users WHERE role = ? ORDER BY user_no", role.name());
    }

    /** Ad, soyad, "ad soyad" veya numara içinde geçen metne göre arar. */
    public List<User> searchByRole(Role role, String text) {
        String pattern = "%" + text + "%";
        return queryList("SELECT * FROM users WHERE role = ? AND ("
                        + "first_name LIKE ? OR last_name LIKE ? OR user_no LIKE ? "
                        + "OR CONCAT(first_name, ' ', last_name) LIKE ? "
                        // Türkçe harfsiz yazılan "ayse" gibi aramalar kullanıcı adından da bulunsun.
                        + "OR username LIKE ? OR email LIKE ?) ORDER BY user_no",
                role.name(), pattern, pattern, pattern, pattern, pattern, pattern);
    }

    /** Bu kullanıcı adını (verilen id dışındaki) başka biri kullanıyor mu? Yeni kayıtta excludeId = 0. */
    public boolean existsByUsername(String username, int excludeId) {
        return queryInt("SELECT COUNT(*) FROM users WHERE username = ? AND id <> ?", username, excludeId) > 0;
    }

    /** Bu e-postayı (verilen id dışındaki) başka biri kullanıyor mu? */
    public boolean existsByEmail(String email, int excludeId) {
        return queryInt("SELECT COUNT(*) FROM users WHERE email = ? AND id <> ?", email, excludeId) > 0;
    }

    /** Rol için sıradaki numara. Ör. en büyük üye numarası U0003 ise 4 döner. */
    public int nextSequence(Role role) {
        return queryInt("SELECT COALESCE(MAX(CAST(SUBSTRING(user_no, 2) AS UNSIGNED)), 0) + 1 "
                + "FROM users WHERE role = ?", role.name());
    }

    /** Yeni kullanıcı ekler; veritabanının verdiği id'yi nesneye de yazar. */
    public int insert(User user) {
        int id = executeInsert("INSERT INTO users (user_no, username, email, password_hash, first_name, "
                        + "last_name, phone, role, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                user.getUserNo(), user.getUsername(), user.getEmail(), user.getPasswordHash(),
                user.getFirstName(), user.getLastName(), user.getPhone(), user.getRole().name(), user.isActive());
        user.setId(id);
        return id;
    }

    /** Personelin düzenleyebildiği bilgileri günceller. */
    public void update(User user) {
        executeUpdate("UPDATE users SET username = ?, email = ?, first_name = ?, last_name = ?, phone = ? "
                        + "WHERE id = ?",
                user.getUsername(), user.getEmail(), user.getFirstName(), user.getLastName(),
                user.getPhone(), user.getId());
    }

    /** Üyenin kendi güncelleyebildiği iletişim bilgileri. */
    public void updateContact(int id, String email, String phone) {
        executeUpdate("UPDATE users SET email = ?, phone = ? WHERE id = ?", email, phone, id);
    }

    public void updatePassword(int id, String passwordHash) {
        executeUpdate("UPDATE users SET password_hash = ? WHERE id = ?", passwordHash, id);
    }

    public void setActive(int id, boolean active) {
        executeUpdate("UPDATE users SET active = ? WHERE id = ?", active, id);
    }
}

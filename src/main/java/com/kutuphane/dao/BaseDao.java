package com.kutuphane.dao;

import com.kutuphane.config.DatabaseConnection;
import com.kutuphane.exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ===================== ABSTRACT CLASS =====================
 *
 * Tüm DAO (Data Access Object = veri erişim nesnesi) sınıflarının ortak atası.
 * DAO'lar SQL çalıştırıp sonucu Java nesnesine çeviren sınıflardır.
 *
 * Ortak davranış (burada BİR KEZ yazılır):
 *   - Bağlantıyı almak, PreparedStatement hazırlamak, parametreleri yerleştirmek,
 *     ResultSet'i dolaşmak, SQLException'ı DataAccessException'a sarmak,
 *     findById / findAll / deleteById işlemleri.
 *
 * Alt sınıfa özel kısım (abstract metotlar, her DAO kendisi yazar):
 *   - getTableName(): hangi tablo?
 *   - mapRow(...): bir tablo satırı hangi Java nesnesine dönüşür?
 *
 * abstract olduğu için "new BaseDao()" yazılamaz; yalnızca alt sınıfları kullanılır.
 * <T>: Bu DAO'nun döndürdüğü nesne türü (UserDao için User, BookDao için Book ...).
 * =========================================================
 */
public abstract class BaseDao<T> {

    /** Alt sınıf, çalıştığı tablonun adını verir. Ör. "users". */
    protected abstract String getTableName();

    /** Alt sınıf, ResultSet'in o anki satırını bir Java nesnesine çevirir. */
    protected abstract T mapRow(ResultSet rs) throws SQLException;

    /** Birincil anahtar kolonunun adı. Çoğu tabloda "id"dir; farklıysa alt sınıf değiştirir. */
    protected String getIdColumn() {
        return "id";
    }

    /** Uygulamanın ortak (Singleton) bağlantısı. Bu bağlantıyı kapatmayın. */
    protected Connection getConnection() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ------------------------------------------------------------------
    // Tüm tablolar için hazır işlemler
    // ------------------------------------------------------------------

    public Optional<T> findById(int id) {
        return queryOne("SELECT * FROM " + getTableName() + " WHERE " + getIdColumn() + " = ?", id);
    }

    public List<T> findAll() {
        return queryList("SELECT * FROM " + getTableName() + " ORDER BY " + getIdColumn());
    }

    /** Kaydı siler. Silindiyse true döner. */
    public boolean deleteById(int id) {
        return executeUpdate("DELETE FROM " + getTableName() + " WHERE " + getIdColumn() + " = ?", id) > 0;
    }

    // ------------------------------------------------------------------
    // Alt sınıfların kullanacağı yardımcı metotlar
    // ------------------------------------------------------------------

    /** SELECT çalıştırır, her satırı mapRow ile nesneye çevirip liste döndürür. */
    protected List<T> queryList(String sql, Object... params) {
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            setParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw wrap(e);
        }
    }

    /** Tek satır beklenen SELECT'ler için. Kayıt yoksa Optional.empty() döner. */
    protected Optional<T> queryOne(String sql, Object... params) {
        List<T> list = queryList(sql, params);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    /** Tek bir sayı döndüren sorgular için (ör. SELECT COUNT(*) ...). */
    protected int queryInt(String sql, Object... params) {
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            setParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw wrap(e);
        }
    }

    /** UPDATE / DELETE çalıştırır, etkilenen satır sayısını döndürür. */
    protected int executeUpdate(String sql, Object... params) {
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            setParameters(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap(e);
        }
    }

    /** INSERT çalıştırır, veritabanının verdiği yeni id değerini döndürür. */
    protected int executeInsert(String sql, Object... params) {
        try (PreparedStatement ps = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setParameters(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw wrap(e);
        }
    }

    /**
     * "?" işaretlerinin yerine parametreleri sırayla koyar.
     * PreparedStatement kullanmak SQL Injection saldırısını engeller:
     * kullanıcının yazdığı metin hiçbir zaman SQL komutunun parçası olarak çalışmaz.
     */
    private void setParameters(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    private DataAccessException wrap(SQLException e) {
        return new DataAccessException("Veritabanı hatası (" + getTableName() + "): " + e.getMessage(), e);
    }
}

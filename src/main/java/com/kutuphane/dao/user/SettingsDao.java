package com.kutuphane.dao.user;

import com.kutuphane.dao.BaseDao;
import com.kutuphane.model.user.Setting;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * settings tablosunun veri erişim sınıfı.
 * Bu tabloda "id" kolonu yoktur; birincil anahtar setting_key'dir.
 */
public class SettingsDao extends BaseDao<Setting> {

    @Override
    protected String getTableName() {
        return "settings";
    }

    @Override
    protected String getIdColumn() {
        return "setting_key";
    }

    @Override
    protected Setting mapRow(ResultSet rs) throws SQLException {
        return new Setting(rs.getString("setting_key"), rs.getString("setting_value"));
    }

    /** Tüm ayarları "ad -> değer" sözlüğü olarak döndürür. */
    public Map<String, String> findAllAsMap() {
        Map<String, String> values = new LinkedHashMap<>();
        for (Setting setting : findAll()) {
            values.put(setting.key(), setting.value());
        }
        return values;
    }

    /** Ayar varsa günceller, yoksa ekler. */
    public void save(String key, String value) {
        int updatedRows = executeUpdate("UPDATE settings SET setting_value = ? WHERE setting_key = ?", value, key);
        if (updatedRows == 0) {
            executeUpdate("INSERT INTO settings (setting_key, setting_value) VALUES (?, ?)", key, value);
        }
    }
}

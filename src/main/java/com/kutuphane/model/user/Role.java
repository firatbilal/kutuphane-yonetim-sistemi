package com.kutuphane.model.user;

/**
 * Sistemdeki kullanıcı rolleri.
 * Veritabanındaki users.role kolonu bu adlarla ('MEMBER', 'STAFF') saklanır.
 */
public enum Role {

    MEMBER("Üye"),
    STAFF("Personel");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    /** Ekranda gösterilecek Türkçe ad. */
    public String getDisplayName() {
        return displayName;
    }
}

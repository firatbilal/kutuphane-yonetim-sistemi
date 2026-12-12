package com.kutuphane.model.user;

import com.kutuphane.app.ViewPaths;

import java.util.List;

/**
 * Kütüphane üyesi. User'ın somut (concrete) alt sınıfıdır.
 * Üye yalnızca kendi bilgilerini ve kendi ödünç/rezervasyon kayıtlarını görür.
 */
public class Member extends User {

    @Override
    public Role getRole() {
        return Role.MEMBER;
    }

    @Override
    public List<MenuItemDef> getMenuItems() {
        return List.of(
                new MenuItemDef("Profilim", ViewPaths.PROFILE),
                new MenuItemDef("Kitap Ara", ViewPaths.BOOK_SEARCH),
                new MenuItemDef("Ödünçlerim", ViewPaths.MY_LOANS),
                new MenuItemDef("Rezervasyonlarım", ViewPaths.MY_RESERVATIONS),
                new MenuItemDef("Bildirimler", ViewPaths.NOTIFICATIONS)
        );
    }
}

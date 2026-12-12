package com.kutuphane.model.user;

import com.kutuphane.app.ViewPaths;

import java.util.List;

/**
 * Kütüphane personeli. User'ın somut (concrete) alt sınıfıdır.
 * Personel üyeleri, kitapları, ödünç işlemlerini ve sistem ayarlarını yönetir.
 */
public class Staff extends User {

    @Override
    public Role getRole() {
        return Role.STAFF;
    }

    @Override
    public List<MenuItemDef> getMenuItems() {
        return List.of(
                new MenuItemDef("Üyeler", ViewPaths.MEMBER_LIST),
                new MenuItemDef("Kitap Ara", ViewPaths.BOOK_SEARCH),
                new MenuItemDef("Kitap Yönetimi", ViewPaths.BOOK_MANAGEMENT),
                new MenuItemDef("Envanter / Kopyalar", ViewPaths.INVENTORY),
                new MenuItemDef("Ödünç Ver", ViewPaths.LEND),
                new MenuItemDef("İade Al", ViewPaths.RETURN),
                new MenuItemDef("Rezervasyonlar", ViewPaths.RESERVATION_MANAGEMENT),
                new MenuItemDef("Sistem Ayarları", ViewPaths.SETTINGS)
        );
    }
}

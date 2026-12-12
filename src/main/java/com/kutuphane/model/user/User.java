package com.kutuphane.model.user;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ===================== ABSTRACT CLASS =====================
 *
 * Sistemdeki her kullanıcının (Üye ve Personel) ortak atası.
 *
 * Ortak özellikler (burada bir kez tanımlanır): numara, kullanıcı adı, e-posta,
 * şifre özeti, ad, soyad, telefon, aktiflik, kayıt tarihi.
 *
 * Alt sınıfa göre değişen davranış (abstract metotlar):
 *   - getRole():      Member -> MEMBER, Staff -> STAFF
 *   - getMenuItems(): her rol kendi menüsünü bilir.
 *
 * Rol bazlı menü bu sayede "if (rol == ...)" yazmadan çizilir: ana ekran yalnızca
 * currentUser.getMenuItems() der; Java, nesnenin gerçek türüne (Member ya da Staff)
 * bakıp doğru metodu çalıştırır. Buna polimorfizm (çok biçimlilik) denir.
 *
 * abstract olduğu için "new User()" yazılamaz. Nesneler UserFactory ile üretilir.
 * =========================================================
 */
public abstract class User {

    private int id;
    private String userNo;
    private String username;
    private String email;
    private String passwordHash;
    private String firstName;
    private String lastName;
    private String phone;
    private boolean active = true;
    private LocalDateTime createdAt;

    /** Bu kullanıcının rolü. Alt sınıflar doldurur. */
    public abstract Role getRole();

    /** Bu kullanıcının sol menüde göreceği ekranlar. Alt sınıflar doldurur. */
    public abstract List<MenuItemDef> getMenuItems();

    /** "Ayşe Yılmaz" gibi ad ve soyadı birlikte döndürür. */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    // ---------------- getter / setter metotları ----------------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserNo() {
        return userNo;
    }

    public void setUserNo(String userNo) {
        this.userNo = userNo;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return getFullName() + " (" + userNo + ")";
    }
}

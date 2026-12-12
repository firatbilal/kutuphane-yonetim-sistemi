package com.kutuphane.app;

/**
 * Tüm ekranların (FXML dosyalarının) yolları tek yerde.
 * Yollar ekibin "Ortak teknik sözleşme"sindeki tabloyla birebir aynıdır.
 * Bir yolu yanlış yazmamak için kodda doğrudan metin yerine bu sabitleri kullanın.
 */
public final class ViewPaths {

    // ---------------- Doğaç: kullanıcılar ----------------
    public static final String LOGIN = "/fxml/user/LoginView.fxml";
    public static final String MAIN = "/fxml/user/MainView.fxml";
    public static final String PROFILE = "/fxml/user/ProfileView.fxml";
    public static final String MEMBER_LIST = "/fxml/user/MemberListView.fxml";
    public static final String MEMBER_FORM = "/fxml/user/MemberFormView.fxml";
    public static final String MEMBER_DETAIL = "/fxml/user/MemberDetailView.fxml";
    public static final String SETTINGS = "/fxml/user/SettingsView.fxml";

    // ---------------- Fırat: katalog ----------------
    public static final String BOOK_SEARCH = "/fxml/catalog/BookSearchView.fxml";
    public static final String BOOK_MANAGEMENT = "/fxml/catalog/BookManagementView.fxml";
    public static final String INVENTORY = "/fxml/catalog/InventoryView.fxml";
    public static final String BOOK_FORM = "/fxml/catalog/BookFormView.fxml";

    // ---------------- Akif: ödünç ve rezervasyon ----------------
    public static final String LEND = "/fxml/circulation/LendView.fxml";
    public static final String RETURN = "/fxml/circulation/ReturnView.fxml";
    public static final String RESERVATION_MANAGEMENT = "/fxml/circulation/ReservationManagementView.fxml";
    public static final String MY_LOANS = "/fxml/circulation/MyLoansView.fxml";
    public static final String MY_RESERVATIONS = "/fxml/circulation/MyReservationsView.fxml";
    public static final String NOTIFICATIONS = "/fxml/circulation/NotificationsView.fxml";
    public static final String MEMBER_LOANS_PANEL = "/fxml/circulation/MemberLoansPanel.fxml";

    private ViewPaths() {
    }
}

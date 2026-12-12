package com.kutuphane.model.user;

/**
 * Soldaki menüde görünen bir düğme: başlığı ve tıklanınca açılacak ekranın (FXML) yolu.
 * Örnek: new MenuItemDef("Üyeler", "/fxml/user/MemberListView.fxml")
 */
public record MenuItemDef(String title, String fxmlPath) {
}

package com.kutuphane.ui.circulation;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * =====================================================================
 * GEÇİCİ (STUB) DOSYA - Bu dosyanın asıl sahibi AKİF.
 *
 * Doğaç'ın MemberDetailController sınıfı, üye detay ekranını açınca
 * setMemberId(...) metodunu çağırır.
 *
 * AKİF İÇİN NOT: Bu dosyanın içini kendi kodunla değiştir.
 * setMemberId(int memberId) metodunun adını ve parametresini DEĞİŞTİRME.
 * =====================================================================
 */
public class MemberLoansPanelController {

    @FXML
    private Label infoLabel;

    private int memberId;

    public void setMemberId(int memberId) {
        this.memberId = memberId;
        infoLabel.setText("Bu üyenin (id: " + memberId + ") mevcut ödünçleri, geçmişi, gecikmeleri ve cezaları "
                + "Akif'in ödünç modülü birleştirildiğinde burada görünecek.");
    }
}

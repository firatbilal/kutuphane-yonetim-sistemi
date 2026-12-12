package com.kutuphane.ui.user;

import com.kutuphane.app.SceneNavigator;
import com.kutuphane.app.ViewPaths;
import com.kutuphane.config.SessionManager;
import com.kutuphane.exception.BusinessException;
import com.kutuphane.model.user.Member;
import com.kutuphane.service.user.MemberService;
import com.kutuphane.ui.circulation.MemberLoansPanelController;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.time.format.DateTimeFormatter;

/**
 * MemberDetailView.fxml ekranının controller'ı (yalnızca personel).
 * Liste ekranı, ekranı açtıktan sonra setMemberId(...) ile hangi üyenin gösterileceğini söyler.
 */
public class MemberDetailController {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @FXML
    private Label titleLabel;
    @FXML
    private Label userNoLabel;
    @FXML
    private Label usernameLabel;
    @FXML
    private Label emailLabel;
    @FXML
    private Label phoneLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Label createdAtLabel;

    /** fx:include fx:id="loansPanel" -> JavaFX, gömülü ekranın controller'ını buraya koyar. */
    @FXML
    private MemberLoansPanelController loansPanelController;

    private final MemberService memberService = new MemberService();
    private int memberId;

    @FXML
    private void initialize() {
        SessionManager.getInstance().requireStaff();
    }

    /** Gösterilecek üyeyi belirler ve bilgileri ekrana yazar. */
    public void setMemberId(int memberId) {
        this.memberId = memberId;
        Member member = memberService.findById(memberId)
                .orElseThrow(() -> new BusinessException("Üye bulunamadı."));

        titleLabel.setText(member.getFullName());
        userNoLabel.setText(member.getUserNo());
        usernameLabel.setText(member.getUsername());
        emailLabel.setText(member.getEmail());
        phoneLabel.setText(member.getPhone() == null ? "-" : member.getPhone());
        statusLabel.setText(member.isActive() ? "Aktif" : "Pasif");
        statusLabel.getStyleClass().setAll("label", member.isActive() ? "status-active" : "status-passive");
        createdAtLabel.setText(member.getCreatedAt() == null ? "-" : member.getCreatedAt().format(DATE_FORMAT));

        // Akif'in paneline de hangi üyenin ödünçlerini göstereceğini söylüyoruz.
        loansPanelController.setMemberId(memberId);
    }

    @FXML
    private void handleBack() {
        SceneNavigator.getInstance().show(ViewPaths.MEMBER_LIST);
    }

    @FXML
    private void handleEdit() {
        Member member = memberService.findById(memberId)
                .orElseThrow(() -> new BusinessException("Üye bulunamadı."));
        MemberFormController form = SceneNavigator.getInstance().openDialog(ViewPaths.MEMBER_FORM,
                "Üyeyi Düzenle", (MemberFormController controller) -> controller.setMember(member));
        if (form != null && form.isSaved()) {
            setMemberId(memberId); // güncel bilgileri yeniden göster
        }
    }
}

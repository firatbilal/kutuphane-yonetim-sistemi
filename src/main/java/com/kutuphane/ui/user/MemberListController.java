package com.kutuphane.ui.user;

import com.kutuphane.app.SceneNavigator;
import com.kutuphane.app.ViewPaths;
import com.kutuphane.config.SessionManager;
import com.kutuphane.exception.BusinessException;
import com.kutuphane.model.user.Member;
import com.kutuphane.service.user.MemberService;
import com.kutuphane.util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

/**
 * MemberListView.fxml ekranının controller'ı (yalnızca personel).
 */
public class MemberListController {

    @FXML
    private TextField searchField;
    @FXML
    private TableView<Member> memberTable;
    @FXML
    private TableColumn<Member, String> userNoColumn;
    @FXML
    private TableColumn<Member, String> firstNameColumn;
    @FXML
    private TableColumn<Member, String> lastNameColumn;
    @FXML
    private TableColumn<Member, String> usernameColumn;
    @FXML
    private TableColumn<Member, String> emailColumn;
    @FXML
    private TableColumn<Member, String> phoneColumn;
    @FXML
    private TableColumn<Member, String> statusColumn;
    @FXML
    private Label countLabel;
    @FXML
    private Button toggleActiveButton;

    private final MemberService memberService = new MemberService();
    private final SceneNavigator navigator = SceneNavigator.getInstance();

    @FXML
    private void initialize() {
        // Yetki kontrolü: personel değilse ekran açılmaz.
        SessionManager.getInstance().requireStaff();

        // Her sütuna, satırdaki Member nesnesinin hangi bilgisini göstereceğini söylüyoruz.
        userNoColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getUserNo()));
        firstNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getFirstName()));
        lastNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getLastName()));
        usernameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getUsername()));
        emailColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));
        phoneColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getPhone() == null ? "" : cell.getValue().getPhone()));
        statusColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().isActive() ? "Aktif" : "Pasif"));
        statusColumn.setCellFactory(column -> new StatusCell());

        memberTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Satıra çift tıklayınca üye detayı açılır.
        memberTable.setRowFactory(table -> {
            TableRow<Member> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    openDetail(row.getItem());
                }
            });
            return row;
        });

        // Seçilen üye aktifse düğmede "Pasifleştir", pasifse "Aktifleştir" yazar.
        memberTable.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, selected) -> updateToggleButton(selected));

        loadMembers();
    }

    private void loadMembers() {
        List<Member> members = memberService.search(searchField.getText());
        memberTable.setItems(FXCollections.observableArrayList(members));
        countLabel.setText(members.size() + " üye listeleniyor");
        updateToggleButton(null);
    }

    @FXML
    private void handleSearch() {
        loadMembers();
    }

    @FXML
    private void handleClear() {
        searchField.clear();
        loadMembers();
    }

    @FXML
    private void handleNew() {
        MemberFormController form = navigator.openDialog(ViewPaths.MEMBER_FORM, "Yeni Üye", null);
        if (form != null && form.isSaved()) {
            loadMembers();
        }
    }

    @FXML
    private void handleEdit() {
        Member selected = getSelectedMember();
        if (selected == null) {
            return;
        }
        MemberFormController form = navigator.openDialog(ViewPaths.MEMBER_FORM, "Üyeyi Düzenle",
                (MemberFormController controller) -> controller.setMember(selected));
        if (form != null && form.isSaved()) {
            loadMembers();
        }
    }

    @FXML
    private void handleDetail() {
        Member selected = getSelectedMember();
        if (selected != null) {
            openDetail(selected);
        }
    }

    @FXML
    private void handleToggleActive() {
        Member selected = getSelectedMember();
        if (selected == null) {
            return;
        }
        try {
            if (selected.isActive()) {
                if (AlertUtil.confirm(selected.getFullName() + " adlı üye pasifleştirilsin mi?\n"
                        + "Pasif üye sisteme giriş yapamaz; kayıtları silinmez.")) {
                    memberService.deactivate(selected.getId());
                    AlertUtil.info(selected.getFullName() + " pasifleştirildi.");
                }
            } else {
                memberService.activate(selected.getId());
                AlertUtil.info(selected.getFullName() + " yeniden aktif edildi.");
            }
            loadMembers();
        } catch (BusinessException e) {
            AlertUtil.error(e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Member selected = getSelectedMember();
        if (selected == null) {
            return;
        }
        if (!AlertUtil.confirm(selected.getFullName() + " (" + selected.getUserNo() + ") kalıcı olarak silinecek.\n"
                + "Bu işlem geri alınamaz. Emin misiniz?")) {
            return;
        }
        try {
            memberService.deleteMember(selected.getId());
            AlertUtil.info("Üye silindi.");
            loadMembers();
        } catch (BusinessException e) {
            AlertUtil.error(e.getMessage());
        }
    }

    private void openDetail(Member member) {
        MemberDetailController detail = navigator.show(ViewPaths.MEMBER_DETAIL);
        if (detail != null) {
            detail.setMemberId(member.getId());
        }
    }

    private Member getSelectedMember() {
        Member selected = memberTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.warning("Lütfen önce listeden bir üye seçin.");
        }
        return selected;
    }

    private void updateToggleButton(Member selected) {
        toggleActiveButton.setText(selected != null && !selected.isActive() ? "Aktifleştir" : "Pasifleştir");
    }

    /** "Durum" sütununu renklendirir: Aktif yeşil, Pasif kırmızı. */
    private static class StatusCell extends TableCell<Member, String> {
        @Override
        protected void updateItem(String status, boolean empty) {
            super.updateItem(status, empty);
            getStyleClass().removeAll("status-active", "status-passive");
            if (empty || status == null) {
                setText(null);
            } else {
                setText(status);
                getStyleClass().add("Aktif".equals(status) ? "status-active" : "status-passive");
            }
        }
    }
}

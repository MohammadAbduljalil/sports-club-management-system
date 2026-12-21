package com.sportsclub.ui;

import com.sportsclub.exception.ClubException;
import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.person.Member;
import com.sportsclub.model.person.VipMember;
import com.sportsclub.service.SportsClubManager;
import com.sportsclub.util.IdGenerator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Manages regular and VIP club members, upgrades, active status, and PT sessions.
 */
public class MembersView extends HBox {

    private final SportsClubManager manager;
    private final Consumer<String> statusUpdater;

    private final TextField searchField = new TextField();
    private final TableView<Member> table = new TableView<>();

    // Add Member Form
    private final TextField nameField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField monthlyFeeField = new TextField("50.00");
    private final CheckBox vipCheckBox = new CheckBox("Register as VIP Member");
    private final VBox vipFieldsBox = new VBox(8);
    private final TextField vipDiscountField = new TextField("20.0");
    private final TextField ptSessionsField = new TextField("6");
    private final CheckBox loungeCheckBox = new CheckBox("Include VIP Lounge Access");

    public MembersView(SportsClubManager manager, Consumer<String> statusUpdater) {
        this.manager = manager;
        this.statusUpdater = statusUpdater;
        setSpacing(16);

        VBox leftPane = buildTablePane();
        HBox.setHgrow(leftPane, Priority.ALWAYS);

        ScrollPane rightPane = buildAddFormPane();
        rightPane.setPrefWidth(315);
        rightPane.setMinWidth(295);

        getChildren().addAll(leftPane, rightPane);
        refresh();
    }

    private VBox buildTablePane() {
        searchField.setPromptText("Search members by ID, name, email, or tier...");
        searchField.textProperty().addListener((obs, o, n) -> applyFilter());

        buildColumns();
        VBox.setVgrow(table, Priority.ALWAYS);

        Button profileBtn = new Button("Profile & Enrollments");
        profileBtn.getStyleClass().add("btn-secondary");
        profileBtn.setOnAction(e -> handleViewProfile());

        Button upgradeBtn = new Button("Upgrade to VIP");
        upgradeBtn.getStyleClass().add("btn-primary");
        upgradeBtn.setOnAction(e -> handleUpgradeToVip());

        Button ptBtn = new Button("Book PT Session");
        ptBtn.getStyleClass().add("btn-success");
        ptBtn.setOnAction(e -> handleBookPtSession());

        Button toggleBtn = new Button("Toggle Active");
        toggleBtn.getStyleClass().add("btn-secondary");
        toggleBtn.setOnAction(e -> handleToggleActive());

        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> handleDelete());

        HBox actions = new HBox(8, profileBtn, upgradeBtn, ptBtn, toggleBtn, deleteBtn);

        VBox card = new VBox(12, searchField, table, actions);
        card.getStyleClass().add("card");
        return card;
    }

    private void buildColumns() {
        TableColumn<Member, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        idCol.setPrefWidth(80);

        TableColumn<Member, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        nameCol.setPrefWidth(155);

        TableColumn<Member, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        emailCol.setPrefWidth(185);

        TableColumn<Member, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        phoneCol.setPrefWidth(125);

        TableColumn<Member, String> tierCol = new TableColumn<>("Tier");
        tierCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMembershipTier()));
        tierCol.setPrefWidth(72);

        TableColumn<Member, String> discCol = new TableColumn<>("Discount");
        discCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ROOT, "%.0f%%", c.getValue().getEffectiveDiscountPercent())));
        discCol.setPrefWidth(72);

        TableColumn<Member, String> enrollCol = new TableColumn<>("Enrolled");
        enrollCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(c.getValue().getEnrolledActivityCount())));
        enrollCol.setPrefWidth(70);

        TableColumn<Member, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isActive() ? "Active" : "Inactive"));
        statusCol.setPrefWidth(72);

        table.getColumns().addAll(List.of(idCol, nameCol, emailCol, phoneCol, tierCol, discCol, enrollCol, statusCol));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private ScrollPane buildAddFormPane() {
        Label title = new Label("Add New Member");
        title.getStyleClass().add("card-title");

        nameField.setPromptText("e.g., Maya Samir");
        emailField.setPromptText("e.g., maya@club.edu");
        phoneField.setPromptText("e.g., +20-100-555-0199");

        loungeCheckBox.setSelected(true);
        vipFieldsBox.getChildren().addAll(
                fieldLabel("VIP Discount % (5-50)"), vipDiscountField,
                fieldLabel("PT Sessions Included"), ptSessionsField,
                loungeCheckBox
        );
        vipFieldsBox.setVisible(false);
        vipFieldsBox.setManaged(false);

        vipCheckBox.selectedProperty().addListener((obs, o, isVip) -> {
            vipFieldsBox.setVisible(isVip);
            vipFieldsBox.setManaged(isVip);
            monthlyFeeField.setText(isVip ? "120.00" : "50.00");
        });

        Button addBtn = new Button("Register Member");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setOnAction(e -> handleAddMember());

        VBox form = new VBox(8,
                title,
                fieldLabel("Full Name"), nameField,
                fieldLabel("Email Address"), emailField,
                fieldLabel("Phone Number"), phoneField,
                fieldLabel("Monthly Membership Fee ($)"), monthlyFeeField,
                vipCheckBox,
                vipFieldsBox,
                addBtn
        );
        form.getStyleClass().add("card");
        form.setPadding(new Insets(16));

        ScrollPane scroll = new ScrollPane(form);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("form-scroll");
        return scroll;
    }

    private void handleAddMember() {
        try {
            String id = IdGenerator.nextMemberId();
            double monthlyFee = UiAlerts.parseDouble(monthlyFeeField.getText(), "Monthly Fee");
            Member member;
            if (vipCheckBox.isSelected()) {
                member = new VipMember(
                        id, nameField.getText(), emailField.getText(), phoneField.getText(),
                        LocalDate.now(), monthlyFee,
                        UiAlerts.parseDouble(vipDiscountField.getText(), "VIP Discount %"),
                        UiAlerts.parseInt(ptSessionsField.getText(), "PT Sessions"),
                        loungeCheckBox.isSelected()
                );
            } else {
                member = new Member(
                        id, nameField.getText(), emailField.getText(), phoneField.getText(),
                        LocalDate.now(), monthlyFee
                );
            }
            manager.addMember(member);
            nameField.clear();
            emailField.clear();
            phoneField.clear();
            applyFilter();
            statusUpdater.accept("Registered " + member.getRole() + ": " + member.getFullName() + " (" + member.getId() + ")");
        } catch (ClubException ex) {
            UiAlerts.showError("Cannot Register Member", ex.getMessage());
        }
    }

    private void handleViewProfile() {
        Member selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a member first.");
            return;
        }
        StringBuilder sb = new StringBuilder(selected.getSummary());
        sb.append("\n\n--- Enrolled Activities ---\n");
        if (selected.getEnrolledActivityIds().isEmpty()) {
            sb.append("(None yet)\n");
        } else {
            for (String activityId : selected.getEnrolledActivityIds()) {
                try {
                    SportsActivity activity = manager.findActivityById(activityId);
                    sb.append(" - ").append(activity.getActivityId()).append(": ")
                            .append(activity.getName()).append(" (").append(activity.getActivityCategory()).append(")\n");
                } catch (ClubException ignored) {
                    sb.append(" - ").append(activityId).append("\n");
                }
            }
        }
        UiAlerts.showDetailsDialog("Member Profile — " + selected.getFullName(), sb.toString());
    }

    private void handleUpgradeToVip() {
        Member selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a regular member to upgrade.");
            return;
        }
        if (selected instanceof VipMember) {
            UiAlerts.showInfo("Already VIP", selected.getFullName() + " is already a VIP Member.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Upgrade Member to VIP");
        dialog.setHeaderText("Upgrade " + selected.getFullName() + " (" + selected.getId() + ") to VIP");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField discField = new TextField("20.0");
        TextField ptField = new TextField("6");
        CheckBox loungeBox = new CheckBox("VIP Lounge Access");
        loungeBox.setSelected(true);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("VIP Discount % (5-50):"), 0, 0);
        grid.add(discField, 1, 0);
        grid.add(new Label("PT Sessions:"), 0, 1);
        grid.add(ptField, 1, 1);
        grid.add(loungeBox, 1, 2);
        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                try {
                    double disc = UiAlerts.parseDouble(discField.getText(), "VIP Discount %");
                    int sessions = UiAlerts.parseInt(ptField.getText(), "PT Sessions");
                    manager.upgradeMemberToVip(selected.getId(), disc, sessions, loungeBox.isSelected());
                    applyFilter();
                    statusUpdater.accept("Upgraded " + selected.getFullName() + " to VIP Member.");
                } catch (ClubException ex) {
                    UiAlerts.showError("Upgrade Failed", ex.getMessage());
                }
            }
        });
    }

    private void handleBookPtSession() {
        Member selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a member first.");
            return;
        }
        if (!(selected instanceof VipMember vip)) {
            UiAlerts.showInfo("VIP Only", "Personal trainer sessions are available only for VIP Members.");
            return;
        }
        try {
            vip.bookPersonalTrainerSession();
            applyFilter();
            UiAlerts.showInfo("PT Session Booked",
                    "Booked 1 personal trainer session for " + vip.getFullName()
                            + ".\nRemaining sessions: " + vip.getPersonalTrainerSessionsRemaining());
            statusUpdater.accept("Booked PT session for VIP member " + vip.getFullName());
        } catch (ClubException ex) {
            UiAlerts.showError("Cannot Book PT Session", ex.getMessage());
        }
    }

    private void handleToggleActive() {
        Member selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a member first.");
            return;
        }
        selected.setActive(!selected.isActive());
        applyFilter();
        statusUpdater.accept(selected.getFullName() + " is now " + (selected.isActive() ? "Active." : "Inactive."));
    }

    private void handleDelete() {
        Member selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a member to delete.");
            return;
        }
        if (UiAlerts.confirm("Delete Member",
                "Remove '" + selected.getFullName() + "' and unenroll them from all activities and schedules?")) {
            try {
                manager.removeMember(selected.getId());
                applyFilter();
                statusUpdater.accept("Removed member: " + selected.getFullName());
            } catch (ClubException ex) {
                UiAlerts.showError("Delete Failed", ex.getMessage());
            }
        }
    }

    private void applyFilter() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        List<Member> filtered = manager.getAllMembers().stream()
                .filter(m -> q.isEmpty()
                        || m.getId().toLowerCase(Locale.ROOT).contains(q)
                        || m.getFullName().toLowerCase(Locale.ROOT).contains(q)
                        || m.getEmail().toLowerCase(Locale.ROOT).contains(q)
                        || m.getMembershipTier().toLowerCase(Locale.ROOT).contains(q))
                .collect(Collectors.toList());
        table.setItems(FXCollections.observableArrayList(filtered));
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }

    public void refresh() {
        applyFilter();
    }
}

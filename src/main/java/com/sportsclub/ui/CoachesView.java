package com.sportsclub.ui;

import com.sportsclub.exception.ClubException;
import com.sportsclub.model.interfaces.Certifiable;
import com.sportsclub.model.person.Coach;
import com.sportsclub.service.SportsClubManager;
import com.sportsclub.util.IdGenerator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Manages coaching staff and polymorphic Certifiable safety audits.
 */
public class CoachesView extends HBox {

    private final SportsClubManager manager;
    private final Consumer<String> statusUpdater;

    private final TableView<Coach> table = new TableView<>();

    // Add Coach Form
    private final TextField nameField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField specField = new TextField();
    private final TextField expField = new TextField("5");
    private final TextField rateField = new TextField("45.00");
    private final TextField certIdField = new TextField();
    private final DatePicker certExpiryPicker = new DatePicker(LocalDate.now().plusYears(1));

    public CoachesView(SportsClubManager manager, Consumer<String> statusUpdater) {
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
        buildColumns();
        VBox.setVgrow(table, Priority.ALWAYS);

        Button inspectBtn = new Button("Inspect Certification");
        inspectBtn.getStyleClass().add("btn-secondary");
        inspectBtn.setOnAction(e -> handleInspectCert());

        Button auditBtn = new Button("Audit All Certifiable Entities");
        auditBtn.getStyleClass().add("btn-primary");
        auditBtn.setOnAction(e -> handleAuditAll());

        Button deleteBtn = new Button("Delete Coach");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> handleDelete());

        HBox actions = new HBox(8, inspectBtn, auditBtn, deleteBtn);

        VBox card = new VBox(12, table, actions);
        card.getStyleClass().add("card");
        return card;
    }

    private void buildColumns() {
        TableColumn<Coach, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        idCol.setPrefWidth(78);

        TableColumn<Coach, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        nameCol.setPrefWidth(145);

        TableColumn<Coach, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        emailCol.setPrefWidth(175);

        TableColumn<Coach, String> specCol = new TableColumn<>("Specialization");
        specCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSpecialization()));
        specCol.setPrefWidth(150);

        TableColumn<Coach, String> expCol = new TableColumn<>("Exp.");
        expCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getYearsOfExperience() + " yrs"));
        expCol.setPrefWidth(62);

        TableColumn<Coach, String> rateCol = new TableColumn<>("Rate/hr");
        rateCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ROOT, "$%.2f", c.getValue().getHourlyRate())));
        rateCol.setPrefWidth(76);

        TableColumn<Coach, String> certCol = new TableColumn<>("Cert ID");
        certCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCertificationId()));
        certCol.setPrefWidth(100);

        TableColumn<Coach, String> expiryCol = new TableColumn<>("Expiry");
        expiryCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCertificationExpiry().toString()));
        expiryCol.setPrefWidth(92);

        TableColumn<Coach, String> statusCol = new TableColumn<>("Cert Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isCertificationValid() ? "VALID" : "EXPIRED"));
        statusCol.setPrefWidth(82);

        table.getColumns().addAll(List.of(idCol, nameCol, emailCol, specCol, expCol, rateCol, certCol, expiryCol, statusCol));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private ScrollPane buildAddFormPane() {
        Label title = new Label("Add New Coach");
        title.getStyleClass().add("card-title");

        nameField.setPromptText("e.g., Sherif Kamel");
        emailField.setPromptText("e.g., sherif@club.edu");
        phoneField.setPromptText("e.g., +20-111-444-0299");
        specField.setPromptText("e.g., Martial Arts");
        certIdField.setPromptText("e.g., CERT-MA-501");
        certExpiryPicker.setMaxWidth(Double.MAX_VALUE);

        Button addBtn = new Button("Register Coach");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setOnAction(e -> handleAddCoach());

        VBox form = new VBox(8,
                title,
                fieldLabel("Full Name"), nameField,
                fieldLabel("Email Address"), emailField,
                fieldLabel("Phone Number"), phoneField,
                fieldLabel("Specialization"), specField,
                fieldLabel("Years of Experience"), expField,
                fieldLabel("Hourly Rate ($)"), rateField,
                fieldLabel("Certification ID"), certIdField,
                fieldLabel("Certification Expiry"), certExpiryPicker,
                addBtn
        );
        form.getStyleClass().add("card");
        form.setPadding(new Insets(16));

        ScrollPane scroll = new ScrollPane(form);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("form-scroll");
        return scroll;
    }

    private void handleAddCoach() {
        try {
            Coach coach = new Coach(
                    IdGenerator.nextCoachId(),
                    nameField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    LocalDate.now(),
                    specField.getText(),
                    UiAlerts.parseInt(expField.getText(), "Years of Experience"),
                    UiAlerts.parseDouble(rateField.getText(), "Hourly Rate"),
                    certIdField.getText(),
                    certExpiryPicker.getValue()
            );
            manager.addCoach(coach);
            nameField.clear();
            emailField.clear();
            phoneField.clear();
            specField.clear();
            certIdField.clear();
            refresh();
            statusUpdater.accept("Added coach: " + coach.getFullName() + " (" + coach.getId() + ")");
        } catch (ClubException ex) {
            UiAlerts.showError("Cannot Register Coach", ex.getMessage());
        }
    }

    private void handleInspectCert() {
        Coach selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a coach first.");
            return;
        }
        UiAlerts.showDetailsDialog("Coach Profile & Certification — " + selected.getFullName(), selected.getSummary());
    }

    private void handleAuditAll() {
        List<Certifiable> all = manager.getAllCertifiableEntities();
        StringBuilder sb = new StringBuilder();
        sb.append("POLYMORPHIC CERTIFICATION AUDIT (Coaches + Aquatic Activities)\n");
        sb.append("================================================================\n\n");
        int expired = 0;
        for (Certifiable entity : all) {
            boolean valid = entity.isCertificationValid();
            if (!valid) {
                expired++;
            }
            sb.append("Entity       : ").append(entity.toString()).append("\n");
            sb.append("Type         : ").append(entity.getClass().getSimpleName()).append("\n");
            sb.append("Cert ID      : ").append(entity.getCertificationId()).append("\n");
            sb.append("Expiry       : ").append(entity.getCertificationExpiry())
                    .append("  [").append(valid ? "VALID" : "EXPIRED").append("]\n");
            sb.append("Requirements : ").append(entity.getSafetyRequirements()).append("\n");
            sb.append("----------------------------------------------------------------\n");
        }
        sb.append(String.format(Locale.ROOT, "%nSummary: %d checked | %d valid | %d expired%n",
                all.size(), all.size() - expired, expired));
        UiAlerts.showDetailsDialog("Club-Wide Certifiable Audit", sb.toString());
    }

    private void handleDelete() {
        Coach selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a coach to delete.");
            return;
        }
        if (UiAlerts.confirm("Delete Coach", "Delete coach '" + selected.getFullName() + "'?")) {
            try {
                manager.removeCoach(selected.getId());
                refresh();
                statusUpdater.accept("Deleted coach: " + selected.getFullName());
            } catch (ClubException ex) {
                UiAlerts.showError("Cannot Delete Coach", ex.getMessage());
            }
        }
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }

    public void refresh() {
        table.setItems(FXCollections.observableArrayList(manager.getAllCoaches()));
    }
}

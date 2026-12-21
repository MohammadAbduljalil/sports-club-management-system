package com.sportsclub.ui;

import com.sportsclub.exception.ClubException;
import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.model.activity.AquaticActivity;
import com.sportsclub.model.activity.FitnessClassActivity;
import com.sportsclub.model.activity.IndividualSportActivity;
import com.sportsclub.model.activity.SkillLevel;
import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.activity.TeamSportActivity;
import com.sportsclub.model.interfaces.Certifiable;
import com.sportsclub.model.interfaces.Discountable;
import com.sportsclub.model.person.Member;
import com.sportsclub.service.SportsClubManager;
import com.sportsclub.util.GenericSorter;
import com.sportsclub.util.IdGenerator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Manages sports activities, dynamic subclass creation, GenericSorter controls, and interface checks.
 */
public class ActivitiesView extends HBox {

    private static final String SORT_DEFAULT = "Default (Comparable: Fee → Name)";
    private static final String SORT_NAME_ASC = "Name (A–Z)";
    private static final String SORT_FEE_DESC = "Session Fee (High → Low)";
    private static final String SORT_SPOTS_DESC = "Available Spots (High → Low)";
    private static final String SORT_CATEGORY = "Category (A–Z)";

    private final SportsClubManager manager;
    private final Consumer<String> statusUpdater;

    private final TextField searchField = new TextField();
    private final ComboBox<String> categoryFilterBox = new ComboBox<>();
    private final ComboBox<String> sortByBox = new ComboBox<>();
    private final TableView<SportsActivity> table = new TableView<>();

    // Dynamic Add Activity Form
    private final ComboBox<String> typeBox = new ComboBox<>();
    private final TextField nameField = new TextField();
    private final TextField descField = new TextField();
    private final TextField baseFeeField = new TextField();
    private final TextField capacityField = new TextField();
    private final VBox specificFieldsBox = new VBox(8);

    // Team Sport controls
    private final TextField teamSizeField = new TextField("5");
    private final TextField fieldTypeField = new TextField("Indoor Court");
    private final CheckBox refereeCheck = new CheckBox("Referee Required (+$15.00)");

    // Individual Sport controls
    private final ComboBox<SkillLevel> skillLevelBox = new ComboBox<>();
    private final CheckBox equipmentCheck = new CheckBox("Equipment Provided");
    private final TextField rentalFeeField = new TextField("10.0");

    // Aquatic controls
    private final TextField poolDepthField = new TextField("2.0");
    private final CheckBox heatedPoolCheck = new CheckBox("Heated Pool (+$12.00)");
    private final TextField lifeguardCertField = new TextField("LG-CERT-100");
    private final DatePicker lifeguardExpiryPicker = new DatePicker(LocalDate.now().plusYears(1));
    private final TextField aquaticDiscountField = new TextField("20");

    // Fitness Class controls
    private final TextField studioRoomField = new TextField("Studio A");
    private final ComboBox<String> intensityBox = new ComboBox<>();
    private final TextField durationField = new TextField("60");
    private final TextField fitnessDiscountField = new TextField("25");

    public ActivitiesView(SportsClubManager manager, Consumer<String> statusUpdater) {
        this.manager = manager;
        this.statusUpdater = statusUpdater;
        setSpacing(16);

        VBox leftPane = buildTablePane();
        HBox.setHgrow(leftPane, Priority.ALWAYS);

        ScrollPane rightPane = buildAddFormPane();
        rightPane.setPrefWidth(320);
        rightPane.setMinWidth(300);

        getChildren().addAll(leftPane, rightPane);
        refresh();
    }

    private VBox buildTablePane() {
        searchField.setPromptText("Search by ID, name, or description...");
        searchField.setPrefWidth(210);
        searchField.textProperty().addListener((obs, o, n) -> applyFilterAndSort());

        categoryFilterBox.setItems(FXCollections.observableArrayList(
                "All", "Team Sport", "Individual Sport", "Aquatic", "Fitness Class"));
        categoryFilterBox.setValue("All");
        categoryFilterBox.setOnAction(e -> applyFilterAndSort());

        sortByBox.setItems(FXCollections.observableArrayList(
                SORT_DEFAULT, SORT_NAME_ASC, SORT_FEE_DESC, SORT_SPOTS_DESC, SORT_CATEGORY));
        sortByBox.setValue(SORT_DEFAULT);

        Button sortBtn = new Button("Apply Generic Sort");
        sortBtn.getStyleClass().add("btn-primary");
        sortBtn.setOnAction(e -> {
            applyFilterAndSort();
            statusUpdater.accept("Sorted activities via GenericSorter using: " + sortByBox.getValue());
        });

        HBox filterRow = new HBox(8, searchField, categoryFilterBox, sortByBox, sortBtn);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        buildTableColumns();
        VBox.setVgrow(table, Priority.ALWAYS);

        Button detailsBtn = new Button("View Details");
        detailsBtn.getStyleClass().add("btn-secondary");
        detailsBtn.setOnAction(e -> handleViewDetails());

        Button discountBtn = new Button("Test Discount (Discountable)");
        discountBtn.getStyleClass().add("btn-secondary");
        discountBtn.setOnAction(e -> handleTestDiscount());

        Button enrollBtn = new Button("Enroll Member");
        enrollBtn.getStyleClass().add("btn-success");
        enrollBtn.setOnAction(e -> handleEnrollMember());

        Button deleteBtn = new Button("Delete Activity");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> handleDeleteActivity());

        HBox actionRow = new HBox(8, detailsBtn, discountBtn, enrollBtn, deleteBtn);

        VBox card = new VBox(12, filterRow, table, actionRow);
        card.getStyleClass().add("card");
        return card;
    }

    private void buildTableColumns() {
        TableColumn<SportsActivity, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getActivityId()));
        idCol.setPrefWidth(82);

        TableColumn<SportsActivity, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        nameCol.setPrefWidth(190);

        TableColumn<SportsActivity, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getActivityCategory()));
        catCol.setPrefWidth(120);

        TableColumn<SportsActivity, String> baseCol = new TableColumn<>("Base Fee");
        baseCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ROOT, "$%.2f", c.getValue().getBaseFee())));
        baseCol.setPrefWidth(80);

        TableColumn<SportsActivity, String> sessionCol = new TableColumn<>("Session Fee");
        sessionCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ROOT, "$%.2f", c.getValue().calculateSessionFee())));
        sessionCol.setPrefWidth(92);

        TableColumn<SportsActivity, String> capCol = new TableColumn<>("Capacity");
        capCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEnrolledCount() + "/" + c.getValue().getMaxCapacity()));
        capCol.setPrefWidth(78);

        TableColumn<SportsActivity, String> discCol = new TableColumn<>("Discountable");
        discCol.setCellValueFactory(c -> {
            if (c.getValue() instanceof Discountable d) {
                return new SimpleStringProperty(String.format(Locale.ROOT, "Yes (up to %.0f%%)", d.getMaxDiscountPercent()));
            }
            return new SimpleStringProperty("No");
        });
        discCol.setPrefWidth(115);

        TableColumn<SportsActivity, String> certCol = new TableColumn<>("Certifiable");
        certCol.setCellValueFactory(c -> {
            if (c.getValue() instanceof Certifiable cert) {
                return new SimpleStringProperty(cert.isCertificationValid() ? "Valid" : "Expired");
            }
            return new SimpleStringProperty("N/A");
        });
        certCol.setPrefWidth(82);

        table.getColumns().addAll(List.of(idCol, nameCol, catCol, baseCol, sessionCol, capCol, discCol, certCol));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private ScrollPane buildAddFormPane() {
        Label title = new Label("Add Sports Activity");
        title.getStyleClass().add("card-title");

        typeBox.setItems(FXCollections.observableArrayList(
                "Team Sport", "Individual Sport", "Aquatic", "Fitness Class"));
        typeBox.setValue("Team Sport");
        typeBox.setMaxWidth(Double.MAX_VALUE);
        typeBox.setOnAction(e -> updateSpecificFields());

        skillLevelBox.setItems(FXCollections.observableArrayList(SkillLevel.values()));
        skillLevelBox.setValue(SkillLevel.ALL_LEVELS);
        skillLevelBox.setMaxWidth(Double.MAX_VALUE);

        intensityBox.setItems(FXCollections.observableArrayList("Low", "Medium", "High"));
        intensityBox.setValue("Medium");
        intensityBox.setMaxWidth(Double.MAX_VALUE);

        lifeguardExpiryPicker.setMaxWidth(Double.MAX_VALUE);

        rentalFeeField.setDisable(true);
        equipmentCheck.selectedProperty().addListener((obs, o, selected) -> rentalFeeField.setDisable(!selected));

        nameField.setPromptText("e.g., Sunset Pilates");
        descField.setPromptText("Short description");
        baseFeeField.setPromptText("e.g., 35.00");
        capacityField.setPromptText("e.g., 16");

        Button addBtn = new Button("Create Activity");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setOnAction(e -> handleCreateActivity());

        VBox form = new VBox(8,
                title,
                fieldLabel("Activity Subclass Type"), typeBox,
                fieldLabel("Activity Name"), nameField,
                fieldLabel("Description"), descField,
                fieldLabel("Base Fee ($)"), baseFeeField,
                fieldLabel("Max Capacity"), capacityField,
                specificFieldsBox,
                addBtn
        );
        form.getStyleClass().add("card");
        form.setPadding(new Insets(16));
        updateSpecificFields();

        ScrollPane scroll = new ScrollPane(form);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("form-scroll");
        return scroll;
    }

    private void updateSpecificFields() {
        specificFieldsBox.getChildren().clear();
        String type = typeBox.getValue();
        if ("Team Sport".equals(type)) {
            specificFieldsBox.getChildren().addAll(
                    fieldLabel("Team Size (players/side)"), teamSizeField,
                    fieldLabel("Field Type"), fieldTypeField,
                    refereeCheck
            );
        } else if ("Individual Sport".equals(type)) {
            specificFieldsBox.getChildren().addAll(
                    fieldLabel("Skill Level"), skillLevelBox,
                    equipmentCheck,
                    fieldLabel("Equipment Rental Fee ($)"), rentalFeeField
            );
        } else if ("Aquatic".equals(type)) {
            specificFieldsBox.getChildren().addAll(
                    fieldLabel("Pool Depth (meters)"), poolDepthField,
                    heatedPoolCheck,
                    fieldLabel("Lifeguard Cert ID"), lifeguardCertField,
                    fieldLabel("Cert Expiry Date"), lifeguardExpiryPicker,
                    fieldLabel("Max Discount % (0-40)"), aquaticDiscountField
            );
        } else {
            specificFieldsBox.getChildren().addAll(
                    fieldLabel("Studio Room"), studioRoomField,
                    fieldLabel("Intensity Level"), intensityBox,
                    fieldLabel("Duration (minutes, 15-180)"), durationField,
                    fieldLabel("Max Discount % (0-50)"), fitnessDiscountField
            );
        }
    }

    private void handleCreateActivity() {
        try {
            String id = IdGenerator.nextActivityId();
            String name = nameField.getText();
            String desc = descField.getText();
            double baseFee = UiAlerts.parseDouble(baseFeeField.getText(), "Base Fee");
            int capacity = UiAlerts.parseInt(capacityField.getText(), "Max Capacity");

            SportsActivity activity = switch (typeBox.getValue()) {
                case "Team Sport" -> new TeamSportActivity(
                        id, name, desc, baseFee, capacity,
                        UiAlerts.parseInt(teamSizeField.getText(), "Team Size"),
                        fieldTypeField.getText(),
                        refereeCheck.isSelected()
                );
                case "Individual Sport" -> new IndividualSportActivity(
                        id, name, desc, baseFee, capacity,
                        skillLevelBox.getValue(),
                        equipmentCheck.isSelected(),
                        equipmentCheck.isSelected()
                                ? UiAlerts.parseDouble(rentalFeeField.getText(), "Equipment Rental Fee")
                                : 0.0
                );
                case "Aquatic" -> new AquaticActivity(
                        id, name, desc, baseFee, capacity,
                        UiAlerts.parseDouble(poolDepthField.getText(), "Pool Depth"),
                        heatedPoolCheck.isSelected(),
                        lifeguardCertField.getText(),
                        lifeguardExpiryPicker.getValue(),
                        UiAlerts.parseDouble(aquaticDiscountField.getText(), "Max Discount %")
                );
                default -> new FitnessClassActivity(
                        id, name, desc, baseFee, capacity,
                        studioRoomField.getText(),
                        intensityBox.getValue(),
                        UiAlerts.parseInt(durationField.getText(), "Duration"),
                        UiAlerts.parseDouble(fitnessDiscountField.getText(), "Max Discount %")
                );
            };

            manager.addActivity(activity);
            clearForm();
            applyFilterAndSort();
            statusUpdater.accept("Added activity: " + activity.getName() + " (" + activity.getActivityId() + ")");
        } catch (ClubException ex) {
            UiAlerts.showError("Cannot Create Activity", ex.getMessage());
        }
    }

    private void handleViewDetails() {
        SportsActivity selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a sports activity first.");
            return;
        }
        StringBuilder sb = new StringBuilder(selected.getActivityDetails());
        if (selected instanceof Certifiable cert) {
            sb.append("\n\n[Certifiable Safety Requirements]\n").append(cert.getSafetyRequirements());
        }
        if (selected instanceof Discountable disc) {
            sb.append("\n\n[Discountable]\nEligible: ").append(disc.isDiscountEligible())
                    .append(String.format(Locale.ROOT, " (Max %.1f%%)", disc.getMaxDiscountPercent()));
        }
        UiAlerts.showDetailsDialog("Activity Details — " + selected.getName(), sb.toString());
    }

    private void handleTestDiscount() {
        SportsActivity selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a sports activity first.");
            return;
        }
        if (!(selected instanceof Discountable discountable)) {
            UiAlerts.showInfo("Not Discountable",
                    "'" + selected.getName() + "' (" + selected.getActivityCategory()
                            + ") does NOT implement the Discountable interface.");
            return;
        }
        TextInputDialog dialog = new TextInputDialog(String.valueOf(discountable.getMaxDiscountPercent()));
        dialog.setTitle("Test Discountable Interface");
        dialog.setHeaderText("Apply promotional discount to " + selected.getName());
        dialog.setContentText(String.format(Locale.ROOT, "Discount %% (0 - %.1f):", discountable.getMaxDiscountPercent()));

        Optional<String> input = dialog.showAndWait();
        if (input.isPresent()) {
            try {
                double pct = UiAlerts.parseDouble(input.get(), "Discount %");
                double discounted = manager.applyPromotionalDiscount(discountable, pct);
                UiAlerts.showInfo("Discounted Fee Result",
                        String.format(Locale.ROOT,
                                "Activity: %s%nOriginal Session Fee: $%.2f%nDiscount Applied: %.1f%%%nDiscounted Fee: $%.2f",
                                selected.getName(), selected.calculateSessionFee(), pct, discounted));
                statusUpdater.accept("Applied " + pct + "% promotional quote on " + selected.getName());
            } catch (InvalidInputException ex) {
                UiAlerts.showError("Invalid Discount", ex.getMessage());
            }
        }
    }

    private void handleEnrollMember() {
        SportsActivity selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a sports activity first.");
            return;
        }
        List<Member> members = manager.getAllMembers();
        if (members.isEmpty()) {
            UiAlerts.showInfo("No Members", "No members are registered yet.");
            return;
        }
        ChoiceDialog<Member> dialog = new ChoiceDialog<>(members.get(0), members);
        dialog.setTitle("Enroll Member");
        dialog.setHeaderText("Enroll a member in " + selected.getName());
        dialog.setContentText("Select Member:");
        dialog.showAndWait().ifPresent(member -> {
            try {
                manager.enrollMemberInActivity(member.getId(), selected.getActivityId());
                applyFilterAndSort();
                statusUpdater.accept("Enrolled " + member.getFullName() + " in " + selected.getName());
            } catch (ClubException ex) {
                UiAlerts.showError("Enrollment Failed", ex.getMessage());
            }
        });
    }

    private void handleDeleteActivity() {
        SportsActivity selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a sports activity to delete.");
            return;
        }
        if (UiAlerts.confirm("Delete Activity", "Delete '" + selected.getName() + "' (" + selected.getActivityId() + ")?")) {
            try {
                manager.removeActivity(selected.getActivityId());
                applyFilterAndSort();
                statusUpdater.accept("Deleted activity: " + selected.getName());
            } catch (ClubException ex) {
                UiAlerts.showError("Cannot Delete Activity", ex.getMessage());
            }
        }
    }

    private void applyFilterAndSort() {
        List<SportsActivity> filtered = new ArrayList<>(
                manager.searchActivities(searchField.getText(), categoryFilterBox.getValue())
        );
        String sortMode = sortByBox.getValue();
        if (SORT_NAME_ASC.equals(sortMode)) {
            GenericSorter.sort(filtered, Comparator.comparing(SportsActivity::getName, String.CASE_INSENSITIVE_ORDER));
        } else if (SORT_FEE_DESC.equals(sortMode)) {
            GenericSorter.sort(filtered, Comparator.comparingDouble(SportsActivity::calculateSessionFee).reversed());
        } else if (SORT_SPOTS_DESC.equals(sortMode)) {
            GenericSorter.sort(filtered, Comparator.comparingInt(SportsActivity::getAvailableSpots).reversed());
        } else if (SORT_CATEGORY.equals(sortMode)) {
            GenericSorter.sort(filtered, Comparator.comparing(SportsActivity::getActivityCategory)
                    .thenComparing(SportsActivity::getName, String.CASE_INSENSITIVE_ORDER));
        } else {
            GenericSorter.sort(filtered);
        }
        table.setItems(FXCollections.observableArrayList(filtered));
    }

    private void clearForm() {
        nameField.clear();
        descField.clear();
        baseFeeField.clear();
        capacityField.clear();
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }

    public void refresh() {
        applyFilterAndSort();
    }
}

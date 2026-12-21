package com.sportsclub.ui;

import com.sportsclub.exception.ClubException;
import com.sportsclub.model.Coach;
import com.sportsclub.model.Discountable;
import com.sportsclub.model.FitnessClass;
import com.sportsclub.model.Member;
import com.sportsclub.model.Payment;
import com.sportsclub.model.Schedule;
import com.sportsclub.model.SportsActivity;
import com.sportsclub.model.SwimmingActivity;
import com.sportsclub.model.TeamSport;
import com.sportsclub.model.VipMember;
import com.sportsclub.service.GenericSorter;
import com.sportsclub.service.SportsClubManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Simplified single-window JavaFX UI using a clean 5-tab TabPane layout.
 */
public class MainWindow extends BorderPane {

    private final SportsClubManager manager;

    private final Label summaryLabel = new Label();
    private final Label statusLabel = new Label("Ready.");

    // Shared tables
    private final TableView<SportsActivity> activitiesTable = new TableView<>();
    private final TableView<Member> membersTable = new TableView<>();
    private final TableView<Coach> coachesTable = new TableView<>();
    private final TableView<Schedule> schedulesTable = new TableView<>();
    private final TableView<Payment> paymentsTable = new TableView<>();

    // Activities controls
    private final TextField activitySearchField = new TextField();
    private final ComboBox<String> sortBox = new ComboBox<>();

    // Cross-tab dropdowns kept fresh
    private final ComboBox<SportsActivity> schedActivityBox = new ComboBox<>();
    private final ComboBox<Coach> schedCoachBox = new ComboBox<>();
    private final ComboBox<Member> payMemberBox = new ComboBox<>();
    private final ComboBox<Object> payActivityBox = new ComboBox<>();
    private final Label paySummaryLabel = new Label();
    private Runnable autoFillPaymentFields = () -> {};
    private boolean refreshing;

    public MainWindow(SportsClubManager manager) {
        this.manager = manager;

        setTop(buildHeader());
        setCenter(buildTabs());
        setBottom(buildStatusBar());

        refreshAll();
    }

    private HBox buildHeader() {
        Label title = new Label("Sports Club Management System");
        title.getStyleClass().add("app-title");

        summaryLabel.getStyleClass().add("summary-label");

        Button resetBtn = new Button("Reset Demo");
        resetBtn.setOnAction(e -> {
            manager.loadSampleData();
            refreshAll();
            setStatus("Demo data reloaded.");
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(14, title, spacer, summaryLabel, resetBtn);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("top-bar");
        return bar;
    }

    private TabPane buildTabs() {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabs.getTabs().addAll(
                new Tab("Activities", buildActivitiesTab()),
                new Tab("Members", buildMembersTab()),
                new Tab("Coaches", buildCoachesTab()),
                new Tab("Schedules", buildSchedulesTab()),
                new Tab("Payments", buildPaymentsTab())
        );

        tabs.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> refreshAll());
        return tabs;
    }

    private HBox buildStatusBar() {
        HBox bar = new HBox(statusLabel);
        bar.getStyleClass().add("status-bar");
        return bar;
    }

    // ======================== 1. Activities Tab ========================

    private VBox buildActivitiesTab() {
        activitySearchField.setPromptText("Search activity...");
        activitySearchField.textProperty().addListener((obs, o, n) -> refreshActivities());

        sortBox.setItems(FXCollections.observableArrayList(
                "Fee Low → High (Comparable)", "Name A–Z", "Fee High → Low"));
        sortBox.setValue("Fee Low → High (Comparable)");
        sortBox.setOnAction(e -> {
            refreshActivities();
            setStatus("Sorted via GenericSorter: " + sortBox.getValue());
        });

        Button sortBtn = new Button("Sort");
        sortBtn.getStyleClass().add("btn-primary");
        sortBtn.setOnAction(e -> {
            refreshActivities();
            setStatus("Sorted via GenericSorter: " + sortBox.getValue());
        });

        HBox topRow = new HBox(8, activitySearchField, sortBox, sortBtn);
        HBox.setHgrow(activitySearchField, Priority.ALWAYS);

        TableColumn<SportsActivity, String> idCol = col("ID", a -> a.getId(), 75);
        TableColumn<SportsActivity, String> nameCol = col("Name", a -> a.getName(), 180);
        TableColumn<SportsActivity, String> catCol = col("Category", a -> a.getCategory(), 110);
        TableColumn<SportsActivity, String> baseCol = col("Base Fee", a -> money(a.getBaseFee()), 80);
        TableColumn<SportsActivity, String> feeCol = col("Session Fee", a -> money(a.calculateSessionFee()), 90);
        TableColumn<SportsActivity, String> capCol = col("Capacity", a -> a.getEnrolledCount() + "/" + a.getMaxCapacity(), 80);
        TableColumn<SportsActivity, String> discCol = col("Discountable", a ->
                a instanceof Discountable d ? "Up to " + (int) d.getMaxDiscount() + "%" : "No", 95);
        activitiesTable.getColumns().addAll(List.of(idCol, nameCol, catCol, baseCol, feeCol, capCol, discCol));
        activitiesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(activitiesTable, Priority.ALWAYS);

        // Compact add bar
        ComboBox<String> typeBox = new ComboBox<>(FXCollections.observableArrayList("Team Sport", "Fitness Class", "Swimming"));
        typeBox.setValue("Team Sport");
        TextField nameField = prompt("Name", 130);
        TextField feeField = prompt("Base Fee", 75);
        TextField capField = prompt("Capacity", 70);
        TextField extraField = prompt("Team Size (2+)", 100);
        extraField.setText("5");
        CheckBox flagCheck = new CheckBox("Referee (+$15)");

        typeBox.setOnAction(e -> {
            switch (typeBox.getValue()) {
                case "Fitness Class" -> {
                    extraField.setPromptText("Minutes (15-180)");
                    extraField.setText("60");
                    flagCheck.setText("Discountable 25%");
                    flagCheck.setSelected(true);
                }
                case "Swimming" -> {
                    extraField.setPromptText("Depth (m)");
                    extraField.setText("2.0");
                    flagCheck.setText("Heated (+$12)");
                    flagCheck.setSelected(true);
                }
                default -> {
                    extraField.setPromptText("Team Size (2+)");
                    extraField.setText("5");
                    flagCheck.setText("Referee (+$15)");
                    flagCheck.setSelected(false);
                }
            }
        });

        Button addBtn = new Button("Add Activity");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> {
            try {
                double base = parseDouble(feeField.getText(), "Base Fee");
                int cap = parseInt(capField.getText(), "Capacity");
                String type = typeBox.getValue();
                SportsActivity activity = switch (type) {
                    case "Fitness Class" -> {
                        int minutes = parseInt(extraField.getText(), "Minutes");
                        yield new FitnessClass(manager.nextActivityId(), nameField.getText(), base, cap,
                                "Main Studio", minutes, flagCheck.isSelected() ? 25.0 : 0.0);
                    }
                    case "Swimming" -> {
                        double depth = parseDouble(extraField.getText(), "Depth");
                        yield new SwimmingActivity(manager.nextActivityId(), nameField.getText(), base, cap,
                                depth, flagCheck.isSelected(), 20.0);
                    }
                    default -> {
                        int teamSize = parseInt(extraField.getText(), "Team Size");
                        yield new TeamSport(manager.nextActivityId(), nameField.getText(), base, cap,
                                teamSize, flagCheck.isSelected());
                    }
                };
                manager.addActivity(activity);
                nameField.clear();
                feeField.clear();
                capField.clear();
                refreshAll();
                setStatus("Added activity: " + activity.getName());
            } catch (Exception ex) {
                showError("Cannot Add Activity", ex.getMessage());
            }
        });

        HBox addRow = new HBox(8, typeBox, nameField, feeField, capField, extraField, flagCheck, addBtn);
        addRow.setAlignment(Pos.CENTER_LEFT);

        // Action buttons
        Button detailsBtn = new Button("Details");
        detailsBtn.setOnAction(e -> {
            SportsActivity sel = activitiesTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showInfo("Select Activity", "Please select an activity first.");
                return;
            }
            showTextDialog("Activity Details", sel.getDetails());
        });

        Button discountBtn = new Button("Apply Discount");
        discountBtn.setOnAction(e -> handleApplyDiscount());

        Button enrollBtn = new Button("Enroll Member");
        enrollBtn.setOnAction(e -> handleEnrollMember());

        Button unenrollBtn = new Button("Unenroll Member");
        unenrollBtn.setOnAction(e -> handleUnenrollMember());

        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> {
            SportsActivity sel = activitiesTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showInfo("No Selection", "Please select an activity to delete.");
                return;
            }
            try {
                manager.removeActivity(sel.getId());
                refreshAll();
                setStatus("Deleted activity: " + sel.getName());
            } catch (ClubException ex) {
                showError("Cannot Delete Activity", ex.getMessage());
            }
        });

        HBox actions = new HBox(8, detailsBtn, discountBtn, enrollBtn, unenrollBtn, deleteBtn);

        VBox box = new VBox(10, topRow, activitiesTable, addRow, actions);
        box.setPadding(new Insets(12));
        return box;
    }

    private void handleApplyDiscount() {
        SportsActivity sel = activitiesTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showInfo("Select Activity", "Please select an activity first.");
            return;
        }
        if (!(sel instanceof Discountable d)) {
            showInfo("Not Discountable", sel.getName() + " does not implement Discountable.");
            return;
        }
        TextInputDialog dialog = new TextInputDialog(String.valueOf(d.getMaxDiscount()));
        dialog.setTitle("Apply Discount");
        dialog.setHeaderText(sel.getName() + " (max " + d.getMaxDiscount() + "%)");
        dialog.setContentText("Discount %:");
        dialog.showAndWait().ifPresent(input -> {
            try {
                double pct = parseDouble(input, "Discount %");
                double result = manager.applyDiscount(d, pct);
                showInfo("Discounted Fee", String.format(Locale.ROOT,
                        "Original: %s%nDiscount: %.1f%%%nFinal Fee: %s",
                        money(sel.calculateSessionFee()), pct, money(result)));
            } catch (Exception ex) {
                showError("Invalid Discount", ex.getMessage());
            }
        });
    }

    private void handleEnrollMember() {
        SportsActivity sel = activitiesTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showInfo("Select Activity", "Please select an activity first.");
            return;
        }
        List<Member> members = manager.getAllMembers();
        if (members.isEmpty()) {
            showInfo("No Members", "Add a member first.");
            return;
        }
        ChoiceDialog<Member> dialog = new ChoiceDialog<>(members.get(0), members);
        dialog.setTitle("Enroll Member");
        dialog.setHeaderText("Enroll in " + sel.getName());
        dialog.setContentText("Member:");
        dialog.showAndWait().ifPresent(m -> {
            try {
                manager.enrollMemberInActivity(m.getId(), sel.getId());
                refreshAll();
                setStatus("Enrolled " + m.getName() + " in " + sel.getName());
            } catch (ClubException ex) {
                showError("Enrollment Failed", ex.getMessage());
            }
        });
    }

    private void handleUnenrollMember() {
        SportsActivity sel = activitiesTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showInfo("Select Activity", "Please select an activity first.");
            return;
        }
        List<Member> enrolled = new ArrayList<>();
        for (String memberId : sel.getEnrolledMemberIds()) {
            try {
                enrolled.add(manager.findMemberById(memberId));
            } catch (ClubException ignored) {
                // Skip if member no longer exists.
            }
        }
        if (enrolled.isEmpty()) {
            showInfo("No Enrolled Members", "No members are currently enrolled in " + sel.getName() + ".");
            return;
        }
        ChoiceDialog<Member> dialog = new ChoiceDialog<>(enrolled.get(0), enrolled);
        dialog.setTitle("Unenroll Member");
        dialog.setHeaderText("Unenroll from " + sel.getName());
        dialog.setContentText("Member:");
        dialog.showAndWait().ifPresent(m -> {
            try {
                manager.unenrollMemberFromActivity(m.getId(), sel.getId());
                refreshAll();
                setStatus("Unenrolled " + m.getName() + " from " + sel.getName());
            } catch (ClubException ex) {
                showError("Unenroll Failed", ex.getMessage());
            }
        });
    }

    // ======================== 2. Members Tab ========================

    private VBox buildMembersTab() {
        membersTable.getColumns().addAll(List.of(
                col("ID", Member::getId, 80),
                col("Name", Member::getName, 160),
                col("Email", Member::getEmail, 190),
                col("Phone", Member::getPhone, 120),
                col("Tier", Member::getTier, 75),
                col("Discount", m -> String.format(Locale.ROOT, "%.0f%%", m.getDiscountRate()), 75),
                col("Enrolled", m -> String.valueOf(m.getEnrolledCount()), 75)
        ));
        membersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(membersTable, Priority.ALWAYS);

        TextField nameField = prompt("Name", 130);
        TextField emailField = prompt("Email", 160);
        TextField phoneField = prompt("Phone", 110);
        CheckBox vipCheck = new CheckBox("VIP");
        TextField discountField = prompt("Discount %", 80);
        discountField.setText("20");
        discountField.setDisable(true);
        vipCheck.selectedProperty().addListener((obs, o, sel) -> discountField.setDisable(!sel));

        Button addBtn = new Button("Add Member");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> {
            try {
                Member m;
                if (vipCheck.isSelected()) {
                    double discount = parseDouble(discountField.getText(), "Discount %");
                    m = new VipMember(manager.nextMemberId(), nameField.getText(),
                            emailField.getText(), phoneField.getText(), discount);
                } else {
                    m = new Member(manager.nextMemberId(), nameField.getText(),
                            emailField.getText(), phoneField.getText());
                }
                manager.addMember(m);
                nameField.clear();
                emailField.clear();
                phoneField.clear();
                refreshAll();
                setStatus("Added " + m.getRole() + ": " + m.getName());
            } catch (Exception ex) {
                showError("Cannot Add Member", ex.getMessage());
            }
        });

        HBox addRow = new HBox(8, nameField, emailField, phoneField, vipCheck, discountField, addBtn);
        addRow.setAlignment(Pos.CENTER_LEFT);

        Button detailsBtn = new Button("Details");
        detailsBtn.setOnAction(e -> {
            Member sel = membersTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showInfo("Select Member", "Please select a member first.");
                return;
            }
            StringBuilder sb = new StringBuilder(sel.getDetails());
            sb.append("\n\nEnrolled Activities:");
            if (sel.getEnrolledActivityIds().isEmpty()) {
                sb.append("\n(None)");
            } else {
                for (String activityId : sel.getEnrolledActivityIds()) {
                    try {
                        SportsActivity a = manager.findActivityById(activityId);
                        sb.append("\n - ").append(a.getName()).append(" (").append(a.getCategory()).append(")");
                    } catch (ClubException ignored) {
                        sb.append("\n - ").append(activityId);
                    }
                }
            }
            showTextDialog("Member Details — " + sel.getName(), sb.toString());
        });

        Button upgradeBtn = new Button("Upgrade to VIP");
        upgradeBtn.setOnAction(e -> {
            Member sel = membersTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showInfo("Select Member", "Please select a member first.");
                return;
            }
            if (sel instanceof VipMember) {
                showInfo("Already VIP", sel.getName() + " is already a VIP Member.");
                return;
            }
            TextInputDialog dialog = new TextInputDialog("20");
            dialog.setTitle("Upgrade to VIP");
            dialog.setHeaderText("Upgrade " + sel.getName() + " to VIP Member");
            dialog.setContentText("VIP Discount % (5-50):");
            dialog.showAndWait().ifPresent(input -> {
                try {
                    manager.upgradeToVip(sel.getId(), parseDouble(input, "VIP Discount %"));
                    refreshAll();
                    setStatus("Upgraded " + sel.getName() + " to VIP.");
                } catch (Exception ex) {
                    showError("Upgrade Failed", ex.getMessage());
                }
            });
        });

        Button demoteBtn = new Button("Demote to Regular");
        demoteBtn.setOnAction(e -> {
            Member sel = membersTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showInfo("Select Member", "Please select a member first.");
                return;
            }
            if (!(sel instanceof VipMember)) {
                showInfo("Already Regular", sel.getName() + " is already a Regular Member.");
                return;
            }
            try {
                manager.demoteToRegular(sel.getId());
                refreshAll();
                setStatus("Demoted " + sel.getName() + " to Regular Member.");
            } catch (ClubException ex) {
                showError("Demote Failed", ex.getMessage());
            }
        });

        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> {
            Member sel = membersTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showInfo("No Selection", "Please select a member to delete.");
                return;
            }
            try {
                manager.removeMember(sel.getId());
                refreshAll();
                setStatus("Deleted member: " + sel.getName());
            } catch (ClubException ex) {
                showError("Delete Failed", ex.getMessage());
            }
        });

        HBox actions = new HBox(8, detailsBtn, upgradeBtn, demoteBtn, deleteBtn);
        VBox box = new VBox(10, membersTable, addRow, actions);
        box.setPadding(new Insets(12));
        return box;
    }

    // ======================== 3. Coaches Tab ========================

    private VBox buildCoachesTab() {
        coachesTable.getColumns().addAll(List.of(
                col("ID", Coach::getId, 80),
                col("Name", Coach::getName, 150),
                col("Email", Coach::getEmail, 180),
                col("Phone", Coach::getPhone, 120),
                col("Specialization", Coach::getSpecialization, 140),
                col("Rate/hr", c -> money(c.getHourlyRate()), 85)
        ));
        coachesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(coachesTable, Priority.ALWAYS);

        TextField nameField = prompt("Name", 130);
        TextField emailField = prompt("Email", 155);
        TextField phoneField = prompt("Phone", 110);
        TextField specField = prompt("Specialization", 120);
        TextField rateField = prompt("Rate/hr", 75);

        Button addBtn = new Button("Add Coach");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> {
            try {
                double rate = parseDouble(rateField.getText(), "Rate/hr");
                Coach c = new Coach(manager.nextCoachId(), nameField.getText(), emailField.getText(),
                        phoneField.getText(), specField.getText(), rate);
                manager.addCoach(c);
                nameField.clear();
                emailField.clear();
                phoneField.clear();
                specField.clear();
                rateField.clear();
                refreshAll();
                setStatus("Added coach: " + c.getName());
            } catch (Exception ex) {
                showError("Cannot Add Coach", ex.getMessage());
            }
        });

        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> {
            Coach sel = coachesTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showInfo("No Selection", "Please select a coach to delete.");
                return;
            }
            try {
                manager.removeCoach(sel.getId());
                refreshAll();
                setStatus("Deleted coach: " + sel.getName());
            } catch (ClubException ex) {
                showError("Cannot Delete Coach", ex.getMessage());
            }
        });

        HBox addRow = new HBox(8, nameField, emailField, phoneField, specField, rateField, addBtn);
        addRow.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(10, coachesTable, addRow, new HBox(8, deleteBtn));
        box.setPadding(new Insets(12));
        return box;
    }

    // ======================== 4. Schedules Tab ========================

    private VBox buildSchedulesTab() {
        schedulesTable.getColumns().addAll(List.of(
                col("ID", Schedule::getId, 80),
                col("Day", s -> s.getDay().toString(), 100),
                col("Time", Schedule::getTimeRange, 110),
                col("Activity", s -> s.getActivity().getName(), 180),
                col("Coach", s -> s.getCoach().getName(), 130),
                col("Facility", Schedule::getFacility, 130)
        ));
        schedulesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(schedulesTable, Priority.ALWAYS);

        schedActivityBox.setPrefWidth(165);
        schedCoachBox.setPrefWidth(140);
        ComboBox<DayOfWeek> dayBox = new ComboBox<>(FXCollections.observableArrayList(DayOfWeek.values()));
        dayBox.setValue(DayOfWeek.SUNDAY);
        TextField startField = prompt("Start HH:mm", 75);
        startField.setText("10:00");
        TextField endField = prompt("End HH:mm", 75);
        endField.setText("11:30");
        TextField facField = prompt("Facility", 105);

        Button addBtn = new Button("Add Schedule");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> {
            try {
                LocalTime start = parseTime(startField.getText(), "Start Time");
                LocalTime end = parseTime(endField.getText(), "End Time");
                Schedule s = new Schedule(manager.nextScheduleId(), schedActivityBox.getValue(),
                        schedCoachBox.getValue(), dayBox.getValue(), start, end, facField.getText());
                manager.addSchedule(s);
                facField.clear();
                refreshAll();
                setStatus("Added schedule: " + s.getId());
            } catch (Exception ex) {
                showError("Schedule Error", ex.getMessage());
            }
        });

        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> {
            Schedule sel = schedulesTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showInfo("No Selection", "Please select a schedule to delete.");
                return;
            }
            try {
                manager.removeSchedule(sel.getId());
                refreshAll();
                setStatus("Deleted schedule: " + sel.getId());
            } catch (ClubException ex) {
                showError("Delete Failed", ex.getMessage());
            }
        });

        HBox addRow = new HBox(8, schedActivityBox, schedCoachBox, dayBox, startField, endField, facField, addBtn);
        addRow.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(10, schedulesTable, addRow, new HBox(8, deleteBtn));
        box.setPadding(new Insets(12));
        return box;
    }

    // ======================== 5. Payments Tab ========================

    private VBox buildPaymentsTab() {
        paySummaryLabel.getStyleClass().add("summary-label");

        paymentsTable.getColumns().addAll(List.of(
                col("ID", Payment::getId, 75),
                col("Member", p -> p.getMember().getName(), 135),
                col("Description", Payment::getDescription, 200),
                col("Method", p -> p.getMethod().name(), 75),
                col("Gross", p -> money(p.getGrossAmount()), 80),
                col("Disc.", p -> String.format(Locale.ROOT, "%.0f%%", p.getDiscountPercent()), 60),
                col("Net", p -> money(p.calculateNetAmount()), 80),
                col("Status", Payment::getStatus, 85)
        ));
        paymentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(paymentsTable, Priority.ALWAYS);

        payMemberBox.setPrefWidth(145);
        payActivityBox.setPrefWidth(160);
        ComboBox<Payment.Method> methodBox = new ComboBox<>(FXCollections.observableArrayList(Payment.Method.values()));
        methodBox.setPrefWidth(85);
        methodBox.setValue(Payment.Method.CASH);
        TextField amountField = prompt("Amount", 70);
        amountField.setText("50.00");
        TextField discountField = prompt("Disc %", 55);
        discountField.setText("0");
        TextField descField = prompt("Description", 135);
        descField.setText("Membership fee");

        autoFillPaymentFields = () -> {
            Member m = payMemberBox.getValue();
            SportsActivity a = payActivityBox.getValue() instanceof SportsActivity sa ? sa : null;
            if (m != null) {
                double gross = a != null ? a.calculateSessionFee() : 50.0;
                double disc = manager.calculateSuggestedDiscount(m, a);
                amountField.setText(String.format(Locale.ROOT, "%.2f", gross));
                discountField.setText(String.format(Locale.ROOT, "%.0f", disc));
                descField.setText(a != null ? a.getName() + " fee" : m.getTier() + " membership fee");
            }
        };
        payMemberBox.setOnAction(e -> {
            if (!refreshing) {
                autoFillPaymentFields.run();
            }
        });
        payActivityBox.setOnAction(e -> {
            if (!refreshing) {
                autoFillPaymentFields.run();
            }
        });

        Button recordBtn = new Button("Record Payment");
        recordBtn.getStyleClass().add("btn-primary");
        recordBtn.setOnAction(e -> {
            try {
                Member m = payMemberBox.getValue();
                SportsActivity a = payActivityBox.getValue() instanceof SportsActivity sa ? sa : null;
                double amount = parseDouble(amountField.getText(), "Amount");
                double discount = parseDouble(discountField.getText(), "Discount %");
                Payment p = new Payment(manager.nextPaymentId(), m, a, methodBox.getValue(),
                        amount, discount, descField.getText());
                manager.recordPayment(p);
                refreshAll();
                showTextDialog("Payment Receipt", p.getReceipt());
                setStatus("Recorded payment " + p.getId() + " (" + money(p.calculateNetAmount()) + ")");
            } catch (Exception ex) {
                showError("Payment Error", ex.getMessage());
            }
        });

        HBox addRow = new HBox(8, payMemberBox, payActivityBox, methodBox, amountField, discountField, descField, recordBtn);
        addRow.setAlignment(Pos.CENTER_LEFT);

        Button receiptBtn = new Button("Receipt");
        receiptBtn.setOnAction(e -> {
            Payment sel = paymentsTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showInfo("No Selection", "Please select a payment to view its receipt.");
                return;
            }
            showTextDialog("Receipt — " + sel.getId(), sel.getReceipt());
        });

        Button refundBtn = new Button("Refund");
        refundBtn.getStyleClass().add("btn-danger");
        refundBtn.setOnAction(e -> {
            Payment sel = paymentsTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showInfo("No Selection", "Please select a payment to refund.");
                return;
            }
            try {
                manager.refundPayment(sel.getId());
                refreshAll();
                setStatus("Refunded payment " + sel.getId());
            } catch (ClubException ex) {
                showError("Refund Failed", ex.getMessage());
            }
        });

        VBox box = new VBox(10, paySummaryLabel, paymentsTable, addRow, new HBox(8, receiptBtn, refundBtn));
        box.setPadding(new Insets(12));
        return box;
    }

    // ======================== Refresh & Helpers ========================

    private void refreshAll() {
        refreshing = true;
        try {
            summaryLabel.setText(String.format(Locale.ROOT,
                    "Members: %d  |  Coaches: %d  |  Activities: %d  |  Schedules: %d  |  Revenue: %s",
                    manager.getAllMembers().size(), manager.getAllCoaches().size(),
                    manager.getAllActivities().size(), manager.getAllSchedules().size(),
                    money(manager.getTotalRevenue())));

            refreshActivities();

            membersTable.getItems().setAll(manager.getAllMembers());
            membersTable.refresh();

            coachesTable.getItems().setAll(manager.getAllCoaches());
            coachesTable.refresh();

            schedulesTable.getItems().setAll(manager.getAllSchedules());
            schedulesTable.refresh();

            paymentsTable.getItems().setAll(manager.getAllPayments());
            paymentsTable.refresh();

            paySummaryLabel.setText(String.format(Locale.ROOT,
                    "Total Revenue (Paid): %s   |   Total Refunded: %s",
                    money(manager.getTotalRevenue()), money(manager.getTotalRefunded())));

            // Sync dropdowns with fresh object instances so upgrades/demotions/resets reflect immediately.
            syncComboBox(schedActivityBox, manager.getAllActivities(), SportsActivity::getId);
            syncComboBox(schedCoachBox, manager.getAllCoaches(), Coach::getId);
            syncComboBox(payMemberBox, manager.getAllMembers(), Member::getId);

            Object prevPayActivity = payActivityBox.getValue();
            String prevActId = prevPayActivity instanceof SportsActivity sa ? sa.getId() : null;
            List<Object> payChoices = new ArrayList<>();
            payChoices.add("Membership Fee");
            payChoices.addAll(manager.getAllActivities());
            payActivityBox.getItems().setAll(payChoices);
            Object freshPayAct = "Membership Fee";
            if (prevActId != null) {
                for (SportsActivity a : manager.getAllActivities()) {
                    if (a.getId().equals(prevActId)) {
                        freshPayAct = a;
                        break;
                    }
                }
            }
            payActivityBox.setValue(null);
            payActivityBox.setValue(freshPayAct);

            autoFillPaymentFields.run();
        } finally {
            refreshing = false;
        }
    }

    private void refreshActivities() {
        String query = activitySearchField.getText() == null ? "" : activitySearchField.getText().trim().toLowerCase(Locale.ROOT);
        List<SportsActivity> list = new ArrayList<>();
        for (SportsActivity a : manager.getAllActivities()) {
            if (query.isEmpty() || a.getName().toLowerCase(Locale.ROOT).contains(query)
                    || a.getCategory().toLowerCase(Locale.ROOT).contains(query)) {
                list.add(a);
            }
        }
        String sort = sortBox.getValue();
        if ("Name A–Z".equals(sort)) {
            GenericSorter.sort(list, Comparator.comparing(SportsActivity::getName, String.CASE_INSENSITIVE_ORDER));
        } else if ("Fee High → Low".equals(sort)) {
            GenericSorter.sort(list, Comparator.comparingDouble(SportsActivity::calculateSessionFee).reversed());
        } else {
            GenericSorter.sort(list);
        }
        activitiesTable.getItems().setAll(list);
        activitiesTable.refresh();
    }

    private static <T> void syncComboBox(ComboBox<T> box, List<T> freshItems, Function<T, String> idExtractor) {
        T previous = box.getValue();
        String previousId = previous != null ? idExtractor.apply(previous) : null;
        box.getItems().setAll(freshItems);
        T freshSelection = null;
        if (previousId != null) {
            for (T item : freshItems) {
                if (previousId.equals(idExtractor.apply(item))) {
                    freshSelection = item;
                    break;
                }
            }
        }
        if (freshSelection == null && !freshItems.isEmpty()) {
            freshSelection = freshItems.get(0);
        }
        box.setValue(null);
        box.setValue(freshSelection);
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg);
    }

    private static <T> TableColumn<T, String> col(String title, java.util.function.Function<T, String> mapper, double width) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setCellValueFactory(cell -> new SimpleStringProperty(mapper.apply(cell.getValue())));
        c.setPrefWidth(width);
        return c;
    }

    private static TextField prompt(String text, double width) {
        TextField tf = new TextField();
        tf.setPromptText(text);
        tf.setPrefWidth(width);
        return tf;
    }

    private static String money(double value) {
        return String.format(Locale.ROOT, "$%.2f", value);
    }

    private static double parseDouble(String text, String field) {
        try {
            return Double.parseDouble(text.trim());
        } catch (Exception ex) {
            throw new IllegalArgumentException(field + " must be a valid number.");
        }
    }

    private static int parseInt(String text, String field) {
        try {
            return Integer.parseInt(text.trim());
        } catch (Exception ex) {
            throw new IllegalArgumentException(field + " must be a whole number.");
        }
    }

    private static LocalTime parseTime(String text, String field) {
        try {
            return LocalTime.parse(text.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(field + " must use HH:mm format (e.g., 18:00).");
        }
    }

    private static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.showAndWait();
    }

    private static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.showAndWait();
    }

    private static void showTextDialog(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        TextArea area = new TextArea(content);
        area.setEditable(false);
        area.setPrefSize(480, 260);
        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }
}

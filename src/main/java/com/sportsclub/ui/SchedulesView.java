package com.sportsclub.ui;

import com.sportsclub.exception.ClubException;
import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.person.Coach;
import com.sportsclub.model.person.Member;
import com.sportsclub.model.schedule.Schedule;
import com.sportsclub.service.SportsClubManager;
import com.sportsclub.util.IdGenerator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Manages weekly schedules, conflict checks (coach, facility, member), and session rosters.
 */
public class SchedulesView extends HBox {

    private final SportsClubManager manager;
    private final Consumer<String> statusUpdater;

    private final ComboBox<String> dayFilterBox = new ComboBox<>();
    private final ComboBox<String> coachFilterBox = new ComboBox<>();
    private final TableView<Schedule> table = new TableView<>();

    // Create Schedule Form
    private final ComboBox<SportsActivity> activityBox = new ComboBox<>();
    private final ComboBox<Coach> coachBox = new ComboBox<>();
    private final ComboBox<DayOfWeek> dayBox = new ComboBox<>();
    private final TextField startTimeField = new TextField("10:00");
    private final TextField endTimeField = new TextField("11:30");
    private final TextField facilityField = new TextField("Main Field");
    private final TextField maxParticipantsField = new TextField("10");

    public SchedulesView(SportsClubManager manager, Consumer<String> statusUpdater) {
        this.manager = manager;
        this.statusUpdater = statusUpdater;
        setSpacing(16);

        VBox leftPane = buildTablePane();
        HBox.setHgrow(leftPane, Priority.ALWAYS);

        ScrollPane rightPane = buildCreateFormPane();
        rightPane.setPrefWidth(315);
        rightPane.setMinWidth(295);

        getChildren().addAll(leftPane, rightPane);
        refresh();
    }

    private VBox buildTablePane() {
        List<String> days = new ArrayList<>();
        days.add("All Days");
        for (DayOfWeek day : DayOfWeek.values()) {
            days.add(day.name());
        }
        dayFilterBox.setItems(FXCollections.observableArrayList(days));
        dayFilterBox.setValue("All Days");
        dayFilterBox.setOnAction(e -> applyFilter());

        coachFilterBox.setOnAction(e -> applyFilter());

        HBox filterRow = new HBox(10, new Label("Day:"), dayFilterBox, new Label("Coach:"), coachFilterBox);

        buildColumns();
        VBox.setVgrow(table, Priority.ALWAYS);

        Button enrollBtn = new Button("Enroll Member");
        enrollBtn.getStyleClass().add("btn-success");
        enrollBtn.setOnAction(e -> handleEnroll());

        Button unenrollBtn = new Button("Unenroll Member");
        unenrollBtn.getStyleClass().add("btn-secondary");
        unenrollBtn.setOnAction(e -> handleUnenroll());

        Button rosterBtn = new Button("View Roster");
        rosterBtn.getStyleClass().add("btn-secondary");
        rosterBtn.setOnAction(e -> handleViewRoster());

        Button deleteBtn = new Button("Delete Schedule");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> handleDelete());

        HBox actions = new HBox(8, enrollBtn, unenrollBtn, rosterBtn, deleteBtn);

        VBox card = new VBox(12, filterRow, table, actions);
        card.getStyleClass().add("card");
        return card;
    }

    private void buildColumns() {
        TableColumn<Schedule, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getScheduleId()));
        idCol.setPrefWidth(78);

        TableColumn<Schedule, String> dayCol = new TableColumn<>("Day");
        dayCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDayOfWeek().toString()));
        dayCol.setPrefWidth(100);

        TableColumn<Schedule, String> timeCol = new TableColumn<>("Time Slot");
        timeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTimeRangeFormatted()));
        timeCol.setPrefWidth(108);

        TableColumn<Schedule, String> actCol = new TableColumn<>("Activity");
        actCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getActivity().getName()));
        actCol.setPrefWidth(190);

        TableColumn<Schedule, String> coachCol = new TableColumn<>("Coach");
        coachCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCoach().getFullName()));
        coachCol.setPrefWidth(135);

        TableColumn<Schedule, String> facCol = new TableColumn<>("Facility");
        facCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFacility()));
        facCol.setPrefWidth(120);

        TableColumn<Schedule, String> capCol = new TableColumn<>("Participants");
        capCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getRegisteredCount() + " / " + c.getValue().getMaxParticipants()));
        capCol.setPrefWidth(92);

        table.getColumns().addAll(List.of(idCol, dayCol, timeCol, actCol, coachCol, facCol, capCol));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private ScrollPane buildCreateFormPane() {
        Label title = new Label("Create Schedule");
        title.getStyleClass().add("card-title");

        activityBox.setMaxWidth(Double.MAX_VALUE);
        activityBox.setOnAction(e -> {
            SportsActivity selected = activityBox.getValue();
            if (selected != null) {
                maxParticipantsField.setText(String.valueOf(selected.getMaxCapacity()));
            }
        });
        coachBox.setMaxWidth(Double.MAX_VALUE);
        dayBox.setItems(FXCollections.observableArrayList(DayOfWeek.values()));
        dayBox.setValue(DayOfWeek.SUNDAY);
        dayBox.setMaxWidth(Double.MAX_VALUE);

        startTimeField.setPromptText("HH:mm (e.g. 09:00)");
        endTimeField.setPromptText("HH:mm (e.g. 10:30)");

        Button addBtn = new Button("Create Schedule");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setOnAction(e -> handleCreateSchedule());

        VBox form = new VBox(8,
                title,
                fieldLabel("Sports Activity"), activityBox,
                fieldLabel("Assigned Coach"), coachBox,
                fieldLabel("Day of Week"), dayBox,
                fieldLabel("Start Time (HH:mm)"), startTimeField,
                fieldLabel("End Time (HH:mm)"), endTimeField,
                fieldLabel("Facility / Room"), facilityField,
                fieldLabel("Max Participants"), maxParticipantsField,
                addBtn
        );
        form.getStyleClass().add("card");
        form.setPadding(new Insets(16));

        ScrollPane scroll = new ScrollPane(form);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("form-scroll");
        return scroll;
    }

    private void handleCreateSchedule() {
        try {
            SportsActivity activity = activityBox.getValue();
            Coach coach = coachBox.getValue();
            if (activity == null) {
                throw new InvalidInputException("Activity", "please select a sports activity.");
            }
            if (coach == null) {
                throw new InvalidInputException("Coach", "please select a coach.");
            }
            LocalTime start = parseTime(startTimeField.getText(), "Start Time");
            LocalTime end = parseTime(endTimeField.getText(), "End Time");
            int maxParticipants = UiAlerts.parseInt(maxParticipantsField.getText(), "Max Participants");

            Schedule schedule = new Schedule(
                    IdGenerator.nextScheduleId(),
                    activity,
                    coach,
                    dayBox.getValue(),
                    start,
                    end,
                    facilityField.getText(),
                    maxParticipants
            );
            manager.addSchedule(schedule);
            applyFilter();
            statusUpdater.accept("Created schedule " + schedule.getScheduleId() + " for " + activity.getName());
        } catch (ClubException ex) {
            UiAlerts.showError("Cannot Create Schedule", ex.getMessage());
        }
    }

    private void handleEnroll() {
        Schedule selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a schedule first.");
            return;
        }
        List<Member> members = manager.getAllMembers();
        if (members.isEmpty()) {
            UiAlerts.showInfo("No Members", "No members are registered yet.");
            return;
        }
        ChoiceDialog<Member> dialog = new ChoiceDialog<>(members.get(0), members);
        dialog.setTitle("Enroll Member in Schedule");
        dialog.setHeaderText(selected.getActivity().getName() + " — " + selected.getDayOfWeek() + " " + selected.getTimeRangeFormatted());
        dialog.setContentText("Select Member:");
        dialog.showAndWait().ifPresent(member -> {
            try {
                manager.enrollMemberInSchedule(member.getId(), selected.getScheduleId());
                applyFilter();
                statusUpdater.accept("Enrolled " + member.getFullName() + " in " + selected.getScheduleId());
            } catch (ClubException ex) {
                UiAlerts.showError("Enrollment Failed", ex.getMessage());
            }
        });
    }

    private void handleUnenroll() {
        Schedule selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a schedule first.");
            return;
        }
        if (selected.getRegisteredMemberIds().isEmpty()) {
            UiAlerts.showInfo("Empty Roster", "No members are currently registered in this schedule.");
            return;
        }
        List<Member> registered = new ArrayList<>();
        for (String memberId : selected.getRegisteredMemberIds()) {
            try {
                registered.add(manager.findMemberById(memberId));
            } catch (ClubException ignored) {
                // Skip if missing.
            }
        }
        ChoiceDialog<Member> dialog = new ChoiceDialog<>(registered.get(0), registered);
        dialog.setTitle("Unenroll Member");
        dialog.setHeaderText("Remove a member from " + selected.getScheduleId());
        dialog.setContentText("Select Member:");
        dialog.showAndWait().ifPresent(member -> {
            try {
                manager.unenrollMemberFromSchedule(member.getId(), selected.getScheduleId());
                applyFilter();
                statusUpdater.accept("Unenrolled " + member.getFullName() + " from " + selected.getScheduleId());
            } catch (ClubException ex) {
                UiAlerts.showError("Unenroll Failed", ex.getMessage());
            }
        });
    }

    private void handleViewRoster() {
        Schedule selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a schedule first.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Schedule ID : ").append(selected.getScheduleId()).append("\n");
        sb.append("Activity    : ").append(selected.getActivity().getName()).append("\n");
        sb.append("Coach       : ").append(selected.getCoach().getFullName()).append("\n");
        sb.append("Day & Time  : ").append(selected.getDayOfWeek()).append(" ").append(selected.getTimeRangeFormatted()).append("\n");
        sb.append("Facility    : ").append(selected.getFacility()).append("\n");
        sb.append("Occupancy   : ").append(selected.getRegisteredCount()).append(" / ").append(selected.getMaxParticipants()).append("\n\n");
        sb.append("--- Registered Members ---\n");
        if (selected.getRegisteredMemberIds().isEmpty()) {
            sb.append("(No members registered yet)\n");
        } else {
            for (String memberId : selected.getRegisteredMemberIds()) {
                try {
                    Member m = manager.findMemberById(memberId);
                    sb.append(" - ").append(m.getId()).append(" | ").append(m.getFullName())
                            .append(" (").append(m.getMembershipTier()).append(")\n");
                } catch (ClubException ignored) {
                    sb.append(" - ").append(memberId).append("\n");
                }
            }
        }
        UiAlerts.showDetailsDialog("Schedule Roster — " + selected.getScheduleId(), sb.toString());
    }

    private void handleDelete() {
        Schedule selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a schedule to delete.");
            return;
        }
        if (UiAlerts.confirm("Delete Schedule", "Delete schedule " + selected.getScheduleId() + "?")) {
            try {
                manager.removeSchedule(selected.getScheduleId());
                applyFilter();
                statusUpdater.accept("Deleted schedule " + selected.getScheduleId());
            } catch (ClubException ex) {
                UiAlerts.showError("Delete Failed", ex.getMessage());
            }
        }
    }

    private LocalTime parseTime(String text, String fieldName) throws InvalidInputException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidInputException(fieldName, "cannot be empty. Use HH:mm format.");
        }
        try {
            return LocalTime.parse(text.trim());
        } catch (DateTimeParseException ex) {
            throw new InvalidInputException(fieldName, "must use 24-hour HH:mm format (e.g., 09:30 or 18:00).");
        }
    }

    private void applyFilter() {
        String selectedDay = dayFilterBox.getValue();
        String selectedCoach = coachFilterBox.getValue();

        List<Schedule> filtered = manager.getAllSchedules().stream()
                .filter(s -> selectedDay == null || "All Days".equals(selectedDay) || s.getDayOfWeek().name().equals(selectedDay))
                .filter(s -> selectedCoach == null || "All Coaches".equals(selectedCoach) || s.getCoach().getFullName().equals(selectedCoach))
                .collect(Collectors.toList());
        table.setItems(FXCollections.observableArrayList(filtered));
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }

    public void refresh() {
        SportsActivity prevAct = activityBox.getValue();
        activityBox.setItems(FXCollections.observableArrayList(manager.getAllActivities()));
        if (prevAct != null && manager.getAllActivities().contains(prevAct)) {
            activityBox.setValue(prevAct);
        } else if (!manager.getAllActivities().isEmpty()) {
            activityBox.setValue(manager.getAllActivities().get(0));
        }

        Coach prevCoach = coachBox.getValue();
        coachBox.setItems(FXCollections.observableArrayList(manager.getAllCoaches()));
        if (prevCoach != null && manager.getAllCoaches().contains(prevCoach)) {
            coachBox.setValue(prevCoach);
        } else if (!manager.getAllCoaches().isEmpty()) {
            coachBox.setValue(manager.getAllCoaches().get(0));
        }

        String prevFilter = coachFilterBox.getValue();
        List<String> coachNames = new ArrayList<>();
        coachNames.add("All Coaches");
        for (Coach coach : manager.getAllCoaches()) {
            coachNames.add(coach.getFullName());
        }
        coachFilterBox.setItems(FXCollections.observableArrayList(coachNames));
        coachFilterBox.setValue(prevFilter != null && coachNames.contains(prevFilter) ? prevFilter : "All Coaches");

        applyFilter();
    }
}

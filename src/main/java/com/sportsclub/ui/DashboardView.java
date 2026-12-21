package com.sportsclub.ui;

import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.interfaces.Certifiable;
import com.sportsclub.model.interfaces.Discountable;
import com.sportsclub.service.SampleDataSeeder;
import com.sportsclub.service.SportsClubManager;
import com.sportsclub.util.ReportGenerator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Executive dashboard displaying KPIs, sorted activities snapshot, certification audit, and report export.
 */
public class DashboardView extends VBox {

    private final SportsClubManager manager;
    private final Consumer<String> statusUpdater;
    private final Runnable onDataReset;

    private final Label membersCountValue = new Label("0");
    private final Label coachesCountValue = new Label("0");
    private final Label activitiesCountValue = new Label("0");
    private final Label schedulesCountValue = new Label("0");
    private final Label revenueValue = new Label("$0.00");
    private final Label auditSummaryLabel = new Label();

    private final TableView<SportsActivity> sortedActivitiesTable = new TableView<>();

    public DashboardView(SportsClubManager manager, Consumer<String> statusUpdater, Runnable onDataReset) {
        this.manager = manager;
        this.statusUpdater = statusUpdater;
        this.onDataReset = onDataReset;

        setSpacing(16);

        HBox kpiRow = new HBox(12,
                buildKpiCard("MEMBERS", membersCountValue, "kpi-accent-blue"),
                buildKpiCard("COACHES", coachesCountValue, "kpi-accent-purple"),
                buildKpiCard("ACTIVITIES", activitiesCountValue, "kpi-accent-teal"),
                buildKpiCard("SCHEDULES", schedulesCountValue, "kpi-accent-amber"),
                buildKpiCard("NET REVENUE", revenueValue, "kpi-accent-green")
        );

        VBox tableCard = buildSortedActivitiesCard();
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        VBox auditCard = buildAuditCard();

        getChildren().addAll(kpiRow, tableCard, auditCard);
        refresh();
    }

    private VBox buildKpiCard(String title, Label valueLabel, String accentClass) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("kpi-label");
        valueLabel.getStyleClass().add("kpi-value");

        VBox card = new VBox(6, titleLabel, valueLabel);
        card.getStyleClass().addAll("kpi-card", accentClass);
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private VBox buildSortedActivitiesCard() {
        Label title = new Label("Sorted Sports Activities Snapshot (GenericSorter · Comparable Fee → Name)");
        title.getStyleClass().add("card-title");

        TableColumn<SportsActivity, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getActivityId()));
        idCol.setPrefWidth(90);

        TableColumn<SportsActivity, String> nameCol = new TableColumn<>("Activity");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        nameCol.setPrefWidth(220);

        TableColumn<SportsActivity, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getActivityCategory()));
        catCol.setPrefWidth(135);

        TableColumn<SportsActivity, String> feeCol = new TableColumn<>("Session Fee");
        feeCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ROOT, "$%.2f", c.getValue().calculateSessionFee())));
        feeCol.setPrefWidth(105);

        TableColumn<SportsActivity, String> capCol = new TableColumn<>("Capacity");
        capCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEnrolledCount() + " / " + c.getValue().getMaxCapacity()));
        capCol.setPrefWidth(95);

        TableColumn<SportsActivity, String> ifaceCol = new TableColumn<>("Interfaces");
        ifaceCol.setCellValueFactory(c -> {
            SportsActivity a = c.getValue();
            StringBuilder sb = new StringBuilder("Comparable");
            if (a instanceof Discountable) {
                sb.append(", Discountable");
            }
            if (a instanceof Certifiable) {
                sb.append(", Certifiable");
            }
            return new SimpleStringProperty(sb.toString());
        });
        ifaceCol.setPrefWidth(240);

        sortedActivitiesTable.getColumns().addAll(List.of(idCol, nameCol, catCol, feeCol, capCol, ifaceCol));
        sortedActivitiesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(sortedActivitiesTable, Priority.ALWAYS);

        VBox card = new VBox(10, title, sortedActivitiesTable);
        card.getStyleClass().add("card");
        return card;
    }

    private VBox buildAuditCard() {
        Label title = new Label("Certification Audit & Quick Actions");
        title.getStyleClass().add("card-title");

        Button exportBtn = new Button("Export Club Report");
        exportBtn.getStyleClass().add("btn-primary");
        exportBtn.setOnAction(e -> handleExportReport());

        Button resetBtn = new Button("Reset Demo Data");
        resetBtn.getStyleClass().add("btn-secondary");
        resetBtn.setOnAction(e -> handleResetDemoData());

        HBox actions = new HBox(10, exportBtn, resetBtn);
        actions.setPadding(new Insets(4, 0, 0, 0));

        VBox card = new VBox(8, title, auditSummaryLabel, actions);
        card.getStyleClass().add("card");
        return card;
    }

    private void handleExportReport() {
        String report = ReportGenerator.generateClubReport(manager);
        UiAlerts.showDetailsDialog("Sports Club Summary Report", report);

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Club Report As");
        chooser.setInitialFileName("sports-club-report.txt");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files (*.txt)", "*.txt"));
        File file = chooser.showSaveDialog(getScene() != null ? getScene().getWindow() : null);
        if (file != null) {
            try {
                Files.writeString(file.toPath(), report, StandardCharsets.UTF_8);
                statusUpdater.accept("Club report saved to " + file.getAbsolutePath());
                UiAlerts.showInfo("Report Saved", "Club report exported successfully to:\n" + file.getAbsolutePath());
            } catch (IOException ex) {
                UiAlerts.showError("Export Failed", "Could not save report: " + ex.getMessage());
            }
        }
    }

    private void handleResetDemoData() {
        if (UiAlerts.confirm("Reset Demo Data", "This will replace all current records with the default demo dataset. Continue?")) {
            SampleDataSeeder.seed(manager);
            onDataReset.run();
            statusUpdater.accept("Demo dataset restored successfully.");
        }
    }

    public void refresh() {
        membersCountValue.setText(String.valueOf(manager.getAllMembers().size()));
        coachesCountValue.setText(String.valueOf(manager.getAllCoaches().size()));
        activitiesCountValue.setText(String.valueOf(manager.getAllActivities().size()));
        schedulesCountValue.setText(String.valueOf(manager.getAllSchedules().size()));
        revenueValue.setText(String.format(Locale.ROOT, "$%.2f", manager.getTotalRevenue()));

        sortedActivitiesTable.setItems(FXCollections.observableArrayList(manager.getSortedActivities()));

        int totalCertifiable = manager.getAllCertifiableEntities().size();
        int expiredCount = manager.getExpiredCertifications().size();
        int validCount = totalCertifiable - expiredCount;
        auditSummaryLabel.setText(String.format(
                Locale.ROOT,
                "Certifiable Entities (Coaches + Aquatic Activities): %d total — %d valid, %d expired.  |  Discountable Activities: %d  |  Total Refunded: $%.2f",
                totalCertifiable, validCount, expiredCount,
                manager.getAllDiscountableActivities().size(),
                manager.getTotalRefunded()
        ));
    }
}

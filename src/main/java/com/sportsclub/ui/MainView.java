package com.sportsclub.ui;

import com.sportsclub.service.SportsClubManager;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Primary application shell with sidebar navigation, top header, active view container, and status bar.
 */
public class MainView extends BorderPane {

    private final Label pageTitleLabel = new Label();
    private final Label pageSubtitleLabel = new Label();
    private final Label statusLabel = new Label("Ready — Sports Club Management System initialized with demo data.");
    private final StackPane contentContainer = new StackPane();

    private final Map<String, Button> navButtons = new LinkedHashMap<>();

    private final DashboardView dashboardView;
    private final ActivitiesView activitiesView;
    private final MembersView membersView;
    private final CoachesView coachesView;
    private final SchedulesView schedulesView;
    private final PaymentsView paymentsView;

    public MainView(SportsClubManager manager) {
        this.dashboardView = new DashboardView(manager, this::setStatus, this::refreshAllViews);
        this.activitiesView = new ActivitiesView(manager, this::setStatus);
        this.membersView = new MembersView(manager, this::setStatus);
        this.coachesView = new CoachesView(manager, this::setStatus);
        this.schedulesView = new SchedulesView(manager, this::setStatus);
        this.paymentsView = new PaymentsView(manager, this::setStatus);

        setLeft(buildSidebar());
        setTop(buildHeader());
        setCenter(contentContainer);
        setBottom(buildStatusBar());

        contentContainer.setPadding(new Insets(18, 22, 18, 22));
        showView("Dashboard");
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(225);

        Label brandTitle = new Label("Apex Sports Club");
        brandTitle.getStyleClass().add("brand-title");
        Label brandSubtitle = new Label("Management System · JavaFX");
        brandSubtitle.getStyleClass().add("brand-subtitle");

        VBox brandBox = new VBox(3, brandTitle, brandSubtitle);
        brandBox.setPadding(new Insets(0, 6, 18, 6));

        sidebar.getChildren().add(brandBox);

        String[] items = {"Dashboard", "Sports Activities", "Members", "Coaches", "Schedules", "Payments"};
        for (String item : items) {
            Button btn = new Button(item);
            btn.getStyleClass().add("nav-button");
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setOnAction(e -> showView(item));
            navButtons.put(item, btn);
            sidebar.getChildren().add(btn);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label footerInfo = new Label("CSE 331s / 339s\nOOP · Generics · JUnit 5");
        footerInfo.getStyleClass().add("brand-subtitle");
        footerInfo.setPadding(new Insets(8, 6, 0, 6));

        sidebar.getChildren().addAll(spacer, footerInfo);
        return sidebar;
    }

    private HBox buildHeader() {
        HBox header = new HBox();
        header.getStyleClass().add("header-bar");

        VBox titles = new VBox(2, pageTitleLabel, pageSubtitleLabel);
        pageTitleLabel.getStyleClass().add("page-title");
        pageSubtitleLabel.getStyleClass().add("page-subtitle");

        header.getChildren().add(titles);
        return header;
    }

    private HBox buildStatusBar() {
        HBox bar = new HBox();
        bar.getStyleClass().add("status-bar");
        statusLabel.getStyleClass().add("status-label");
        bar.getChildren().add(statusLabel);
        return bar;
    }

    private void showView(String name) {
        navButtons.forEach((key, btn) -> {
            btn.getStyleClass().remove("nav-button-active");
            if (key.equals(name)) {
                btn.getStyleClass().add("nav-button-active");
            }
        });

        Node viewNode;
        switch (name) {
            case "Sports Activities" -> {
                pageTitleLabel.setText("Sports Activities");
                pageSubtitleLabel.setText("Polymorphic activity hierarchy, GenericSorter, Discountable & Certifiable checks");
                activitiesView.refresh();
                viewNode = activitiesView;
            }
            case "Members" -> {
                pageTitleLabel.setText("Members");
                pageSubtitleLabel.setText("Concrete inheritance (Member -> VipMember), upgrades, and PT session tracking");
                membersView.refresh();
                viewNode = membersView;
            }
            case "Coaches" -> {
                pageTitleLabel.setText("Coaches & Certifications");
                pageSubtitleLabel.setText("Coaching staff directory and polymorphic Certifiable safety audits");
                coachesView.refresh();
                viewNode = coachesView;
            }
            case "Schedules" -> {
                pageTitleLabel.setText("Weekly Schedules");
                pageSubtitleLabel.setText("Conflict-checked sessions linking activities, coaches, facilities, and members");
                schedulesView.refresh();
                viewNode = schedulesView;
            }
            case "Payments" -> {
                pageTitleLabel.setText("Payments & Receipts");
                pageSubtitleLabel.setText("Cash, Card, and Online payments with Template Method processing and refunds");
                paymentsView.refresh();
                viewNode = paymentsView;
            }
            default -> {
                pageTitleLabel.setText("Dashboard");
                pageSubtitleLabel.setText("Club KPIs, sorted activities overview, certification audit, and report export");
                dashboardView.refresh();
                viewNode = dashboardView;
            }
        }
        contentContainer.getChildren().setAll(viewNode);
    }

    public void setStatus(String message) {
        statusLabel.setText(message);
    }

    public void refreshAllViews() {
        dashboardView.refresh();
        activitiesView.refresh();
        membersView.refresh();
        coachesView.refresh();
        schedulesView.refresh();
        paymentsView.refresh();
    }
}

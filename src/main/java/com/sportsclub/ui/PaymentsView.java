package com.sportsclub.ui;

import com.sportsclub.exception.ClubException;
import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.payment.CardPayment;
import com.sportsclub.model.payment.CashPayment;
import com.sportsclub.model.payment.OnlinePayment;
import com.sportsclub.model.payment.Payment;
import com.sportsclub.model.person.Member;
import com.sportsclub.service.SportsClubManager;
import com.sportsclub.util.IdGenerator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Manages Cash, Card, and Online payments, polymorphic receipts, and refunds.
 */
public class PaymentsView extends HBox {

    private static final String NO_ACTIVITY_LABEL = "None (Membership Fee)";

    private final SportsClubManager manager;
    private final Consumer<String> statusUpdater;

    private final Label summaryLabel = new Label();
    private final TableView<Payment> table = new TableView<>();

    // Record Payment Form
    private final ComboBox<Member> memberBox = new ComboBox<>();
    private final ComboBox<Object> activityBox = new ComboBox<>();
    private final TextField grossAmountField = new TextField("50.00");
    private final TextField discountField = new TextField("0.0");
    private final TextField descriptionField = new TextField("Monthly Membership Fee");
    private final ComboBox<String> methodBox = new ComboBox<>();
    private final VBox methodFieldsBox = new VBox(8);

    // Cash controls
    private final TextField tenderedField = new TextField("60.00");

    // Card controls
    private final TextField cardHolderField = new TextField();
    private final ComboBox<String> cardBrandBox = new ComboBox<>();
    private final TextField cardNumberField = new TextField();

    // Online controls
    private final TextField gatewayField = new TextField("InstaPay");
    private final TextField referenceField = new TextField("TXN-2026-0001");
    private final TextField accountField = new TextField();

    public PaymentsView(SportsClubManager manager, Consumer<String> statusUpdater) {
        this.manager = manager;
        this.statusUpdater = statusUpdater;
        setSpacing(16);

        VBox leftPane = buildTablePane();
        HBox.setHgrow(leftPane, Priority.ALWAYS);

        ScrollPane rightPane = buildFormPane();
        rightPane.setPrefWidth(320);
        rightPane.setMinWidth(300);

        getChildren().addAll(leftPane, rightPane);
        refresh();
    }

    private VBox buildTablePane() {
        summaryLabel.getStyleClass().add("summary-strip-label");
        HBox summaryStrip = new HBox(summaryLabel);
        summaryStrip.getStyleClass().add("summary-strip");

        buildColumns();
        VBox.setVgrow(table, Priority.ALWAYS);

        Button receiptBtn = new Button("View Receipt (Payable)");
        receiptBtn.getStyleClass().add("btn-primary");
        receiptBtn.setOnAction(e -> handleViewReceipt());

        Button refundBtn = new Button("Refund Payment");
        refundBtn.getStyleClass().add("btn-danger");
        refundBtn.setOnAction(e -> handleRefund());

        HBox actions = new HBox(8, receiptBtn, refundBtn);

        VBox card = new VBox(12, summaryStrip, table, actions);
        card.getStyleClass().add("card");
        return card;
    }

    private void buildColumns() {
        TableColumn<Payment, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPaymentId()));
        idCol.setPrefWidth(80);

        TableColumn<Payment, String> memberCol = new TableColumn<>("Member");
        memberCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMember().getFullName()));
        memberCol.setPrefWidth(135);

        TableColumn<Payment, String> methodCol = new TableColumn<>("Method");
        methodCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPaymentMethod()));
        methodCol.setPrefWidth(72);

        TableColumn<Payment, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));
        descCol.setPrefWidth(185);

        TableColumn<Payment, String> grossCol = new TableColumn<>("Gross");
        grossCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ROOT, "$%.2f", c.getValue().getGrossAmount())));
        grossCol.setPrefWidth(76);

        TableColumn<Payment, String> discCol = new TableColumn<>("Disc.");
        discCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ROOT, "%.0f%%", c.getValue().getDiscountPercent())));
        discCol.setPrefWidth(56);

        TableColumn<Payment, String> netCol = new TableColumn<>("Net");
        netCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ROOT, "$%.2f", c.getValue().calculateNetAmount())));
        netCol.setPrefWidth(76);

        TableColumn<Payment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
        statusCol.setPrefWidth(92);

        TableColumn<Payment, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFormattedTimestamp()));
        dateCol.setPrefWidth(118);

        table.getColumns().addAll(List.of(idCol, memberCol, methodCol, descCol, grossCol, discCol, netCol, statusCol, dateCol));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private ScrollPane buildFormPane() {
        Label title = new Label("Record Payment");
        title.getStyleClass().add("card-title");

        memberBox.setMaxWidth(Double.MAX_VALUE);
        memberBox.setOnAction(e -> autoFillAmounts());

        activityBox.setMaxWidth(Double.MAX_VALUE);
        activityBox.setOnAction(e -> autoFillAmounts());

        methodBox.setItems(FXCollections.observableArrayList("Cash", "Card", "Online"));
        methodBox.setValue("Cash");
        methodBox.setMaxWidth(Double.MAX_VALUE);
        methodBox.setOnAction(e -> updateMethodFields());

        cardBrandBox.setItems(FXCollections.observableArrayList("Visa", "MasterCard", "Meeza", "Amex"));
        cardBrandBox.setValue("Visa");
        cardBrandBox.setMaxWidth(Double.MAX_VALUE);

        cardHolderField.setPromptText("Cardholder full name");
        cardNumberField.setPromptText("16 digits (e.g., 4532 1234 5678 9012)");
        accountField.setPromptText("email / wallet handle");

        Button payBtn = new Button("Process & Record Payment");
        payBtn.getStyleClass().add("btn-success");
        payBtn.setMaxWidth(Double.MAX_VALUE);
        payBtn.setOnAction(e -> handleProcessPayment());

        VBox form = new VBox(8,
                title,
                fieldLabel("Member"), memberBox,
                fieldLabel("Activity (Optional)"), activityBox,
                fieldLabel("Gross Amount ($)"), grossAmountField,
                fieldLabel("Discount % (0-100)"), discountField,
                fieldLabel("Description"), descriptionField,
                fieldLabel("Payment Method"), methodBox,
                methodFieldsBox,
                payBtn
        );
        form.getStyleClass().add("card");
        form.setPadding(new Insets(16));
        updateMethodFields();

        ScrollPane scroll = new ScrollPane(form);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("form-scroll");
        return scroll;
    }

    private void updateMethodFields() {
        methodFieldsBox.getChildren().clear();
        String method = methodBox.getValue();
        if ("Cash".equals(method)) {
            methodFieldsBox.getChildren().addAll(
                    fieldLabel("Amount Tendered ($)"), tenderedField
            );
        } else if ("Card".equals(method)) {
            methodFieldsBox.getChildren().addAll(
                    fieldLabel("Cardholder Name"), cardHolderField,
                    fieldLabel("Card Brand"), cardBrandBox,
                    fieldLabel("16-Digit Card Number"), cardNumberField
            );
        } else {
            methodFieldsBox.getChildren().addAll(
                    fieldLabel("Gateway Provider"), gatewayField,
                    fieldLabel("Transaction Reference"), referenceField,
                    fieldLabel("Account Identifier"), accountField
            );
        }
    }

    private void autoFillAmounts() {
        Member member = memberBox.getValue();
        if (member == null) {
            return;
        }
        Object selection = activityBox.getValue();
        SportsActivity activity = selection instanceof SportsActivity sa ? sa : null;

        double gross = activity != null ? activity.calculateSessionFee() : member.getMonthlyMembershipFee();
        double suggestedDiscount = manager.calculateSuggestedDiscount(member, activity);

        grossAmountField.setText(String.format(Locale.ROOT, "%.2f", gross));
        discountField.setText(String.format(Locale.ROOT, "%.1f", suggestedDiscount));
        descriptionField.setText(activity != null
                ? activity.getName() + " session fee"
                : member.getMembershipTier() + " monthly membership fee");
        double net = Math.round(gross * (1.0 - suggestedDiscount / 100.0) * 100.0) / 100.0;
        tenderedField.setText(String.format(Locale.ROOT, "%.2f", Math.ceil(net / 5.0) * 5.0));
        cardHolderField.setText(member.getFullName());
        accountField.setText(member.getEmail());
    }

    private void handleProcessPayment() {
        try {
            Member member = memberBox.getValue();
            if (member == null) {
                throw new InvalidInputException("Member", "please select a member.");
            }
            Object actSelection = activityBox.getValue();
            SportsActivity activity = actSelection instanceof SportsActivity sa ? sa : null;

            String id = IdGenerator.nextPaymentId();
            double gross = UiAlerts.parseDouble(grossAmountField.getText(), "Gross Amount");
            double discount = UiAlerts.parseDouble(discountField.getText(), "Discount %");
            String desc = descriptionField.getText();

            Payment payment = switch (methodBox.getValue()) {
                case "Cash" -> new CashPayment(
                        id, member, activity, gross, discount, desc,
                        UiAlerts.parseDouble(tenderedField.getText(), "Amount Tendered")
                );
                case "Card" -> new CardPayment(
                        id, member, activity, gross, discount, desc,
                        cardHolderField.getText(),
                        cardBrandBox.getValue(),
                        cardNumberField.getText()
                );
                default -> new OnlinePayment(
                        id, member, activity, gross, discount, desc,
                        gatewayField.getText(),
                        referenceField.getText(),
                        accountField.getText()
                );
            };

            manager.processAndRecordPayment(payment);
            cardNumberField.clear();
            refreshTableAndSummary();
            UiAlerts.showDetailsDialog("Payment Completed — Receipt", payment.generateReceipt());
            statusUpdater.accept("Processed " + payment.getPaymentMethod() + " payment " + payment.getPaymentId()
                    + String.format(Locale.ROOT, " ($%.2f)", payment.calculateNetAmount()));
        } catch (ClubException ex) {
            UiAlerts.showError("Payment Failed", ex.getMessage());
        }
    }

    private void handleViewReceipt() {
        Payment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a payment to view its receipt.");
            return;
        }
        UiAlerts.showDetailsDialog("Receipt — " + selected.getPaymentId(), selected.generateReceipt());
    }

    private void handleRefund() {
        Payment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiAlerts.showInfo("No Selection", "Please select a payment to refund.");
            return;
        }
        if (UiAlerts.confirm("Refund Payment",
                String.format(Locale.ROOT, "Issue a refund of $%.2f for payment %s?",
                        selected.calculateNetAmount(), selected.getPaymentId()))) {
            try {
                manager.refundPayment(selected.getPaymentId());
                refreshTableAndSummary();
                statusUpdater.accept("Refunded payment " + selected.getPaymentId());
            } catch (ClubException ex) {
                UiAlerts.showError("Refund Failed", ex.getMessage());
            }
        }
    }

    private void refreshTableAndSummary() {
        table.setItems(FXCollections.observableArrayList(manager.getAllPayments()));
        summaryLabel.setText(String.format(
                Locale.ROOT,
                "Total Collected (COMPLETED): $%.2f   |   Total Refunded: $%.2f   |   Transactions: %d",
                manager.getTotalRevenue(), manager.getTotalRefunded(), manager.getAllPayments().size()
        ));
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }

    public void refresh() {
        Member prevMember = memberBox.getValue();
        memberBox.setItems(FXCollections.observableArrayList(manager.getAllMembers()));
        if (prevMember != null && manager.getAllMembers().contains(prevMember)) {
            memberBox.setValue(prevMember);
        } else if (!manager.getAllMembers().isEmpty()) {
            memberBox.setValue(manager.getAllMembers().get(0));
        }

        List<Object> activityChoices = new ArrayList<>();
        activityChoices.add(NO_ACTIVITY_LABEL);
        activityChoices.addAll(manager.getAllActivities());
        activityBox.setItems(FXCollections.observableArrayList(activityChoices));
        if (activityBox.getValue() == null) {
            activityBox.setValue(NO_ACTIVITY_LABEL);
        }

        refreshTableAndSummary();
    }
}

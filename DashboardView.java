package bank.view;

import bank.controller.AccountController;
import bank.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.stream.Collectors;

/** Boundary class: shows accounts, takes deposit/withdraw/open-account input. Talks ONLY to the controller. */
public class DashboardView extends BorderPane {
    private final Customer customer;
    private final AccountController controller;
    private final TableView<Account> table = new TableView<>();
    private final ListView<String> history = new ListView<>();
    private final TextField amount = new TextField();
    private final Label total = new Label();

    public DashboardView(Customer customer, AccountController controller, Runnable onLogout) {
        this.customer = customer;
        this.controller = controller;
        setPadding(new Insets(15));

        Label welcome = new Label("Welcome, " + customer.getFullName());
        welcome.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Button logout = new Button("Log out");
        logout.setOnAction(e -> onLogout.run());
        Button interest = new Button("Pay monthly interest (all accounts)");
        interest.setOnAction(e -> run(() -> info(controller.payMonthlyInterest())));
        HBox top = new HBox(15, welcome, new Region(), interest, logout);
        HBox.setHgrow(top.getChildren().get(1), Priority.ALWAYS);
        top.setPadding(new Insets(0, 0, 10, 0));
        setTop(top);

        buildTable();
        history.setPlaceholder(new Label("Select an account to see its transactions"));
        VBox center = new VBox(8, new Label("Your accounts"), table, total,
                new Label("Transaction history"), history);
        VBox.setVgrow(table, Priority.SOMETIMES);
        VBox.setVgrow(history, Priority.ALWAYS);
        setCenter(center);

        setRight(buildSidePanel());
        refresh();
    }

    private void buildTable() {
        TableColumn<Account, String> number = new TableColumn<>("Account No");
        number.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAccountNumber()));
        TableColumn<Account, String> type = new TableColumn<>("Type");
        type.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType().name()));
        TableColumn<Account, String> branch = new TableColumn<>("Branch");
        branch.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBranch()));
        TableColumn<Account, String> balance = new TableColumn<>("Balance");
        balance.setCellValueFactory(c -> new SimpleStringProperty(String.format("BWP %,.2f", c.getValue().getBalance())));
        table.getColumns().addAll(number, type, branch, balance);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getSelectionModel().selectedItemProperty().addListener((o, old, sel) -> showHistory(sel));
    }

    private VBox buildSidePanel() {
        // --- deposit / withdraw ---
        amount.setPromptText("Amount (BWP)");
        Button deposit = new Button("Deposit");
        Button withdraw = new Button("Withdraw");
        deposit.setOnAction(e -> transact(true));
        withdraw.setOnAction(e -> transact(false));
        VBox tx = new VBox(8, new Label("Transact on selected account"), amount, new HBox(8, deposit, withdraw));

        // --- open account ---
        ChoiceBox<AccountType> type = new ChoiceBox<>(FXCollections.observableArrayList(AccountType.values()));
        type.setValue(AccountType.SAVINGS);
        TextField branch = new TextField("Gaborone Main");
        TextField initial = new TextField();
        initial.setPromptText("Initial deposit (Investment min 500)");
        TextField employer = new TextField();
        employer.setPromptText("Employer (Cheque only)");
        TextField empAddr = new TextField();
        empAddr.setPromptText("Employer address (Cheque only)");
        employer.setDisable(true);
        empAddr.setDisable(true);
        type.valueProperty().addListener((o, a, b) -> {
            boolean cheque = b == AccountType.CHEQUE;
            employer.setDisable(!cheque);
            empAddr.setDisable(!cheque);
        });
        Button open = new Button("Open account");
        open.setOnAction(e -> run(() -> {
            controller.openAccount(customer, type.getValue(), branch.getText(), initial.getText(),
                    employer.getText(), empAddr.getText());
            initial.clear();
            employer.clear();
            empAddr.clear();
            refresh();
        }));
        VBox openBox = new VBox(8, new Label("Open a new account"), type, branch, initial, employer, empAddr, open);

        VBox side = new VBox(25, tx, new Separator(), openBox);
        side.setPadding(new Insets(0, 0, 0, 20));
        side.setPrefWidth(280);
        return side;
    }

    private void transact(boolean isDeposit) {
        Account sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { error("Select an account first."); return; }
        String number = sel.getAccountNumber();
        run(() -> {
            if (isDeposit) controller.deposit(customer, number, amount.getText());
            else controller.withdraw(customer, number, amount.getText());
            amount.clear();
            refresh();
            table.getItems().stream().filter(a -> a.getAccountNumber().equals(number)).findFirst()
                    .ifPresent(a -> table.getSelectionModel().select(a));
        });
    }

    private void refresh() {
        table.getItems().setAll(controller.refresh(customer));
        total.setText(String.format("Total across all accounts: BWP %,.2f", customer.getTotalBalance()));
        showHistory(table.getSelectionModel().getSelectedItem());
    }

    private void showHistory(Account sel) {
        if (sel == null) { history.getItems().clear(); return; }
        history.getItems().setAll(controller.history(sel.getAccountNumber()).stream()
                .map(Transaction::toString).collect(Collectors.toList()));
    }

    private void run(Runnable action) {
        try { action.run(); } catch (BankException ex) { error(ex.getMessage()); }
    }

    private void error(String msg) { new Alert(Alert.AlertType.ERROR, msg).showAndWait(); }
    private void info(String msg) { new Alert(Alert.AlertType.INFORMATION, msg).showAndWait(); refresh(); }
}

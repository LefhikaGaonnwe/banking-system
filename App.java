package bank;

import bank.controller.AccountController;
import bank.controller.CustomerController;
import bank.controller.LoginController;
import bank.persistence.*;
import bank.view.DashboardView;
import bank.view.LoginView;
import bank.view.RegisterView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.Parent;
import javafx.stage.Stage;

/** Application entry point: wires DAOs -> controllers -> views. */
public class App extends Application {
    private Stage stage;
    private LoginController loginController;
    private CustomerController customerController;
    private AccountController accountController;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        Database db = Database.file();
        CustomerDAO customerDAO = new CustomerDAO(db);
        AccountDAO accountDAO = new AccountDAO(db);
        TransactionDAO transactionDAO = new TransactionDAO(db);
        loginController = new LoginController(customerDAO, accountDAO);
        customerController = new CustomerController(customerDAO);
        accountController = new AccountController(customerDAO, accountDAO, transactionDAO);
        SampleData.seed(customerDAO, customerController, accountController);

        stage.setTitle("Banking System");
        showLogin();
        stage.show();
    }

    private void showLogin() {
        show(new StackPane(new LoginView(loginController,
                c -> show(new DashboardView(c, accountController, this::showLogin)),
                () -> show(new RegisterView(customerController, this::showLogin)))), 900, 600);
    }

    private void show(Parent root, double w, double h) { stage.setScene(new Scene(root, w, h)); }
    private void show(Parent root) { show(root, 900, 600); }

    public static void main(String[] args) { launch(args); }
}

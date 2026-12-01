package bank.view;

import bank.controller.LoginController;
import bank.model.BankException;
import bank.model.Customer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/** Boundary class: collects credentials and displays results. No business logic. */
public class LoginView extends VBox {
    public LoginView(LoginController controller, Consumer<Customer> onLogin, Runnable onRegister) {
        super(12);
        setPadding(new Insets(30));
        setAlignment(Pos.CENTER);
        setMaxWidth(340);

        Label title = new Label("Bank of Botswana - Online Banking");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        TextField username = new TextField();
        username.setPromptText("Username");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        Button login = new Button("Log in");
        login.setDefaultButton(true);
        login.setMaxWidth(Double.MAX_VALUE);
        Button register = new Button("New customer? Register");
        register.setMaxWidth(Double.MAX_VALUE);

        login.setOnAction(e -> {
            try {
                onLogin.accept(controller.login(username.getText(), password.getText()));
            } catch (BankException ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            }
        });
        register.setOnAction(e -> onRegister.run());

        getChildren().addAll(title, username, password, login, register);
    }
}

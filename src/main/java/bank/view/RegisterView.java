package bank.view;

import bank.controller.CustomerController;
import bank.model.BankException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/** Boundary class for customer registration. */
public class RegisterView extends VBox {
    public RegisterView(CustomerController controller, Runnable onBack) {
        super(15);
        setPadding(new Insets(25));
        setAlignment(Pos.CENTER);

        Label title = new Label("Customer Registration");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField first = new TextField(), surname = new TextField(), address = new TextField(), user = new TextField();
        PasswordField pass = new PasswordField();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);
        String[] labels = {"First name", "Surname", "Address", "Username", "Password (min 6)"};
        javafx.scene.Node[] fields = {first, surname, address, user, pass};
        for (int i = 0; i < labels.length; i++) {
            grid.add(new Label(labels[i]), 0, i);
            grid.add(fields[i], 1, i);
        }

        Button submit = new Button("Register");
        Button back = new Button("Back to login");
        submit.setOnAction(e -> {
            try {
                controller.register(first.getText(), surname.getText(), address.getText(), user.getText(), pass.getText());
                new Alert(Alert.AlertType.INFORMATION, "Registration successful. You can now log in.").showAndWait();
                onBack.run();
            } catch (BankException ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            }
        });
        back.setOnAction(e -> onBack.run());

        getChildren().addAll(title, grid, submit, back);
    }
}

/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.ui;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/** Log in form that can switch to a sign up form. */
public class LoginView extends BaseView {
    private final VBox root = new VBox(15);
    private final TextField username = new TextField();
    private final PasswordField password = new PasswordField();
    private final TextField fullName = new TextField();
    private final TextField incomeGoal = new TextField();

    public LoginView(BirrWiseApp app) {
        super(app);
    }

    @Override
    public Parent build() {
        root.setAlignment(Pos.CENTER);
        showForm(false);
        return root;
    }

    private void showForm(boolean signUp) {
        GridPane form = new GridPane();
        form.getStyleClass().add("form");
        form.setAlignment(Pos.CENTER);
        form.addRow(0, new Label("Username"), username);
        form.addRow(1, new Label("Password"), password);
        if (signUp) {
            form.addRow(2, new Label("Full name"), fullName);
            form.addRow(3, new Label("Monthly income goal (ETB)"), incomeGoal);
        }

        Button button = new Button(signUp ? "Sign up" : "Log in");
        button.getStyleClass().add("primary");
        button.setDefaultButton(true); // the Enter key presses it
        button.setOnAction(e -> submit(signUp));

        Hyperlink link = new Hyperlink(signUp ? "I already have a profile" : "Create a new profile");
        link.setOnAction(e -> showForm(!signUp));

        root.getChildren().setAll(title("BirrWise"), new Label("Know where your Birr goes"),
                form, button, link);
    }

    private void submit(boolean signUp) {
        boolean ok = tryAction(() -> {
            if (signUp) {
                app.getAuth().signUp(fullName.getText(), username.getText(),
                        password.getText(), parseAmount(incomeGoal.getText()));
            } else {
                app.getAuth().logIn(username.getText(), password.getText());
            }
            app.showMain();
        });
        if (!ok) {
            password.clear();
        }
    }
}

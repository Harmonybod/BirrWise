/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.ui;

import birrwise.model.UserProfile;
import java.util.Locale;
import javafx.scene.Parent;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/** Change the name, password or income goal, or log out. */
public class ProfileView extends BaseView {
    private final TextField fullName = new TextField();
    private final PasswordField newPassword = new PasswordField();
    private final TextField incomeGoal = new TextField();

    public ProfileView(BirrWiseApp app) {
        super(app);
    }

    @Override
    public Parent build() {
        UserProfile user = app.getAuth().getCurrentUser();
        fullName.setText(user.getFullName());
        incomeGoal.setText(String.format(Locale.US, "%.2f", user.getIncomeGoal()));
        newPassword.setPromptText("Empty = no change");

        Button save = new Button("Save");
        save.getStyleClass().add("primary");
        save.setOnAction(e -> save());
        Button logOut = new Button("Log out");
        logOut.setOnAction(e -> app.showLogin());

        GridPane form = new GridPane();
        form.getStyleClass().addAll("screen", "form");
        form.add(title("Profile"), 0, 0, 2, 1);
        form.addRow(1, new Label("Username"), new Label(user.getUsername()));
        form.addRow(2, new Label("Full name"), fullName);
        form.addRow(3, new Label("New password"), newPassword);
        form.addRow(4, new Label("Monthly income goal (ETB)"), incomeGoal);
        form.addRow(5, save, logOut);
        return form;
    }

    private void save() {
        boolean ok = tryAction(() -> app.getAuth().updateProfile(
                fullName.getText(), newPassword.getText(), parseAmount(incomeGoal.getText())));
        if (ok) {
            newPassword.clear();
            app.getMainView().refresh();
            showAlert(AlertType.INFORMATION, "Saved", "Your profile was updated.");
        }
    }
}

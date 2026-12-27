/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.ui;

import java.util.Locale;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

/** The parent of every screen. */
public abstract class BaseView {
    protected final BirrWiseApp app;

    protected BaseView(BirrWiseApp app) {
        this.app = app;
    }

    /** Creates the controls of the screen. */
    public abstract Parent build();

    /** Shows the newest data. Screens that display data override this. */
    public void refresh() {
    }

    /** Shows a message and returns true if the user pressed OK. */
    protected boolean showAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type, message);
        alert.initOwner(app.getStage());
        alert.setTitle("BirrWise");
        alert.setHeaderText(title);
        return alert.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
    }

    /** Runs an action. If it fails, the reason is shown and the result is false. */
    protected boolean tryAction(Runnable action) {
        try {
            action.run();
            return true;
        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert(AlertType.ERROR, "Please check", e.getMessage());
            return false;
        }
    }

    /** Accepts amounts such as 250, 1,500 or 99.50. */
    protected static double parseAmount(String text) {
        String clean = text.replace(",", "").trim();
        if (!clean.matches("\\d+(\\.\\d{1,2})?")) {
            throw new IllegalArgumentException("Enter the amount as a number, for example 250 or 99.50.");
        }
        return Double.parseDouble(clean);
    }

    protected static String money(double amount) {
        return String.format(Locale.US, "%,.2f ETB", amount);
    }

    protected static Label title(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("title");
        return label;
    }
}

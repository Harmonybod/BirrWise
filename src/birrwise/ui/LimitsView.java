/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.ui;

import birrwise.model.Category;
import birrwise.model.SpendingLimit;
import birrwise.service.BudgetService;
import java.util.Locale;
import javafx.scene.Parent;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Set, change and remove the monthly limit of each category. */
public class LimitsView extends BaseView {
    private final ComboBox<Category> categoryBox = new ComboBox<>();
    private final TextField amount = new TextField();
    private final VBox limitRows = new VBox(12);

    public LimitsView(BirrWiseApp app) {
        super(app);
    }

    @Override
    public Parent build() {
        categoryBox.getItems().addAll(Category.values());
        categoryBox.setPromptText("Category");
        amount.setPromptText("Monthly limit (ETB)");
        Button save = new Button("Save limit");
        save.getStyleClass().add("primary");
        save.setOnAction(e -> saveLimit());

        ScrollPane scroll = new ScrollPane(limitRows);
        scroll.setFitToWidth(true);
        VBox root = new VBox(15, title("Spending limits"), new HBox(10, categoryBox, amount, save), scroll);
        root.getStyleClass().add("screen");
        return root;
    }

    private void saveLimit() {
        boolean ok = tryAction(() ->
                app.getBudget().setLimit(categoryBox.getValue(), parseAmount(amount.getText())));
        if (ok) {
            amount.clear();
            refresh();
        }
    }

    private void removeLimit(Category category) {
        if (showAlert(AlertType.CONFIRMATION, "Remove this limit?", category.toString())) {
            tryAction(() -> app.getBudget().removeLimit(category));
            refresh();
        }
    }

    @Override
    public void refresh() {
        limitRows.getChildren().clear();
        for (Category category : Category.values()) {
            SpendingLimit limit = app.getBudget().getLimit(category);
            if (limit != null) {
                limitRows.getChildren().add(limitRow(limit));
            }
        }
        if (limitRows.getChildren().isEmpty()) {
            limitRows.getChildren().add(new Label("No limits yet. Choose a category and enter an amount."));
        }
    }

    private VBox limitRow(SpendingLimit limit) {
        Category category = limit.getCategory();
        double spent = app.getTransactions().spentOn(category, app.getMainView().getMonth());
        BudgetService.Status status = app.getBudget().check(category, spent);

        ProgressBar bar = new ProgressBar(Math.min(limit.usagePercent(spent) / 100, 1));
        bar.setPrefWidth(450);
        bar.getStyleClass().add("bar-" + status.name().toLowerCase(Locale.ROOT)); // bar-ok, bar-warning, bar-exceeded
        Button remove = new Button("Remove");
        remove.setOnAction(e -> removeLimit(category));

        Label text = new Label(category + ": " + money(spent) + " of " + money(limit.getMonthlyLimit())
                + " (" + Math.round(limit.usagePercent(spent)) + "%)");
        return new VBox(4, text, new HBox(10, bar, remove));
    }
}

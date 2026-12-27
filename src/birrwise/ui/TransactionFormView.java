/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.ui;

import birrwise.model.Category;
import birrwise.model.Expense;
import birrwise.model.Income;
import birrwise.model.IncomeSource;
import birrwise.model.Transaction;
import birrwise.service.BudgetService;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Locale;
import javafx.event.ActionEvent;
import javafx.scene.Parent;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/** The dialog for adding or editing one income or expense. */
public class TransactionFormView extends BaseView {
    private final boolean isIncome;
    private final Transaction existing; // null when adding a new one
    private final TextField amount = new TextField();
    private final DatePicker date = new DatePicker(LocalDate.now());
    private final ComboBox<IncomeSource> sourceBox = new ComboBox<>();
    private final ComboBox<Category> categoryBox = new ComboBox<>();
    private final TextArea note = new TextArea();

    public TransactionFormView(BirrWiseApp app, boolean isIncome, Transaction existing) {
        super(app);
        this.isIncome = isIncome;
        this.existing = existing;
    }

    @Override
    public Parent build() {
        sourceBox.getItems().addAll(IncomeSource.values());
        categoryBox.getItems().addAll(Category.values());
        note.setPrefSize(250, 70);

        GridPane form = new GridPane();
        form.getStyleClass().add("form");
        form.addRow(0, new Label("Amount (ETB)"), amount);
        form.addRow(1, new Label("Date"), date);
        form.addRow(2, new Label(isIncome ? "Source" : "Category"), isIncome ? sourceBox : categoryBox);
        form.addRow(3, new Label("Note"), note);
        if (existing != null) {
            fillFromExisting();
        }
        return form;
    }

    private void fillFromExisting() {
        amount.setText(String.format(Locale.US, "%.2f", existing.getAmount()));
        date.setValue(existing.getDate());
        note.setText(existing.getNote());
        if (existing instanceof Income income) {
            sourceBox.setValue(income.getSource());
        } else if (existing instanceof Expense expense) {
            categoryBox.setValue(expense.getCategory());
        }
    }

    public void show() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(app.getStage());
        dialog.setTitle((existing == null ? "Add " : "Edit ") + (isIncome ? "income" : "expense"));
        ButtonType saveType = new ButtonType("Save", ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(build());
        // If saving fails, consume the event so the dialog stays open.
        dialog.getDialogPane().lookupButton(saveType).addEventFilter(ActionEvent.ACTION, e -> {
            if (!tryAction(this::save)) {
                e.consume();
            }
        });
        dialog.showAndWait().filter(button -> button == saveType).ifPresent(button -> {
            app.getMainView().refresh();
            if (!isIncome) {
                warnAboutLimit();
            }
        });
    }

    private void save() {
        double value = parseAmount(amount.getText());
        if (existing == null) {
            app.getTransactions().add(isIncome
                    ? new Income(value, sourceBox.getValue(), note.getText(), date.getValue())
                    : new Expense(value, categoryBox.getValue(), note.getText(), date.getValue()));
        } else {
            int id = existing.getId();
            app.getTransactions().update(existing, isIncome
                    ? new Income(id, value, sourceBox.getValue(), note.getText(), date.getValue())
                    : new Expense(id, value, categoryBox.getValue(), note.getText(), date.getValue()));
        }
    }

    private void warnAboutLimit() {
        Category category = categoryBox.getValue();
        double spent = app.getTransactions().spentOn(category, YearMonth.from(date.getValue()));
        BudgetService.Status status = app.getBudget().check(category, spent);
        if (status == BudgetService.Status.OK) {
            return;
        }
        String message = "You spent " + money(spent) + " of your "
                + money(app.getBudget().getLimit(category).getMonthlyLimit()) + " limit for " + category + ".";
        if (status == BudgetService.Status.EXCEEDED) {
            showAlert(AlertType.ERROR, "Limit passed!", message);
        } else {
            showAlert(AlertType.WARNING, "Close to the limit", message);
        }
    }
}

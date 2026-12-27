/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.ui;

import birrwise.model.Category;
import birrwise.model.Income;
import birrwise.model.IncomeSource;
import birrwise.model.Transaction;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Parent;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** All transactions in a table with search, filters, edit and delete. */
public class HistoryView extends BaseView {
    private static final String ALL_TYPES = "All types";
    private static final String ALL_CATEGORIES = "All categories";

    private final ObservableList<Transaction> rows = FXCollections.observableArrayList();
    private final FilteredList<Transaction> filtered = new FilteredList<>(rows);
    private final TableView<Transaction> table = new TableView<>();
    private final TextField search = new TextField();
    private final ComboBox<String> typeBox = new ComboBox<>();
    private final ComboBox<String> categoryBox = new ComboBox<>();
    private final DatePicker from = new DatePicker();
    private final DatePicker to = new DatePicker();
    private final Label totals = new Label();

    public HistoryView(BirrWiseApp app) {
        super(app);
    }

    @Override
    public Parent build() {
        buildTable();
        BorderPane root = new BorderPane(table);
        root.setTop(new VBox(10, title("Transactions"), buildFilters()));
        root.setBottom(buildButtons());
        root.getStyleClass().add("screen");
        return root;
    }

    private HBox buildFilters() {
        search.setPromptText("Search note");
        search.setPrefWidth(130);
        from.setPromptText("From");
        from.setPrefWidth(115);
        to.setPromptText("To");
        to.setPrefWidth(115);
        typeBox.getItems().addAll(ALL_TYPES, "Income", "Expense");
        fillCategories();
        clearFilters();

        // Every change of a filter updates the table.
        search.textProperty().addListener((obs, oldText, newText) -> applyFilters());
        typeBox.setOnAction(e -> applyFilters());
        categoryBox.setOnAction(e -> applyFilters());
        from.setOnAction(e -> applyFilters());
        to.setOnAction(e -> applyFilters());

        Button clear = new Button("Clear");
        clear.setOnAction(e -> clearFilters());
        HBox filters = new HBox(8, search, typeBox, categoryBox, from, to, clear);
        filters.getStyleClass().add("filters");
        return filters;
    }

    /** "Other" is both a category and an income source; the HashSet stops it from appearing twice. */
    private void fillCategories() {
        Set<String> used = new HashSet<>();
        categoryBox.getItems().add(ALL_CATEGORIES);
        for (Category category : Category.values()) {
            if (used.add(category.toString())) {
                categoryBox.getItems().add(category.toString());
            }
        }
        for (IncomeSource source : IncomeSource.values()) {
            if (used.add(source.toString())) {
                categoryBox.getItems().add(source.toString());
            }
        }
    }

    private void clearFilters() {
        search.clear();
        typeBox.setValue(ALL_TYPES);
        categoryBox.setValue(ALL_CATEGORIES);
        from.setValue(null);
        to.setValue(null);
    }

    private void applyFilters() {
        filtered.setPredicate(this::matches);
        double income = 0;
        double balance = 0;
        for (Transaction t : filtered) {
            income += Math.max(t.getSignedAmount(), 0);
            balance += t.getSignedAmount();
        }
        totals.setText(filtered.size() + " shown   |   Income " + money(income)
                + "   |   Expenses " + money(income - balance) + "   |   Balance " + money(balance));
    }

    private boolean matches(Transaction t) {
        String text = search.getText().trim().toLowerCase(Locale.ROOT);
        String type = typeBox.getValue();
        String category = categoryBox.getValue();
        return t.getNote().toLowerCase(Locale.ROOT).contains(text)
                && (type.equals(ALL_TYPES) || type.equals(t.getType()))
                && (category.equals(ALL_CATEGORIES) || category.equals(t.getCategoryName()))
                && (from.getValue() == null || !t.getDate().isBefore(from.getValue()))
                && (to.getValue() == null || !t.getDate().isAfter(to.getValue()));
    }

    private void buildTable() {
        TableColumn<Transaction, LocalDate> date = column("Date", Transaction::getDate);
        TableColumn<Transaction, Double> amount = column("Amount", Transaction::getSignedAmount);
        amount.setCellFactory(col -> new MoneyCell());
        table.getColumns().add(date);
        table.getColumns().add(column("Type", Transaction::getType));
        table.getColumns().add(column("Category", Transaction::getCategoryName));
        table.getColumns().add(amount);
        table.getColumns().add(column("Note", Transaction::getNote));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No transactions to show"));

        // The sorted list lets the user sort by clicking a column header.
        SortedList<Transaction> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);
        date.setSortType(TableColumn.SortType.DESCENDING);
        table.getSortOrder().add(date);
    }

    private <V> TableColumn<Transaction, V> column(String name, Function<Transaction, V> getter) {
        TableColumn<Transaction, V> column = new TableColumn<>(name);
        column.setCellValueFactory(cell -> new SimpleObjectProperty<>(getter.apply(cell.getValue())));
        return column;
    }

    private HBox buildButtons() {
        Button edit = new Button("Edit");
        edit.setOnAction(e -> editSelected());
        Button delete = new Button("Delete");
        delete.setOnAction(e -> deleteSelected());
        HBox buttons = new HBox(10, edit, delete, totals);
        buttons.getStyleClass().add("filters");
        return buttons;
    }

    private void editSelected() {
        Transaction selected = getSelected();
        if (selected != null) {
            new TransactionFormView(app, selected instanceof Income, selected).show();
        }
    }

    private void deleteSelected() {
        Transaction selected = getSelected();
        if (selected != null && showAlert(AlertType.CONFIRMATION, "Delete this transaction?",
                selected.getCategoryName() + ", " + money(selected.getAmount()) + ", " + selected.getDate())) {
            tryAction(() -> app.getTransactions().delete(selected));
            app.getMainView().refresh();
        }
    }

    private Transaction getSelected() {
        Transaction selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(AlertType.INFORMATION, "Nothing selected", "Click a row in the table first.");
        }
        return selected;
    }

    @Override
    public void refresh() {
        rows.setAll(app.getTransactions().getAll());
        applyFilters();
    }

    /** Shows income in green and expenses in red. */
    private static class MoneyCell extends TableCell<Transaction, Double> {
        @Override
        protected void updateItem(Double value, boolean empty) {
            super.updateItem(value, empty);
            getStyleClass().removeAll("income", "expense");
            if (empty || value == null) {
                setText(null);
            } else {
                setText(money(value));
                getStyleClass().add(value > 0 ? "income" : "expense");
            }
        }
    }
}

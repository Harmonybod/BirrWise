/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.ui;

import birrwise.model.Transaction;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Locale;
import java.util.TreeSet;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/** The main window: user and month on top, menu on the left, the selected screen in the center. */
public class MainView extends BaseView {
    private final BorderPane root = new BorderPane();
    private final Label userName = new Label();
    private final ComboBox<YearMonth> monthBox = new ComboBox<>();
    private YearMonth month = YearMonth.now();
    private BaseView currentScreen;

    public MainView(BirrWiseApp app) {
        super(app);
    }

    @Override
    public Parent build() {
        root.setTop(buildTopBar());
        root.setLeft(buildMenu());
        show(new DashboardView(app));
        return root;
    }

    private HBox buildTopBar() {
        monthBox.setConverter(new MonthConverter());
        monthBox.setOnAction(e -> {
            if (monthBox.getValue() != null) { // null while the list is being refilled
                month = monthBox.getValue();
                currentScreen.refresh();
            }
        });
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox bar = new HBox(10, userName, space, new Label("Month:"), monthBox);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("top-bar");
        return bar;
    }

    private VBox buildMenu() {
        VBox menu = new VBox(8,
                menuButton("Dashboard", () -> show(new DashboardView(app))),
                menuButton("Transactions", () -> show(new HistoryView(app))),
                menuButton("Spending limits", () -> show(new LimitsView(app))),
                menuButton("Profile", () -> show(new ProfileView(app))),
                menuButton("+ Add income", () -> new TransactionFormView(app, true, null).show()),
                menuButton("+ Add expense", () -> new TransactionFormView(app, false, null).show()));
        menu.getStyleClass().add("menu");
        return menu;
    }

    private Button menuButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> action.run());
        return button;
    }

    private void show(BaseView screen) {
        currentScreen = screen;
        root.setCenter(screen.build());
        refresh();
    }

    /** Call this after every change of the data. */
    @Override
    public void refresh() {
        userName.setText("Hello, " + app.getAuth().getCurrentUser().getFullName());
        fillMonths();
        currentScreen.refresh();
    }

    /** The last 12 months plus every month that has a transaction, newest first. */
    private void fillMonths() {
        TreeSet<YearMonth> months = new TreeSet<>(Collections.reverseOrder());
        for (int i = 0; i < 12; i++) {
            months.add(YearMonth.now().minusMonths(i));
        }
        for (Transaction t : app.getTransactions().getAll()) {
            months.add(YearMonth.from(t.getDate()));
        }
        months.add(month);
        YearMonth selected = month;
        monthBox.getItems().setAll(months);
        monthBox.setValue(selected);
    }

    public YearMonth getMonth() {
        return month;
    }

    /** Shows 2026-12 as "December 2026". */
    private static class MonthConverter extends StringConverter<YearMonth> {
        private final DateTimeFormatter format = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

        @Override
        public String toString(YearMonth value) {
            return value == null ? "" : value.format(format);
        }

        @Override
        public YearMonth fromString(String text) {
            return YearMonth.parse(text, format);
        }
    }
}

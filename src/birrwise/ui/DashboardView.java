/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.ui;

import birrwise.service.TransactionService;
import java.time.YearMonth;
import java.util.Locale;
import javafx.scene.Parent;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** The totals of the selected month and a pie chart of the spending. */
public class DashboardView extends BaseView {
    private final Label income = new Label();
    private final Label expenses = new Label();
    private final Label balance = new Label();
    private final Label savingsRate = new Label();
    private final Label goalText = new Label();
    private final ProgressBar goalBar = new ProgressBar();
    private final PieChart chart = new PieChart();

    public DashboardView(BirrWiseApp app) {
        super(app);
    }

    @Override
    public Parent build() {
        HBox cards = new HBox(12, card("Income", income), card("Expenses", expenses),
                card("Balance", balance), card("Savings rate", savingsRate));
        goalBar.setMaxWidth(Double.MAX_VALUE);
        goalBar.setMinHeight(20); // stops the chart from squeezing the bar away
        chart.setAnimated(false);
        VBox.setVgrow(chart, Priority.ALWAYS);
        VBox root = new VBox(12, title("Dashboard"), cards, goalText, goalBar, chart);
        root.getStyleClass().add("screen");
        return root;
    }

    private VBox card(String name, Label value) {
        value.getStyleClass().add("card-value");
        VBox card = new VBox(5, new Label(name), value);
        card.getStyleClass().add("card");
        card.setPrefWidth(200);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    @Override
    public void refresh() {
        TransactionService service = app.getTransactions();
        YearMonth month = app.getMainView().getMonth();
        double totalIncome = service.totalIncome(month);
        double goal = app.getAuth().getCurrentUser().getIncomeGoal();

        income.setText(money(totalIncome));
        expenses.setText(money(service.totalExpenses(month)));
        balance.setText(money(service.balance(month)));
        savingsRate.setText(String.format(Locale.US, "%.1f%%", service.savingsRate(month)));
        goalText.setText("Income goal: " + money(totalIncome) + " of " + money(goal));
        goalBar.setProgress(Math.min(totalIncome / goal, 1));

        chart.getData().clear();
        service.spendingByCategory(month).forEach((category, amount) ->
                chart.getData().add(new PieChart.Data(category + " " + money(amount), amount)));
        chart.setTitle(chart.getData().isEmpty() ? "No expenses this month" : "Spending by category");
    }
}

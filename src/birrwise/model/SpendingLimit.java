/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.model;

import java.util.Locale;

/** The most a user wants to spend on one category in a month. */
public class SpendingLimit implements Storable {
    private final Category category;
    private final double monthlyLimit;

    public SpendingLimit(Category category, double monthlyLimit) {
        if (category == null) {
            throw new IllegalArgumentException("Please choose a category.");
        }
        if (!Double.isFinite(monthlyLimit) || monthlyLimit <= 0) {
            throw new IllegalArgumentException("The limit must be more than 0.");
        }
        this.category = category;
        this.monthlyLimit = monthlyLimit;
    }

    public Category getCategory() {
        return category;
    }

    public double getMonthlyLimit() {
        return monthlyLimit;
    }

    /** How much of the limit is used, e.g. 80.0 means 80%. */
    public double usagePercent(double spent) {
        return spent * 100 / monthlyLimit;
    }

    public boolean isExceeded(double spent) {
        return spent > monthlyLimit;
    }

    /** Format: category,limit */
    @Override
    public String toCsvLine() {
        return category.name() + "," + String.format(Locale.US, "%.2f", monthlyLimit);
    }
}

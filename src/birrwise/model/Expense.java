/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.model;

import java.time.LocalDate;

/** Money that goes out. */
public class Expense extends Transaction {
    private final Category category;

    /** Uses today's date. */
    public Expense(double amount, Category category, String note) {
        this(amount, category, note, LocalDate.now());
    }

    /** Uses the date the user chose. */
    public Expense(double amount, Category category, String note, LocalDate date) {
        super(amount, note, date);
        this.category = check(category);
    }

    /** Keeps an existing id (loaded from a file or edited). */
    public Expense(int id, double amount, Category category, String note, LocalDate date) {
        super(id, amount, note, date);
        this.category = check(category);
    }

    private static Category check(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Please choose a category.");
        }
        return category;
    }

    public Category getCategory() {
        return category;
    }

    @Override
    public double getSignedAmount() {
        return -getAmount();
    }

    @Override
    public String getType() {
        return "Expense";
    }

    @Override
    public String getCategoryName() {
        return category.toString();
    }

    @Override
    protected String getCategoryCode() {
        return category.name();
    }
}

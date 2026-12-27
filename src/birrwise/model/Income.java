/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.model;

import java.time.LocalDate;

/** Money that comes in. */
public class Income extends Transaction {
    private final IncomeSource source;

    /** Uses today's date. */
    public Income(double amount, IncomeSource source, String note) {
        this(amount, source, note, LocalDate.now());
    }

    /** Uses the date the user chose. */
    public Income(double amount, IncomeSource source, String note, LocalDate date) {
        super(amount, note, date);
        this.source = check(source);
    }

    /** Keeps an existing id (loaded from a file or edited). */
    public Income(int id, double amount, IncomeSource source, String note, LocalDate date) {
        super(id, amount, note, date);
        this.source = check(source);
    }

    private static IncomeSource check(IncomeSource source) {
        if (source == null) {
            throw new IllegalArgumentException("Please choose an income source.");
        }
        return source;
    }

    public IncomeSource getSource() {
        return source;
    }

    @Override
    public double getSignedAmount() {
        return getAmount();
    }

    @Override
    public String getType() {
        return "Income";
    }

    @Override
    public String getCategoryName() {
        return source.toString();
    }

    @Override
    protected String getCategoryCode() {
        return source.name();
    }
}

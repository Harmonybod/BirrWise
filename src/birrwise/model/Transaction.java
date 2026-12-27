/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.model;

import java.time.LocalDate;
import java.util.Locale;

/**
 * One movement of money. It is abstract because a transaction is always
 * either an Income or an Expense.
 */
public abstract class Transaction implements Storable {
    private static int nextId = 1; // shared by all transactions, so every id is unique

    private final int id;
    private double amount;
    private LocalDate date;
    private String note;

    /** Used for a new transaction: takes the next free id. */
    protected Transaction(double amount, String note, LocalDate date) {
        this(nextId, amount, note, date);
    }

    /** Used for a transaction that already has an id (loaded from a file or edited). */
    protected Transaction(int id, double amount, String note, LocalDate date) {
        this.id = id;
        setAmount(amount);
        setNote(note);
        setDate(date);
        if (id >= nextId) {
            nextId = id + 1;
        }
    }

    /** Income returns +amount, Expense returns -amount. */
    public abstract double getSignedAmount();

    /** "Income" or "Expense". */
    public abstract String getType();

    /** The category or income source as shown on the screen. */
    public abstract String getCategoryName();

    /** The category or income source as written in the file, e.g. FOOD. */
    protected abstract String getCategoryCode();

    /** Format: type,id,date,amount,category,note (the note is last, so it may contain commas). */
    @Override
    public String toCsvLine() {
        String amountText = String.format(Locale.US, "%.2f", amount);
        return String.join(",", getType(), String.valueOf(id), date.toString(),
                amountText, getCategoryCode(), note);
    }

    @Override
    public String toString() {
        return getType() + " #" + id + ": " + getCategoryName() + " " + amount + " ETB on " + date;
    }

    public int getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }

    public final void setAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("The amount must be more than 0.");
        }
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public final void setDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Please choose a date.");
        }
        this.date = date;
    }

    public String getNote() {
        return note;
    }

    public final void setNote(String note) {
        // One transaction is one line in the file, so line breaks become spaces.
        this.note = note == null ? "" : note.replaceAll("\\R", " ").trim();
    }
}

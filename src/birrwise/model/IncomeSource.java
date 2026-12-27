/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.model;

/** The places money can come from. */
public enum IncomeSource {
    SALARY("Salary"),
    ALLOWANCE("Allowance"),
    FREELANCE("Freelance"),
    GIFT("Gift"),
    OTHER("Other");

    private final String label;

    IncomeSource(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}

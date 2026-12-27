/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.model;

/** The kinds of things money can be spent on. */
public enum Category {
    FOOD("Food"),
    TRANSPORT("Transport"),
    RENT("Rent"),
    AIRTIME("Airtime"),
    EDUCATION("Education"),
    HEALTH("Health"),
    ENTERTAINMENT("Entertainment"),
    OTHER("Other");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}

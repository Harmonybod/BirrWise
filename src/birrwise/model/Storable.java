/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.model;

/** Anything that can be saved as one line of a CSV file. */
public interface Storable {
    String toCsvLine();
}

/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.model;

import java.util.Locale;

/** One person who uses the program. */
public class UserProfile implements Storable {
    private final String username;
    private String passwordHash; // never the real password
    private double incomeGoal;
    private String fullName;

    public UserProfile(String username, String passwordHash, double incomeGoal, String fullName) {
        // The username becomes a file name, so only letters and digits are allowed.
        if (username == null || !username.matches("[A-Za-z0-9]{3,20}")) {
            throw new IllegalArgumentException("The username must be 3 to 20 letters or digits.");
        }
        this.username = username.toLowerCase(Locale.ROOT);
        setPasswordHash(passwordHash);
        setIncomeGoal(incomeGoal);
        setFullName(fullName);
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public final void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isEmpty()) {
            throw new IllegalArgumentException("The password is missing.");
        }
        this.passwordHash = passwordHash;
    }

    public double getIncomeGoal() {
        return incomeGoal;
    }

    public final void setIncomeGoal(double incomeGoal) {
        if (!Double.isFinite(incomeGoal) || incomeGoal <= 0) {
            throw new IllegalArgumentException("The income goal must be more than 0.");
        }
        this.incomeGoal = incomeGoal;
    }

    public String getFullName() {
        return fullName;
    }

    public final void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Please enter the full name.");
        }
        this.fullName = fullName.trim();
    }

    /** Format: username,passwordHash,incomeGoal,fullName */
    @Override
    public String toCsvLine() {
        return String.join(",", username, passwordHash,
                String.format(Locale.US, "%.2f", incomeGoal), fullName);
    }
}

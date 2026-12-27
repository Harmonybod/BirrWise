/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.service;

import birrwise.model.UserProfile;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;

/** Sign up, log in, log out and profile changes. */
public class AuthService {
    private static final int MIN_PASSWORD_LENGTH = 6;
    // "users" is our own file; the others are names Windows does not allow for files.
    private static final String RESERVED_NAMES = "users|con|prn|aux|nul|com\\d|lpt\\d";

    private final DataStore<UserProfile> store;
    private final Map<String, UserProfile> users = new HashMap<>(); // username -> profile
    private UserProfile currentUser;

    public AuthService(FileManager files) {
        store = new DataStore<>(files, "users.csv", AuthService::parse);
        for (UserProfile user : store.getAll()) {
            users.put(user.getUsername(), user);
        }
    }

    public void signUp(String fullName, String username, String password, double incomeGoal) {
        String key = toKey(username);
        checkPassword(password);
        UserProfile user = new UserProfile(key, hash(key, password), incomeGoal, fullName);
        if (users.containsKey(key) || key.matches(RESERVED_NAMES)) {
            throw new IllegalArgumentException("The username \"" + key + "\" is already taken.");
        }
        store.add(user);
        users.put(key, user);
        currentUser = user;
    }

    public void logIn(String username, String password) {
        String key = toKey(username);
        UserProfile user = users.get(key);
        if (user == null || !user.getPasswordHash().equals(hash(key, password))) {
            throw new IllegalArgumentException("Wrong username or password.");
        }
        currentUser = user;
    }

    public void logOut() {
        currentUser = null;
    }

    /** An empty new password means "keep the old one". */
    public void updateProfile(String fullName, String newPassword, double incomeGoal) {
        String username = currentUser.getUsername();
        String passwordHash = currentUser.getPasswordHash();
        if (!newPassword.isEmpty()) {
            checkPassword(newPassword);
            passwordHash = hash(username, newPassword);
        }
        UserProfile updated = new UserProfile(username, passwordHash, incomeGoal, fullName);
        store.replace(currentUser, updated);
        users.put(username, updated);
        currentUser = updated;
    }

    public UserProfile getCurrentUser() {
        return currentUser;
    }

    private static String toKey(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    private static void checkPassword(String password) {
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "The password must have at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
    }

    /** Turns a password into a code that cannot be read back. The username makes equal passwords differ. */
    private static String hash(String username, String password) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] bytes = sha.digest((username + ":" + password).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available.", e);
        }
    }

    private static UserProfile parse(String line) {
        String[] parts = line.split(",", 4);
        return new UserProfile(parts[0], parts[1], Double.parseDouble(parts[2]), parts[3]);
    }
}

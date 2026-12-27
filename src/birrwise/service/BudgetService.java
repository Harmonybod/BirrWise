/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.service;

import birrwise.model.Category;
import birrwise.model.SpendingLimit;
import java.util.HashMap;
import java.util.Map;

/** Keeps one user's monthly limits and checks spending against them. */
public class BudgetService {
    public enum Status { OK, WARNING, EXCEEDED }

    private static final double WARNING_PERCENT = 80;

    private final DataStore<SpendingLimit> store;
    private final Map<Category, SpendingLimit> limits = new HashMap<>();

    public BudgetService(FileManager files, String username) {
        store = new DataStore<>(files, "limits_" + username + ".csv", BudgetService::parse);
        for (SpendingLimit limit : store.getAll()) {
            limits.put(limit.getCategory(), limit);
        }
    }

    /** Returns null when the category has no limit. */
    public SpendingLimit getLimit(Category category) {
        return limits.get(category);
    }

    /** Adds a limit, or changes it if the category already has one. */
    public void setLimit(Category category, double amount) {
        SpendingLimit newLimit = new SpendingLimit(category, amount);
        SpendingLimit oldLimit = limits.get(category);
        if (oldLimit == null) {
            store.add(newLimit);
        } else {
            store.replace(oldLimit, newLimit);
        }
        limits.put(category, newLimit);
    }

    public void removeLimit(Category category) {
        store.remove(limits.get(category));
        limits.remove(category);
    }

    /** OK below 80%, WARNING from 80%, EXCEEDED above the limit. */
    public Status check(Category category, double spent) {
        SpendingLimit limit = limits.get(category);
        if (limit == null) {
            return Status.OK;
        }
        if (limit.isExceeded(spent)) {
            return Status.EXCEEDED;
        }
        return limit.usagePercent(spent) >= WARNING_PERCENT ? Status.WARNING : Status.OK;
    }

    private static SpendingLimit parse(String line) {
        String[] parts = line.split(",");
        return new SpendingLimit(Category.valueOf(parts[0]), Double.parseDouble(parts[1]));
    }
}

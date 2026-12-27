/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise.service;

import birrwise.model.Category;
import birrwise.model.Expense;
import birrwise.model.Income;
import birrwise.model.IncomeSource;
import birrwise.model.Transaction;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Keeps one user's transactions and calculates the monthly totals. */
public class TransactionService {
    private final DataStore<Transaction> store;

    public TransactionService(FileManager files, String username) {
        store = new DataStore<>(files, username + ".csv", TransactionService::parse);
    }

    public List<Transaction> getAll() {
        return store.getAll();
    }

    public void add(Transaction transaction) {
        store.add(transaction);
    }

    public void update(Transaction oldOne, Transaction newOne) {
        store.replace(oldOne, newOne);
    }

    public void delete(Transaction transaction) {
        store.remove(transaction);
    }

    public double totalIncome(YearMonth month) {
        return inMonth(month)
                .filter(t -> t instanceof Income)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double totalExpenses(YearMonth month) {
        return inMonth(month)
                .filter(t -> t instanceof Expense)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /** Polymorphism: each object knows its own sign, so no type check is needed. */
    public double balance(YearMonth month) {
        return inMonth(month).mapToDouble(Transaction::getSignedAmount).sum();
    }

    /** The part of the income that was not spent, in percent. */
    public double savingsRate(YearMonth month) {
        double income = totalIncome(month);
        return income == 0 ? 0 : balance(month) * 100 / income;
    }

    public Map<Category, Double> spendingByCategory(YearMonth month) {
        return inMonth(month)
                .filter(t -> t instanceof Expense)
                .map(t -> (Expense) t)
                .collect(Collectors.groupingBy(Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)));
    }

    public double spentOn(Category category, YearMonth month) {
        return spendingByCategory(month).getOrDefault(category, 0.0);
    }

    private Stream<Transaction> inMonth(YearMonth month) {
        return store.getAll().stream().filter(t -> YearMonth.from(t.getDate()).equals(month));
    }

    /** Turns one line of the file back into an Income or an Expense. */
    private static Transaction parse(String line) {
        String[] parts = line.split(",", 6); // type,id,date,amount,category,note
        int id = Integer.parseInt(parts[1]);
        LocalDate date = LocalDate.parse(parts[2]);
        double amount = Double.parseDouble(parts[3]);
        return switch (parts[0]) {
            case "Income" -> new Income(id, amount, IncomeSource.valueOf(parts[4]), parts[5], date);
            case "Expense" -> new Expense(id, amount, Category.valueOf(parts[4]), parts[5], date);
            default -> throw new IllegalArgumentException("Unknown type: " + parts[0]);
        };
    }
}

/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise;

import birrwise.model.*;
import birrwise.service.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;

/** Console test for the model and service classes. Uses a temporary folder, not the real data. */
public class ServiceTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws IOException {
        Path folder = Files.createTempDirectory("birrwise-test");
        FileManager files = new FileManager(folder.toString());
        testLogin(files);
        testTotals(files);
        testLimits(files);
        testSaveAndLoad(files);
        testDamagedFile(files, folder);
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testLogin(FileManager files) {
        AuthService auth = new AuthService(files);
        auth.signUp("Abebe, Kebede", "Abebe", "secret1", 5000);
        check("sign up logs in", auth.getCurrentUser().getUsername().equals("abebe"));
        checkRejected("duplicate username", () -> auth.signUp("A", "ABEBE", "secret1", 1));
        checkRejected("short password", () -> auth.signUp("A", "sara", "12345", 1));
        checkRejected("unsafe username", () -> auth.signUp("A", "../x", "secret1", 1));
        checkRejected("reserved username", () -> auth.signUp("A", "users", "secret1", 1));
        checkRejected("empty name", () -> auth.signUp(" ", "sara", "secret1", 1));
        checkRejected("wrong password", () -> auth.logIn("abebe", "wrong"));
        checkRejected("unknown user", () -> auth.logIn("nobody", "secret1"));
        auth.updateProfile("Abebe K.", "newpass", 6000);

        AuthService again = new AuthService(files);
        checkRejected("old password", () -> again.logIn("abebe", "secret1"));
        again.logIn("abebe", "newpass");
        check("profile changes are saved", again.getCurrentUser().getFullName().equals("Abebe K."));
    }

    private static void testTotals(FileManager files) {
        YearMonth month = YearMonth.of(2026, 12);
        TransactionService service = new TransactionService(files, "totals");
        check("empty month", service.savingsRate(month) == 0 && service.balance(month) == 0);
        service.add(new Income(1000, IncomeSource.SALARY, "", LocalDate.of(2026, 12, 1)));
        service.add(new Expense(200, Category.FOOD, "", LocalDate.of(2026, 12, 2)));
        service.add(new Expense(50, Category.FOOD, "", LocalDate.of(2026, 12, 31)));
        service.add(new Expense(999, Category.FOOD, "", LocalDate.of(2025, 12, 2)));
        check("income", service.totalIncome(month) == 1000);
        check("expenses", service.totalExpenses(month) == 250);
        check("balance", service.balance(month) == 750);
        check("savings rate", service.savingsRate(month) == 75);
        check("by category", service.spentOn(Category.FOOD, month) == 250);
        check("unused category", service.spentOn(Category.RENT, month) == 0);
        checkRejected("negative amount", () -> new Expense(-1, Category.FOOD, ""));
        checkRejected("not a number", () -> new Expense(Double.NaN, Category.FOOD, ""));
        checkRejected("missing category", () -> new Expense(1, null, ""));
        checkRejected("missing date", () -> new Expense(1, Category.FOOD, "", null));
    }

    private static void testLimits(FileManager files) {
        BudgetService budget = new BudgetService(files, "limits");
        check("no limit", budget.check(Category.FOOD, 1e9) == BudgetService.Status.OK);
        budget.setLimit(Category.FOOD, 50);
        budget.setLimit(Category.FOOD, 100);
        check("79 of 100", budget.check(Category.FOOD, 79) == BudgetService.Status.OK);
        check("80 of 100", budget.check(Category.FOOD, 80) == BudgetService.Status.WARNING);
        check("100 of 100", budget.check(Category.FOOD, 100) == BudgetService.Status.WARNING);
        check("101 of 100", budget.check(Category.FOOD, 101) == BudgetService.Status.EXCEEDED);
        BudgetService again = new BudgetService(files, "limits");
        check("limit is saved", again.getLimit(Category.FOOD).getMonthlyLimit() == 100);
        again.removeLimit(Category.FOOD);
        check("limit is removed", new BudgetService(files, "limits").getLimit(Category.FOOD) == null);
    }

    private static void testSaveAndLoad(FileManager files) {
        TransactionService service = new TransactionService(files, "saved");
        Expense first = new Expense(10.5, Category.FOOD, "bread, milk\nand ዳቦ");
        service.add(first);
        service.update(first, new Expense(first.getId(), 20, Category.HEALTH, first.getNote(), first.getDate()));
        Transaction loaded = new TransactionService(files, "saved").getAll().get(0);
        check("edit keeps the id", loaded.getId() == first.getId());
        check("edit is saved", loaded.getAmount() == 20 && loaded.getCategoryName().equals("Health"));
        check("note is saved", loaded.getNote().equals("bread, milk and ዳቦ"));
        check("new id is unique", new Income(1, IncomeSource.GIFT, "").getId() > loaded.getId());
        service.delete(service.getAll().get(0));
        check("delete is saved", new TransactionService(files, "saved").getAll().isEmpty());
    }

    private static void testDamagedFile(FileManager files, Path folder) throws IOException {
        Files.writeString(folder.resolve("bad.csv"), "rubbish\nIncome,7,2026-12-01,100.00,GIFT,ok\n");
        check("bad line is skipped", new TransactionService(files, "bad").getAll().size() == 1);
        check("damaged file is backed up", Files.exists(folder.resolve("bad.csv.bak")));
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (ok) {
            passed++;
        } else {
            failed++;
        }
    }

    private static void checkRejected(String name, Runnable action) {
        try {
            action.run();
            check(name + " is rejected", false);
        } catch (IllegalArgumentException e) {
            check(name + " is rejected", true);
        }
    }
}

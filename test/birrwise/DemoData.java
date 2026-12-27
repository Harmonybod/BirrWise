/*
 * BirrWise - Personal Income and Expense Tracker
 * Authors: Eyosias Belhu, Milky Solomon, Eldana Babu,
 *          Yared Menda, Firomi Demelash
 * Date: Dec 27, 2026
 */
package birrwise;

import birrwise.model.*;
import birrwise.service.*;
import java.time.LocalDate;

/** Creates a sample profile for the demo: username "demo", password "demo123". Run it once. */
public class DemoData {
    public static void main(String[] args) {
        FileManager files = new FileManager("data");
        new AuthService(files).signUp("Demo User", "demo", "demo123", 20000);

        TransactionService service = new TransactionService(files, "demo");
        LocalDate thisMonth = LocalDate.now().withDayOfMonth(1);
        LocalDate lastMonth = thisMonth.minusMonths(1);
        service.add(new Income(12000, IncomeSource.SALARY, "Part-time job", lastMonth));
        service.add(new Expense(4000, Category.RENT, "Room rent", lastMonth.plusDays(1)));
        service.add(new Expense(2300, Category.FOOD, "Groceries", lastMonth.plusDays(9)));
        service.add(new Income(12000, IncomeSource.SALARY, "Part-time job", thisMonth));
        service.add(new Income(3500, IncomeSource.FREELANCE, "Logo design", thisMonth));
        service.add(new Expense(4000, Category.RENT, "Room rent", thisMonth));
        service.add(new Expense(1700, Category.FOOD, "Groceries", thisMonth));
        service.add(new Expense(450, Category.TRANSPORT, "Taxi and bus", thisMonth));
        service.add(new Expense(600, Category.AIRTIME, "Data package", thisMonth));

        BudgetService budget = new BudgetService(files, "demo");
        budget.setLimit(Category.FOOD, 2000);
        budget.setLimit(Category.TRANSPORT, 1000);
        budget.setLimit(Category.AIRTIME, 500);
        System.out.println("Created the profile \"demo\" with the password \"demo123\".");
    }
}

# BirrWise study guide

## The program in one minute

BirrWise has three packages. **ui** shows the screens, **service** does the work, **model** holds the data.
A screen never changes data directly. It always asks a service.

**What happens when you add an expense:**

1. `MainView`: the "+ Add expense" button opens `TransactionFormView`.
2. `TransactionFormView.save()` checks the amount and creates an `Expense` object.
3. `TransactionService.add()` passes it to `DataStore`.
4. `DataStore` asks `FileManager` to write the CSV file, then keeps the new list.
5. `MainView.refresh()` updates the current screen.
6. `BudgetService.check()` decides if a limit warning is needed.

Learn this path well. It answers most "how does it work?" questions.

## Where each course topic is used

| Topic | Where to point |
|---|---|
| Encapsulation | `Transaction`: private fields, and `setAmount()` rejects 0 and negative numbers |
| Inheritance | `Income` and `Expense` extend `Transaction`; every screen extends `BaseView` |
| Polymorphism | `TransactionService.balance()` calls `getSignedAmount()` without checking the type |
| Abstraction | `Transaction` and `BaseView` are abstract classes |
| Interface | `Storable` has one method, `toCsvLine()` |
| Overloading | `Expense` has three constructors |
| Static member | `Transaction.nextId` is shared, so every new id is different |
| Generics | `DataStore<T extends Storable>` stores transactions, limits and profiles |
| Collections | `ArrayList` in `DataStore`, `HashMap` in `AuthService` and `BudgetService`, `HashSet` in `HistoryView` |
| Streams | `TransactionService`: `filter`, `mapToDouble`, `sum`, `groupingBy` |
| Exceptions | `BaseView.tryAction()` catches errors and shows an Alert |
| Lambdas and events | Every `setOnAction(e -> ...)` |

## Five parts to present

The parts match the responsibilities in the proposal. Each person should open their files, read every method and explain it aloud.

| Part | Files |
|---|---|
| 1. Model classes | everything in `model` |
| 2. Service layer | `TransactionService`, `BudgetService`, `AuthService` |
| 3. Main screens | `BirrWiseApp`, `BaseView`, `MainView`, `DashboardView`, `HistoryView` |
| 4. Forms and file storage | `LoginView`, `TransactionFormView`, `LimitsView`, `ProfileView`, `DataStore`, `FileManager` |
| 5. Testing and documentation | `ServiceTest`, `DemoData`, `README.md` |

## Likely questions

**Why is Transaction abstract?**
A transaction is always an income or an expense, so a plain `Transaction` object makes no sense. Abstract prevents `new Transaction(...)`.

**Why use both an interface and an abstract class?**
`Storable` only says what a class can do: become a CSV line. `Transaction` also shares fields and code. A class can implement many interfaces but extend only one class.

**Show me polymorphism.**
`balance()` adds up `getSignedAmount()` for every item in one list. `Income` returns a plus, `Expense` returns a minus. Java picks the right method while the program runs.

**What does `T extends Storable` mean?**
`DataStore` accepts any type that has `toCsvLine()`. Without that rule it could not save the items.

**Why a HashMap for users?**
It finds a profile by username directly, without searching a whole list.

**What happens if I type letters in the amount?**
`parseAmount()` throws an `IllegalArgumentException`. `tryAction()` catches it and shows an Alert. The form stays open.

**How is the password stored?**
As a SHA-256 hash, not as plain text. At log in we hash the typed password and compare. This is simple course-level security; a real system would use a slow hash such as bcrypt with a random salt.

**What happens if saving fails?**
`DataStore` saves first and changes its list only after that. The user sees an error, and the list in memory stays as it was.

**Why save the note last in the CSV line?**
The note may contain commas. `split(",", 6)` stops after six parts, so the commas in the note are safe.

**Is the balance for all time or for one month?**
The dashboard shows the selected month. The Transactions screen shows the balance of the rows you can see.

**What would you improve?**
Use `BigDecimal` for money, add a database, and add export to Excel.

## Demo plan (about 3 minutes)

1. Log in as `demo` / `demo123` and show the dashboard. Change the month.
2. Open Spending limits. Airtime is red because it is passed, and Food is orange.
3. Add a Food expense of 500. The red alert appears.
4. Try the amount `abc` to show the error message.
5. Open Transactions. Search, filter, sort, then edit one row.
6. Close and open the program again to show that the data is saved.

## Practice changes

He may ask you to change something live. Try these first:

- Add a new category (`Category.java`, one line).
- Change the warning from 80% to 90% (`BudgetService.java`).
- Change the minimum password length (`AuthService.java`).
- Change the main colour (`style.css`).

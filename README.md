# BirrWise

A personal income and expense tracker built with Java and JavaFX. All amounts are in Ethiopian Birr (ETB).

Course: Object Oriented Programming (SEng6022)
Authors: Eyosias Belhu, Milky Solomon, Eldana Babu, Yared Menda, Firomi Demelash
Date: Dec 27, 2026

## Features

- Sign up, log in, edit the profile and log out
- Add, edit and delete income and expenses
- Monthly limit per category, with a warning at 80% and a red alert when it is passed
- Dashboard with income, expenses, balance, savings rate and a pie chart for each month
- Transaction table with search, filters and sorting
- Everything is saved to CSV files in the `data` folder after every change

## How to run

You need JDK 21 or newer. The JavaFX 21 files for Windows are in `lib`.
On Linux or macOS, replace them with the JavaFX 21 jars for that system.

- **Windows:** double-click `run.bat`
- **VS Code:** open the `BirrWise` folder and press F5

Sample profile: username `demo`, password `demo123`.
If the `data` folder is missing, run `test/birrwise/DemoData.java` once to create it again.

## Folders

| Folder | What is inside |
|---|---|
| `src/birrwise/model` | Data classes: Transaction, Income, Expense, SpendingLimit, UserProfile |
| `src/birrwise/service` | Logic: log in, totals, limits, saving files |
| `src/birrwise/ui` | JavaFX screens |
| `test/birrwise` | Console test (`ServiceTest`) and sample data (`DemoData`) |

## Authors
Eyosias Belhu, Milky Solomon, Yared Menda, Firomi Demelash, Eldana Babu
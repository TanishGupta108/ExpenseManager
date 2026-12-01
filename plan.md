# Simple Expense Manager — Project Plan

## 1. Why this project exists

The original `ExpenseTracker` project is feature-rich but uses a heavy architecture
(layered UI → controller → service → DAO, custom exceptions, generics, interfaces,
Maven, H2 for tests, MySQL server). Explaining all of that in a viva is stressful.

This project (`SimpleExpenseManager`) keeps **every feature** but explains itself in
**three sentences**:

> A Java Swing desktop app. All SQL lives in one `Database` class. Data is stored in
> one SQLite file — no server to install, no configuration, nothing to explain beyond
> "the app reads and writes a database file."

## 2. Simplification rules

| Original | Simplified | Why easier in viva |
|---|---|---|
| MySQL server + config.properties | SQLite embedded (one `.db` file) | "No installation — the database is just a file" |
| 5 layers (ui → controller → service → dao → db) | 3 layers (ui → db → model) | "The screen calls one Database class" |
| Separate DAO per table, interfaces, generics | One `Database.java` with static methods | "All SQL is in one place" |
| 5 custom exception classes | Standard `IllegalArgumentException` / null returns | No exception hierarchy to draw |
| BigDecimal everywhere | `double` with 2-decimal rounding | Simple arithmetic anyone can follow |
| Maven + plain javac both supported | Plain `javac` + 3 batch scripts | `build.bat` then `run.bat` — done |
| H2 + 16-test custom framework | Small `TestRunner.java` with plain asserts | "One test file, no library" |
| 66 source files | ~20 source files | Fits in a report appendix |

**Nothing below is removed:** registration, login, roles, income/expense CRUD,
search/filter, categories, payment methods, monthly budgets with 4 statuses,
dashboard, reports, CSV export, admin panel (users, categories, all transactions,
system overview).

## 3. Technology stack (the viva answer)

| Layer | Choice | One-line explanation |
|---|---|---|
| Language | Java 8 | Written in core Java |
| UI | Swing | Standard Java desktop GUI toolkit |
| Database | SQLite via JDBC | A relational database stored in one file |
| Driver | `sqlite-jdbc` jar in `lib/` | The only external library |
| Money | `double`, rounded to 2 decimals | Simple and readable |
| Passwords | Salted SHA-256 | Passwords are never stored as plain text |
| Build | `javac` + batch scripts | No build tool needed |

## 4. Architecture

```
┌─────────────────────────────────────────────┐
│  Swing UI  (src/ui)                         │
│  LoginFrame, MainFrame, panels, dialogs     │
│  — collects input, shows results            │
└──────────────────┬──────────────────────────┘
                   │ calls static methods
┌──────────────────▼──────────────────────────┐
│  Database  (src/db/Database.java)           │
│  — every SQL statement lives here           │
│  — PreparedStatement only (safe from SQL    │
│    injection)                               │
└──────────────────┬──────────────────────────┘
                   │ reads / writes rows
┌──────────────────▼──────────────────────────┐
│  SQLite file  (data/expense_manager.db)     │
│  — 4 tables: users, categories,             │
│    transactions, budgets                    │
└─────────────────────────────────────────────┘
```

Model classes (`User`, `Transaction`, `Budget`, `Category`) are plain data holders
with getters/setters — no logic inside them beyond the budget-status calculation.

## 5. Database schema

```sql
users          (user_id PK, name, email UNIQUE, username UNIQUE,
                password, phone, role)
categories     (category_id PK, name, type, UNIQUE(name, type))
transactions   (transaction_id PK, user_id FK, category_id FK,
                amount, date, type, description, payment_method)
budgets        (budget_id PK, user_id FK, category_id FK,
                amount, month, year, UNIQUE(user_id, category_id, month, year))
```

- `date` is stored as text `YYYY-MM-DD` (SQLite has no date type; this is a nice
  viva point).
- `role` is `USER` or `ADMIN`. Budget status is **calculated**, never stored:
  `Within / Warning (≥80%) / Reached (=100%) / Over (>100%)`.

## 6. Features

**Regular user**
1. Register / login / logout
2. Add, edit, delete income and expense entries
3. Filter and search transactions (type, category, date range, keyword)
4. Set a monthly budget per expense category
5. See live budget status with colour
6. Dashboard: income, expenses, balance, total budget, remaining budget,
   top spending category, budget warnings, recent transactions, bar chart
7. Reports: monthly totals, category breakdown, budget vs actual
8. Export the visible report to CSV

**Administrator** (login `admin` / `admin123`)
1. System overview (user count, transaction count, total income/expense)
2. Manage users (change role, delete)
3. Manage categories (add, delete)
4. View every transaction of every user

## 7. File map

```
SimpleExpenseManager/
├── src/
│   ├── Main.java              entry point
│   ├── model/                 User, Transaction, Budget, Category
│   ├── db/Database.java       ALL database code
│   ├── util/                  PasswordUtil, CsvUtil
│   └── ui/                    LoginFrame, MainFrame, 5 panels, 2 dialogs, UIUtil
├── test/TestRunner.java       self-contained test suite
├── data/                      expense_manager.db is created here
├── lib/                       sqlite-jdbc + slf4j jars
├── build.bat / run.bat / run-tests.bat
├── plan.md / agents.md / README.md
```

## 8. Build & run

```
build.bat          compile everything into build\classes
run.bat            start the app (builds first if needed)
run-tests.bat      run the test suite against a temporary database
```

The database file `data/expense_manager.db` is created automatically on first run
and seeded with one admin account plus default income/expense categories.

## 9. Implementation steps

1. ✅ Project skeleton + SQLite driver jars
2. ✅ plan.md + agents.md
3. Model classes (User, Transaction, Budget, Category)
4. `Database.java` — schema creation, seeding, all queries
5. Utilities — PasswordUtil (salted SHA-256), CsvUtil (export)
6. UI — LoginFrame → MainFrame → Dashboard / Transactions / Budgets /
   Reports / Admin panels + dialogs
7. Build/run/test scripts
8. TestRunner covering auth, transactions, budgets, reports, admin
9. Compile, run tests, fix, final README

## 10. Viva cheat-sheet

- **Q: Why SQLite?** → No server needed; the whole database is one file, which makes
  the project portable and easy to demonstrate.
- **Q: Is it safe from SQL injection?** → Yes; every query uses `PreparedStatement`
  with `?` placeholders, never string concatenation.
- **Q: How are passwords stored?** → As a salted SHA-256 hash (`PasswordUtil.java`);
  the plain password is never saved.
- **Q: How is budget status calculated?** → From actual expenses for that
  category/month compared to the budget amount; it is never stored, so it can never
  go out of date.
- **Q: What design patterns / OOP concepts?** → Encapsulation (model classes),
  separation of concerns (UI vs database), polymorphism (Swing event listeners),
  static utility classes.
- **Q: How do you handle errors?** → DAO methods wrap `SQLException`; the UI shows a
  friendly message dialog instead of a stack trace.

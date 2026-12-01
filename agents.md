# agents.md — Working on Simple Expense Manager

Instructions for anyone (human or AI agent) who continues work on this project.

## What this project is

A college Java mini-project: a Swing desktop app for tracking income/expenses and
monthly category budgets, backed by an embedded SQLite database. The design goal is
**maximum features with minimum concepts** — everything must stay explainable in a
student viva.

Read `plan.md` first for the full rationale and architecture.

## Hard rules (do not break these)

1. **One database class.** All SQL stays in `src/db/Database.java`. No new DAO
   classes, no ORM, no connection pools, no repositories.
2. **No new frameworks or libraries.** The only dependencies are the jars already in
   `lib/` (sqlite-jdbc + slf4j). No Maven, no Gradle, no Spring, no JUnit.
3. **No new layers.** UI calls `Database` static methods directly. Do not introduce
   controllers, services, or interfaces "for cleanliness".
4. **Java 8 language level.** No `var`, no records, no switch expressions, no
   text blocks. The college machines run JDK 8.
5. **`PreparedStatement` everywhere.** Never build SQL by concatenating user input.
6. **Money is `double`, rounded to 2 decimals** (`Math.round(x * 100) / 100.0`).
   Do not switch to BigDecimal — it is a deliberate simplification.
7. **Passwords stay hashed** (salted SHA-256 via `PasswordUtil`). Never store or log
   plain-text passwords.
8. **Keep the file count low.** Prefer adding a method to an existing class over
   creating a new class. If a change adds more than ~3 new files, reconsider.
9. **Swing only on the EDT.** UI updates go through `SwingUtilities.invokeLater`
   when started from `main`.
10. **The DB file is disposable.** `data/expense_manager.db` is auto-created and
    seeded; deleting it must always be safe (the app recreates it).

## Layout

```
src/Main.java          entry point: opens DB, shows LoginFrame
src/model/             plain data classes: User, Transaction, Budget, Category
src/db/Database.java   connection, schema creation, seeding, ALL queries
src/util/              PasswordUtil (hashing), CsvUtil (export)
src/ui/                frames, panels, dialogs, shared UI helpers
test/TestRunner.java   self-contained tests (plain asserts, temp DB)
lib/                   sqlite-jdbc, slf4j-api, slf4j-nop
data/                  expense_manager.db (auto-generated, gitignore-able)
```

## Common tasks

| Task | Where to work |
|---|---|
| Add a transaction field (e.g. "payment method") | `model/Transaction.java`, `db/Database.java` (schema + insert/update/select + mapRow), `ui/TransactionDialog.java`, `ui/TransactionPanel.java` |
| Add a new report | new method in `Database.java`, new panel or section in `ui/ReportPanel.java` |
| Change budget status rules | `model/Budget.java` (`getStatus()`) and the threshold constant |
| Change colors / fonts | `ui/UIUtil.java` only |
| Add a test | `test/TestRunner.java` — follow the existing plain-assert style |

## Conventions

- Package names are lowercase; class names are PascalCase.
- UI class names end with `Panel`, `Frame`, or `Dialog`.
- `Database` methods are `public static`, return model objects / `List<…>` / `int`,
  and throw `IllegalArgumentException` with a user-readable message on bad input.
- Dates are `java.time.LocalDate` in code, text `YYYY-MM-DD` in SQLite.
- Enum-like types (`role`, `type`) are stored as short strings: `USER`/`ADMIN`,
  `INCOME`/`EXPENSE`.
- Currency display: `String.format("₹%.2f", amount)`.

## Build / run / test (Windows)

```
build.bat          javac everything into build\classes
run.bat            build if needed, then start the app
run-tests.bat      compile + run TestRunner against a temp DB
```

There is no CI. Before declaring any change done:

1. `build.bat` must succeed with zero errors.
2. `run-tests.bat` must report all tests passed.
3. Manually launch `run.bat` once if UI code was touched.

## Default seed data

| Account | Password | Role |
|---|---|---|
| `admin` | `admin123` | ADMIN |

Default expense categories: Food, Transport, Shopping, Education, Entertainment,
Bills, Healthcare, Rent, Other.
Default income categories: Salary, Freelance, Other.
Payment methods: Cash, UPI, Debit Card, Credit Card, Net Banking.

## What NOT to do

- Do not "upgrade" to MySQL, JDBC repositories, or a web UI.
- Do not add a DI framework, logging framework, or unit-test framework.
- Do not split `Database.java` into multiple DAO files.
- Do not change the batch-script build into Maven/Gradle.
- Do not remove the admin role or any user-facing feature "to simplify".
- Do not store computed values (budget spent/status) in the database — calculate
  them on read, as the code does now.

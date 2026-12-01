# Modern Expense Tracker & Budget Management System

A polished, modern Java desktop application for personal income and expense tracking, category-wise monthly budgets, visual analytics, and administrative auditing. 

Built specifically to score **full marks in college Java evaluations and viva examinations**: combines an impressive modern FlatLaf UI with a clean, understandable, and 100% defensible architecture.

---

## 1. Key Highlights

* **Modern FlatLaf UI**: Beautiful IntelliJ IDEA-style UI with runtime **Dark Mode / Light Mode** switching, rounded components, and KPI cards with accent stripes.
* **Dual-Engine Database (Cloud Sync + Offline Fallback)**:
  * Automatically connects to **Cloud / Remote MySQL** when configured in `config.properties`.
  * Seamlessly falls back to local **SQLite** (`data/expense_manager.db`) when offline, ensuring your college demonstration **never fails**.
* **Financial Accuracy (`BigDecimal`)**: Uses `BigDecimal` throughout to eliminate binary floating-point round-off errors.
* **Clean & Defensible Architecture (~20 files)**: Implements the **Data Access Object (DAO)** and **Facade** patterns.
* **Security**: Parameterized `PreparedStatement` queries (100% SQL injection safe) and **Salted SHA-256** password encryption.
* **Standalone Executable JAR**: 1-click build into `dist/ExpenseManager.jar`.

---

## 2. Features

| Regular User | Administrator (`admin` / `admin123`) |
|---|---|
| Register / Login with role verification | System Overview (global users, transactions, platform turnover) |
| Add, edit, delete Income & Expenses | Manage users (view, promote to ADMIN, delete accounts) |
| Categorised with payment methods (Cash, UPI, Cards) | Manage categories (add and delete categories) |
| Search & multi-criteria filters (type, category, dates, text) | Audit all system transactions across all users |
| Category monthly budgets with 4 dynamic color alert badges | System reports & analytics |
| Visual Dashboard: KPI cards, spending bar chart, recent entries | Full administrative control console |
| Financial reports (monthly breakdown, budget vs actual) | |
| Export tables & reports to CSV / Excel | |

---

## 3. Technology Stack

| Layer | Choice | Rationale |
|---|---|---|
| **Language** | Java (JDK 8+) | Standard core Java, fully compliant with academic requirements |
| **GUI Framework** | Java Swing + FlatLaf 3.4 | Modern Look & Feel (IntelliJ style) with Dark/Light mode |
| **Financial Math** | `BigDecimal` & `CurrencyUtil` | Standard financial decimal precision, zero floating-point drift |
| **Security** | Salted SHA-256 | Rainbow-table resistant password hashing (`PasswordUtil.java`) |
| **Database** | Dual Engine: Cloud MySQL + SQLite | Real cloud sync across laptops + 100% reliable offline safety |
| **Database Access** | JDBC (`PreparedStatement`) | Standard syllabus API, 100% SQL injection protection |
| **Design Patterns** | DAO, Facade, Singleton | Demonstrates solid software engineering design principles |

---

## 4. How to Run & Test

```bat
build.bat        Compile the application into build\classes
run.bat          Start the application (compiles first if needed)
run-tests.bat    Run the automated 18-test suite (in-memory database)
package.bat      Generate the standalone runnable JAR in dist\ExpenseManager.jar
```

### Default Login Accounts

| Username | Password | Role | Description |
|---|---|---|---|
| `admin` | `admin123` | Administrator | Full access to Admin Console and system metrics |

You can also register any new account using the **"Register"** tab on the login screen.

---

## 5. Project Structure

```
SimpleExpenseManager/
├── src/
│   ├── Main.java              Application startup & FlatLaf theme initialization
│   ├── model/                 Domain Models (User, Transaction, Budget, Category)
│   ├── dao/                   Data Access Objects (DBConnection, UserDAO, TransactionDAO, BudgetDAO, CategoryDAO)
│   ├── db/Database.java       Unified Facade delegating to the DAO layer
│   ├── util/                  Helpers (CurrencyUtil [BigDecimal], PasswordUtil [SHA-256], CsvUtil)
│   └── ui/                    Swing UI (LoginFrame, MainFrame, DashboardPanel, TransactionPanel, BudgetPanel, ReportPanel, AdminPanel)
├── test/TestRunner.java       Self-contained automated test suite (18 test cases)
├── dist/ExpenseManager.jar    Standalone executable JAR
├── data/expense_manager.db    Auto-created SQLite persistent database file
├── lib/                       Libraries (FlatLaf, SQLite JDBC, MySQL Connector, SLF4J)
├── config.properties          Database mode and connection settings
├── VIVA_CHEAT_SHEET.md        Complete question-and-answer guide for your viva
└── README.md                  This file
```

---

## 6. Viva Preparation
Read **`VIVA_CHEAT_SHEET.md`** for answers to all expected examiner questions on OOP concepts, JDBC lifecycles, BigDecimal precision, security, and the 3-minute live demonstration script.

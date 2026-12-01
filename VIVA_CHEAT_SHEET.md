# Viva Defense Cheat Sheet & Project Guide
## Modern Expense Tracker & Budget Management System

Use this document to prepare for your viva. Every question has a clear, confident answer and references the exact file in your codebase so you can show the examiner the code.

---

## 1. The 30-Second Elevator Pitch

> *"Good morning/afternoon, Sir/Ma'am. My project is a **Modern Personal Finance and Budget Management System** built in **Java** with a sleek **FlatLaf Swing UI** and a **Dual-Engine Database Architecture**. It allows users to track income and expenses, set monthly category budgets with live alert indicators, view dynamic visual analytics, export reports to Excel, and provides a full administrative audit panel.*
> 
> *Architecturally, it follows the **Data Access Object (DAO) and Facade patterns**, uses **`BigDecimal`** for exact currency precision, protects against SQL injection using **`PreparedStatement`**, secures credentials with **Salted SHA-256 hashing**, and features a fail-safe database connection that synchronizes with **Cloud MySQL** while seamlessly falling back to local **SQLite** when offline."*

---

## 2. Java & Object-Oriented Programming (OOP) Questions

### Q1: Where did you use the four pillars of OOP?
1. **Encapsulation**:
   - **Where**: `model/Budget.java`, `model/Transaction.java`, `model/User.java`.
   - **How**: All fields (`amount`, `spentAmount`, `passwordHash`) are `private`. Access is only granted through getters and setters. More importantly, values like `getRemaining()` and `getStatus()` are **dynamically computed**, preventing inconsistent or tampered data states.
2. **Abstraction**:
   - **Where**: `dao/TransactionDAO.java`, `dao/BudgetDAO.java`, `dao/UserDAO.java`.
   - **How**: The UI components (`DashboardPanel`, `TransactionPanel`) only call high-level methods like `TransactionDAO.addTransaction(...)`. They know **nothing** about SQL queries, database connections, or table structures. The data layer hides internal database complexity.
3. **Polymorphism**:
   - **Where**: `ui/MainFrame.java`, `ui/DashboardPanel.java`.
   - **How**: Swing event handling uses the `ActionListener` interface. Different buttons implement `actionPerformed(ActionEvent e)` with different behaviors (Method Overriding / Interface Polymorphism). Also, method overloading is demonstrated in `CurrencyUtil.format(BigDecimal)` and `CurrencyUtil.format(double)`.
4. **Inheritance**:
   - **Where**: All UI components extend Swing base classes: `MainFrame extends JFrame`, `DashboardPanel extends JPanel`, `BudgetDialog extends JDialog`.

---

### Q2: Why did you use `BigDecimal` instead of `double` or `float` for currency?
- **Answer**: 
  - Standard floating-point types (`float` and `double`) use the **IEEE-754 binary floating-point standard**. Because binary fractions cannot accurately represent base-10 decimals (e.g., `0.1 + 0.2` in `double` results in `0.30000000000000004`), accumulated financial transactions develop round-off errors.
  - In real-world banking and fintech software, **`java.math.BigDecimal`** is mandatory because it provides exact, arbitrary-precision decimal arithmetic.
- **Where in code**: 
  - `src/util/CurrencyUtil.java`
  - `src/model/Transaction.java` (`BigDecimal amount`)
  - `src/model/Budget.java` (`BigDecimal amount`, `BigDecimal spentAmount`)

---

### Q3: What Software Design Patterns did you implement?
1. **DAO (Data Access Object) Pattern**:
   - `UserDAO`, `TransactionDAO`, `BudgetDAO`, `CategoryDAO`.
   - Separates persistence logic (SQL queries) from domain objects and GUI.
2. **Facade Pattern**:
   - `src/db/Database.java`.
   - Provides a clean, simplified unified gateway to all the specialized DAOs.
3. **Singleton Pattern**:
   - `src/dao/DBConnection.java`.
   - Manages a single shared `Connection` instance across the app lifecycle.

---

## 3. Database & System Architecture Questions

### Q4: Explain your Database Architecture. What happens when internet is down?
- **Answer**:
  - The project implements a **Dual-Engine Failover Architecture** in `src/dao/DBConnection.java`.
  - When `db.mode=auto` in `config.properties`, the app attempts to connect to **Cloud / Remote MySQL** with a 3-second timeout.
  - If MySQL is reachable, all user records and transactions sync across devices in real time.
  - If internet is unavailable or MySQL is offline, the connection manager **automatically and silently falls back to local SQLite** (`data/expense_manager.db`).
  - The application **never crashes** due to database or network issues, making it 100% reliable during college presentations.

---

### Q5: How is this application protected from SQL Injection?
- **Answer**:
  - We strictly use **`java.sql.PreparedStatement`** with parameterized placeholders (`?`) for every single query across all DAOs.
  - User inputs are never concatenated directly into SQL strings.
  - The database engine pre-compiles the SQL query structure first and treats user parameters strictly as literal data, making SQL injection mathematically impossible.
- **Where in code**:
  - Look at any method in `dao/TransactionDAO.java` or `dao/UserDAO.java`.

---

### Q6: How are passwords stored securely?
- **Answer**:
  - Passwords are never stored as plain text.
  - In `src/util/PasswordUtil.java`, when a user registers, we generate a cryptographically random **16-byte salt** and hash the password using **SHA-256** (`salt$hash`).
  - The salt ensures that identical passwords produce completely different hashes, protecting against **Rainbow Table dictionary attacks**.
  - On login, the entered password is salted and hashed again to verify against the stored hash.

---

### Q7: How is the Budget Status calculated? Why is it not stored in the database?
- **Answer**:
  - The budget status (`Within Budget`, `Warning [≥80%]`, `Budget Reached [100%]`, `Over Budget [>100%]`) is **dynamically computed on-the-fly** on every read.
  - In `src/model/Budget.java` (`getStatus()` method), the current spent amount is compared against the budget cap using `BigDecimal.compareTo()`.
  - **Why not store it?**: Storing calculated states in the database causes **data anomalies**. If a user added a transaction yesterday and deleted it today, a stored status would become stale. Calculating it on read ensures the status is always 100% accurate.

---

## 4. UI & Modern Technology Questions

### Q8: What library powers the modern Look and Feel?
- **Answer**:
  - **FlatLaf (Flat Look and Feel)** (`flatlaf-3.4.1.jar`).
  - It is the same open-source UI engine used by modern professional developer tools like JetBrains IntelliJ IDEA and Apache NetBeans.
  - It provides clean typography, rounded widgets, smooth anti-aliased rendering, and native **Dark Mode / Light Mode** switching at runtime.
- **Where in code**:
  - Initialized in `src/Main.java`.
  - Live toggled via the sidebar in `src/ui/MainFrame.java`.

---

### Q9: How is the Spending Bar Chart drawn?
- **Answer**:
  - We did not use heavy external charting libraries.
  - In `src/ui/DashboardPanel.java` (`CategoryChartPanel`), the chart is custom-drawn using core Java **`java.awt.Graphics2D`**.
  - It computes the relative percentage of each expense category against the highest spent category, draws rounded bar rectangles with anti-aliasing, and dynamically renders the category label and rupee amount.

---

## 5. Live Viva Demonstration Checklist (3 Minutes)

Follow these steps for a flawless demo in front of your examiner:

1. **Launch the Application**:
   - Double-click `run.bat` or `dist/ExpenseManager.jar`.
2. **Showcase Login & Role Authentication**:
   - Login with `admin` / `admin123`.
   - Point out the active user role in the sidebar: *"Here we have role-based access control. Admin accounts have access to the Admin Console."*
3. **Show Modern FlatLaf Dark/Light Mode**:
   - Click the **"🌙 Dark Mode"** button in the sidebar.
   - Point out: *"The interface supports instant runtime theme switching between Light and Dark mode."*
4. **Demonstrate Dashboard KPI Cards & Bar Chart**:
   - Point out the colored accent bars on the cards (Total Income, Expenses, Balance, Total Budget).
   - Point out the custom-drawn Category Spending Bar Chart.
5. **Add a Transaction**:
   - Navigate to **Transactions** → Click **"Add Transaction"**.
   - Add an Expense (e.g., Category: *Food*, Amount: *1500*, Payment: *UPI*, Description: *Team Lunch*).
   - Show how the table updates instantly and totals recalculate.
6. **Demonstrate Live Budget Warnings**:
   - Navigate to **Budgets** → Click **"Set Budget"**.
   - Set a Budget for *Food* of *1000*.
   - Point out that because spent is 1500 and budget is 1000, the badge dynamically changes to **Red ("Over Budget")**.
7. **Export to CSV**:
   - Navigate to **Reports** → Click **"Export to CSV"**.
   - Show the generated CSV file opening cleanly in Microsoft Excel.
8. **Admin Audit Console**:
   - Navigate to **Admin Console**.
   - Show that administrators can inspect all users, view system-wide turnover, and audit all transactions across the entire user base.

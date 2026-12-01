"""Builds the UCS553 mini-project report (Word) following the department template."""
from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK, WD_COLOR_INDEX
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Pt, Inches, RGBColor, Cm

ROOT = r"D:\ExpenseManager\report"
A = ROOT + r"\assets"
SH = A + r"\shots"
OUT = ROOT + r"\Expense_Tracker_Mini_Project_Report.docx"

TITLE = "Expense Tracker & Budget Manager"
GUIDE = "Dr. [Guide Name]"          # <-- replace with your instructor's name
GUIDE_DESIG = "Assistant Professor"
STUDENTS = [("1024170329", "Tanish Gupta"),
            ("1024170406", "Piyush Goyal"),
            ("1024170174", "Lavanya Gupta")]

BODY_FONT = "Times New Roman"
COVER_SANS = "Calibri"

doc = Document()

# ------------------------------------------------------------------ styles
st = doc.styles["Normal"]
st.font.name = BODY_FONT
st.font.size = Pt(12)
st.element.rPr.rFonts.set(qn("w:eastAsia"), BODY_FONT)
st.paragraph_format.space_after = Pt(6)
st.paragraph_format.line_spacing = 1.15

for name, size, before, after in (("Heading 1", 18, 0, 12), ("Heading 2", 14, 12, 6),
                                  ("Heading 3", 12, 8, 4)):
    h = doc.styles[name]
    h.font.name = BODY_FONT
    h.font.size = Pt(size)
    h.font.bold = True
    h.font.italic = False
    h.font.color.rgb = RGBColor(0, 0, 0)
    rpr = h.element.get_or_add_rPr()
    rf = rpr.find(qn("w:rFonts"))
    if rf is None:
        rf = OxmlElement("w:rFonts")
        rpr.append(rf)
    for k in ("w:ascii", "w:hAnsi", "w:eastAsia", "w:cs"):
        rf.set(qn(k), BODY_FONT)
    for k in ("w:asciiTheme", "w:hAnsiTheme", "w:eastAsiaTheme", "w:cstheme"):
        if rf.get(qn(k)) is not None:
            del rf.attrib[qn(k)]
    h.paragraph_format.space_before = Pt(before)
    h.paragraph_format.space_after = Pt(after)
    h.paragraph_format.keep_with_next = True

# ------------------------------------------------------------------ page setup
sec = doc.sections[0]
sec.page_width, sec.page_height = Cm(21.0), Cm(29.7)
for side in ("left_margin", "right_margin"):
    setattr(sec, side, Inches(1.0))
sec.top_margin = Inches(1.0)
sec.bottom_margin = Inches(0.9)


def page_border(section):
    sectPr = section._sectPr
    pb = OxmlElement("w:pgBorders")
    pb.set(qn("w:offsetFrom"), "page")
    for side in ("top", "left", "bottom", "right"):
        el = OxmlElement("w:" + side)
        el.set(qn("w:val"), "single")
        el.set(qn("w:sz"), "8")
        el.set(qn("w:space"), "24")
        el.set(qn("w:color"), "000000")
        pb.append(el)
    # pgBorders must come after pgMar / before cols etc.; insert after pgMar
    pgMar = sectPr.find(qn("w:pgMar"))
    pgMar.addnext(pb)


page_border(sec)
sec.different_first_page_header_footer = True


def add_field(paragraph, instr):
    r = paragraph.add_run()
    b = OxmlElement("w:fldChar"); b.set(qn("w:fldCharType"), "begin")
    i = OxmlElement("w:instrText"); i.set(qn("xml:space"), "preserve"); i.text = instr
    s = OxmlElement("w:fldChar"); s.set(qn("w:fldCharType"), "separate")
    t = OxmlElement("w:t"); t.text = "1"
    e = OxmlElement("w:fldChar"); e.set(qn("w:fldCharType"), "end")
    r._r.append(b); r._r.append(i); r._r.append(s); r._r.append(t); r._r.append(e)
    return r


fp = sec.footer.paragraphs[0]
fp.alignment = WD_ALIGN_PARAGRAPH.CENTER
add_field(fp, "PAGE")
for r in fp.runs:
    r.font.size = Pt(11)


# ------------------------------------------------------------------ helpers
def para(text="", size=None, bold=False, italic=False, align=None, font=None, after=None,
         before=None, color=None):
    p = doc.add_paragraph()
    if text:
        r = p.add_run(text)
        r.bold = bold
        r.italic = italic
        if size:
            r.font.size = Pt(size)
        if font:
            r.font.name = font
            r._element.rPr.rFonts.set(qn("w:eastAsia"), font)
        if color:
            r.font.color.rgb = color
    if align is not None:
        p.alignment = align
    if after is not None:
        p.paragraph_format.space_after = Pt(after)
    if before is not None:
        p.paragraph_format.space_before = Pt(before)
    return p


def body(text):
    """Justified body paragraph; **bold** segments supported."""
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    parts = text.split("**")
    for i, part in enumerate(parts):
        if part:
            r = p.add_run(part)
            r.bold = i % 2 == 1
    return p


def bullets(items, style="List Bullet"):
    for it in items:
        p = doc.add_paragraph(style=style)
        p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        p.paragraph_format.space_after = Pt(3)
        parts = it.split("**")
        for i, part in enumerate(parts):
            if part:
                r = p.add_run(part)
                r.bold = i % 2 == 1


def h1(text, new_page=True):
    if new_page:
        doc.add_paragraph().add_run().add_break(WD_BREAK.PAGE)
        # remove the empty paragraph spacing effect
        doc.paragraphs[-1].paragraph_format.space_after = Pt(0)
    return doc.add_heading(text, level=1)


def h2(text):
    return doc.add_heading(text, level=2)


def h3(text):
    return doc.add_heading(text, level=3)


fig_no = {}


def figure(path, caption, chapter, width=6.0):
    n = fig_no.get(chapter, 0) + 1
    fig_no[chapter] = n
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.keep_with_next = True
    p.paragraph_format.space_after = Pt(2)
    p.add_run().add_picture(path, width=Inches(width))
    c = para("Figure %d.%d: %s" % (chapter, n, caption), size=10.5, italic=True,
             align=WD_ALIGN_PARAGRAPH.CENTER, after=10)
    return c


tab_no = {}


def shade(cell, hex_fill):
    tcPr = cell._tc.get_or_add_tcPr()
    sh = OxmlElement("w:shd")
    sh.set(qn("w:val"), "clear")
    sh.set(qn("w:color"), "auto")
    sh.set(qn("w:fill"), hex_fill)
    tcPr.append(sh)


def table(header, rows, widths, chapter=None, caption=None, size=10.5):
    if caption:
        n = tab_no.get(chapter, 0) + 1
        tab_no[chapter] = n
        cp = para("Table %d.%d: %s" % (chapter, n, caption), size=10.5, bold=True,
                  align=WD_ALIGN_PARAGRAPH.CENTER, after=4)
        cp.paragraph_format.keep_with_next = True
    t = doc.add_table(rows=1, cols=len(header))
    t.style = "Table Grid"
    t.alignment = WD_TABLE_ALIGNMENT.CENTER
    for i, htxt in enumerate(header):
        c = t.rows[0].cells[i]
        c.text = ""
        r = c.paragraphs[0].add_run(htxt)
        r.bold = True
        r.font.size = Pt(size)
        shade(c, "D9E2F3")
    for row in rows:
        cells = t.add_row().cells
        for i, v in enumerate(row):
            cells[i].text = ""
            pr = cells[i].paragraphs[0]
            parts = str(v).split("**")
            for j, part in enumerate(parts):
                if part:
                    rr = pr.add_run(part)
                    rr.font.size = Pt(size)
                    rr.bold = j % 2 == 1
    for row in t.rows:
        for i, w in enumerate(widths):
            row.cells[i].width = Inches(w)
            for p in row.cells[i].paragraphs:
                p.paragraph_format.space_after = Pt(2)
                p.paragraph_format.line_spacing = 1.0
    # repeat header row
    trPr = t.rows[0]._tr.get_or_add_trPr()
    th = OxmlElement("w:tblHeader"); th.set(qn("w:val"), "true"); trPr.append(th)
    doc.add_paragraph().paragraph_format.space_after = Pt(2)
    return t


def code(text, caption=None):
    if caption:
        cp = para(caption, size=10.5, bold=True, after=3)
        cp.paragraph_format.keep_with_next = True
    t = doc.add_table(rows=1, cols=1)
    t.style = "Table Grid"
    t.alignment = WD_TABLE_ALIGNMENT.CENTER
    c = t.rows[0].cells[0]
    c.width = Inches(6.2)
    shade(c, "F2F2F2")
    c.text = ""
    lines = text.strip("\n").split("\n")
    p = c.paragraphs[0]
    p.paragraph_format.space_after = Pt(0)
    p.paragraph_format.line_spacing = 1.0
    for i, ln in enumerate(lines):
        r = p.add_run(ln)
        r.font.name = "Consolas"
        r._element.rPr.rFonts.set(qn("w:eastAsia"), "Consolas")
        r.font.size = Pt(8.5)
        if i < len(lines) - 1:
            r.add_break()
    # keep code block rows together
    trPr = t.rows[0]._tr.get_or_add_trPr()
    cs = OxmlElement("w:cantSplit"); cs.set(qn("w:val"), "true"); trPr.append(cs)
    doc.add_paragraph().paragraph_format.space_after = Pt(4)


# ================================================================== COVER PAGE
C = WD_ALIGN_PARAGRAPH.CENTER
para("UCS553: Enterprise Web Application", 22, True, align=C, font=BODY_FONT, after=0, before=6)
para("Mini Project Report", 22, True, align=C, font=BODY_FONT, after=14)
para(TITLE, 18, True, align=C, font=BODY_FONT, after=26)
para("Under the Guidance of", 12, align=C, font=COVER_SANS, after=18)
g = para(GUIDE, 12, True, align=C, font=COVER_SANS, after=0)
g.runs[0].font.highlight_color = WD_COLOR_INDEX.YELLOW
para(GUIDE_DESIG, 12, align=C, font=COVER_SANS, after=0)
para("Thapar Institute of Engineering & Technology", 12, align=C, font=COVER_SANS, after=30)
lp = doc.add_paragraph()
lp.alignment = C
lp.add_run().add_picture(A + r"\logo0.png", width=Inches(1.25))
lp.paragraph_format.space_after = Pt(36)
para("Submitted By :", 11.5, True, font=COVER_SANS, after=10)
for roll, name in STUDENTS:
    p = para("", font=COVER_SANS, after=0)
    p.paragraph_format.tab_stops.add_tab_stop(Inches(1.05))
    r = p.add_run(roll + "\t" + name)
    r.font.name = COVER_SANS
    r.font.size = Pt(11.5)
para("", after=30)
para("Computer Science & Engineering Department", 13, True, align=C, font=COVER_SANS, after=4)
para("Thapar Institute of Engineering & Technology, Patiala", 13, True, align=C, font=COVER_SANS, after=22)
para("In Partial Fulfilment of the Requirements for the Degree of", 11, align=C, font=COVER_SANS, after=0)
para("Bachelor of Engineering in Computer Engineering", 11, align=C, font=COVER_SANS, after=10)
para("at", 11, align=C, font=COVER_SANS, after=10)
para("Thapar Institute of Engineering & Technology, Patiala", 11, align=C, font=COVER_SANS, after=16)
para("November 2026", 11, True, align=C, font=COVER_SANS, after=0)

# ================================================================== ABSTRACT
h1("Abstract")
body("Managing personal money is a daily task for students and young professionals, yet most "
     "people still rely on memory, notebooks or scattered spreadsheets to know where their money "
     "went. This project, the **Expense Tracker & Budget Manager**, is a desktop application "
     "written in core Java that lets a user record every income and expense, organise the "
     "entries into categories, set a monthly spending limit for each expense category and "
     "immediately see how much of that limit has been used.")
body("The graphical user interface is built with **Java Swing** and the **FlatLaf** look-and-feel, "
     "giving a modern dashboard with summary cards, a custom-drawn category bar chart, colour-coded "
     "budget alerts and a light / dark theme switch. All data is stored in a relational database "
     "accessed through **JDBC**. The connection manager first tries a cloud or local **MySQL** "
     "server and automatically falls back to an embedded **SQLite** database file, so the "
     "application always works, even without a network or a database server.")
body("Security and correctness were treated as first-class requirements: every SQL statement uses "
     "a **PreparedStatement** (protecting against SQL injection), passwords are stored only as "
     "**salted SHA-256 hashes**, and money is handled with **BigDecimal** to avoid floating-point "
     "rounding errors. Budget status (Within Budget, Warning at 80 %, Budget Reached and Over "
     "Budget) is calculated whenever data is read, so it can never go out of date. The system "
     "supports two roles: regular users manage their own finances, while an administrator can view "
     "system-wide statistics, manage users and categories and audit all transactions. Reports can "
     "be exported to CSV files that open directly in Microsoft Excel.")
body("The code is organised into four packages (model, dao, db and ui) following the Data Access "
     "Object, Facade and Singleton design patterns. A self-written automated test suite of 18 test "
     "cases verifies authentication, transactions, budgets, reports and administration; all 18 "
     "tests pass on JDK 8.")
para("Keywords: Java, Swing, JDBC, SQLite, MySQL, Expense Tracking, Budget Management, DAO Pattern",
     11, italic=True, before=8)

# ================================================================== TOC
doc.add_paragraph().add_run().add_break(WD_BREAK.PAGE)
para("Table of Contents", 18, True, align=C, after=14)
tp = doc.add_paragraph()
r = tp.add_run()
b = OxmlElement("w:fldChar"); b.set(qn("w:fldCharType"), "begin")
i = OxmlElement("w:instrText"); i.set(qn("xml:space"), "preserve"); i.text = 'TOC \\o "1-2" \\h \\z \\u'
s = OxmlElement("w:fldChar"); s.set(qn("w:fldCharType"), "separate")
t = OxmlElement("w:t"); t.text = "Right-click and choose Update Field to build the table of contents."
e = OxmlElement("w:fldChar"); e.set(qn("w:fldCharType"), "end")
for el in (b, i, s, t, e):
    r._r.append(el)

# ================================================================== CHAPTER 1
h1("Chapter 1: Introduction")
h2("1.1 Introduction to the Project")
body("The Expense Tracker & Budget Manager is a Java desktop application that helps an individual "
     "manage personal finances. A user records each transaction with its amount, date, category, "
     "payment method (Cash, UPI, Debit Card, Credit Card or Net Banking) and a short description. "
     "The application keeps every transaction in a database and turns the raw entries into useful "
     "information: total income, total expenses and net balance for any month, spending per "
     "category, and a comparison of actual spending against the budget the user has set.")
body("The project was chosen as our first preference in the team proposal because it solves a "
     "real, everyday problem and, at the same time, exercises most of the topics of the Java "
     "course: object-oriented design, the Swing GUI toolkit, event handling, exception handling, "
     "the Collections Framework, JDBC database connectivity, file I/O (CSV export) and basic "
     "security practices. The application supports two kinds of accounts. A **User** manages "
     "only his or her own data, while an **Administrator** additionally has an Admin Console to "
     "monitor the whole system.")

h2("1.2 Problem Statement")
body("Students and young earners often do not know how much they spend in each area of their life "
     "until the month is over and the money is gone. Existing approaches have clear limitations:")
bullets([
    "**Manual records** (notebooks, notes apps) do not total, group or compare anything automatically.",
    "**Spreadsheets** need formulas to be written and maintained by the user and give no warning "
    "when a spending limit is close.",
    "**Banking and UPI apps** show the transactions of one account only; cash spending and "
    "multiple payment methods are not combined in one place.",
    "**Many online finance apps** require sharing personal data with a third-party server and an "
    "internet connection to work.",
])
body("The problem addressed by this project is therefore: to design and build a secure, easy-to-use "
     "desktop application that records all income and expenses in one place, organises them by "
     "category, lets the user set monthly category budgets, warns the user as soon as spending "
     "approaches or exceeds a budget, and produces clear summaries and exportable reports, while "
     "continuing to work offline.")

h2("1.3 Objectives of the Project")
bullets([
    "To provide secure **registration and login** with role-based access (User and Administrator) "
    "and passwords stored only as salted SHA-256 hashes.",
    "To allow users to **add, edit, delete and search** income and expense transactions with "
    "category, date, amount, payment method and description.",
    "To let users set a **monthly budget for every expense category** and automatically classify "
    "it as Within Budget, Warning (80 % or more used), Budget Reached or Over Budget.",
    "To present a **dashboard** with income, expense, balance and budget cards, a category-wise "
    "bar chart, budget alerts and the most recent transactions.",
    "To generate **monthly reports** (income vs expense, category breakdown with percentage share, "
    "budget vs actual) and **export** them to CSV for use in Excel.",
    "To give the administrator an **Admin Console** for system statistics, user role management, "
    "category management and auditing of all transactions.",
    "To store data reliably in a **relational database** through JDBC, with automatic fallback from "
    "MySQL to an embedded SQLite file so that the application always starts.",
    "To keep the code **modular and testable** using the DAO, Facade and Singleton patterns and an "
    "automated test suite.",
])

h2("1.4 Scope of the Project")
body("**In scope.** The application is a single-machine desktop program for personal finance "
     "management. It covers user accounts and roles, transaction management with filtering and "
     "keyword search, category management, monthly category budgets with live status, a "
     "visual dashboard, monthly reports, CSV export, a light / dark theme and an administrator "
     "console. Amounts are handled in Indian Rupees (₹) with two-decimal precision.")
body("**Out of scope.** Direct integration with bank accounts or UPI apps, automatic import of "
     "bank statements, multi-currency conversion, investment tracking, mobile and web clients, "
     "and e-mail or SMS notifications are not part of this version.")
body("**Future scope.** The layered design allows the project to be extended with recurring "
     "transactions, savings goals, pie and trend charts, PDF report generation, password reset, "
     "bank statement (CSV) import, and a web or Android front end that reuses the same database "
     "layer.")

# ================================================================== CHAPTER 2
h1("Chapter 2: System Design")
h2("2.1 System Architecture")
body("The application follows a **layered architecture**. Each layer talks only to the layer "
     "directly below it, which keeps the user interface independent of SQL and the database "
     "independent of the screens.")
figure(A + r"\architecture.png", "Layered architecture of the system", 2, 6.1)
bullets([
    "**Presentation layer (package ui):** Swing frames, panels and dialogs collect input and show "
    "results. They never contain SQL; they call static methods of the Database class.",
    "**Facade (package db):** the Database class is a single, simple entry point that forwards each "
    "request to the correct DAO and converts results into the form the screens need.",
    "**Data access layer (package dao):** UserDAO, CategoryDAO, TransactionDAO and BudgetDAO contain "
    "all SQL statements, written with PreparedStatement. DBConnection (a Singleton) owns the one "
    "shared JDBC Connection, creates the tables and seeds default data.",
    "**Storage:** a MySQL server (when configured and reachable) or the embedded SQLite file "
    "data/expense_manager.db as an automatic offline fallback.",
    "**Model and utility classes** (User, Transaction, Budget, Category; PasswordUtil, CurrencyUtil, "
    "CsvUtil) are shared by all layers.",
])

h2("2.2 Use Case Diagram")
body("Two actors interact with the system. The **User** can register, log in, manage transactions, "
     "search and filter them, set budgets, view the dashboard and reports, and export data. The "
     "**Administrator** is a specialised user: in addition to every user use case, the "
     "administrator can view the system overview, manage users and their roles, manage categories "
     "and audit the transactions of all users.")
figure(A + r"\usecase.png", "Use case diagram", 2, 5.6)

h2("2.3 Class Diagram")
body("The class diagram shows the four model classes, the Database facade, the four DAO classes, "
     "the DBConnection singleton and the utility classes. A User records many Transactions and sets "
     "many Budgets; every Transaction and Budget belongs to one Category. The spent amount of a "
     "Budget is computed from the user's expense Transactions of that month.")
figure(A + r"\classdiagram.png", "Class diagram", 2, 6.2)

h2("2.4 Activity Diagram")
body("The activity diagram below follows the most important flow of the application: a user logs "
     "in, adds an expense, the input is validated, the record is saved through a PreparedStatement, "
     "the month's spending for that category is recalculated and, if it has reached 80 % of the "
     "budget, a warning or over-budget alert is shown on the dashboard.")
figure(A + r"\activity.png", "Activity diagram for adding an expense", 2, 4.6)

h2("2.5 Database Design / ER Diagram")
body("The database contains four tables. Primary keys are auto-incremented integers, foreign keys "
     "link transactions and budgets to their user and category, and UNIQUE constraints prevent "
     "duplicate usernames, e-mail addresses, categories and budgets. Dates are stored as ISO text "
     "(YYYY-MM-DD) so that they sort and compare correctly in both SQLite and MySQL.")
figure(A + r"\er.png", "Entity relationship diagram", 2, 6.2)
table(["Table", "Purpose", "Key constraints"], [
    ["users", "Registered accounts and their role (USER / ADMIN)",
     "PK user_id; UNIQUE email, username"],
    ["categories", "Income and expense heads such as Food, Rent, Salary",
     "PK category_id; UNIQUE (name, type)"],
    ["transactions", "Every income or expense entry",
     "PK transaction_id; FK user_id (ON DELETE CASCADE), FK category_id"],
    ["budgets", "Monthly spending limit per user and expense category",
     "PK budget_id; FK user_id, category_id; UNIQUE (user_id, category_id, month, year)"],
], [1.2, 2.6, 2.4], 2, "Database tables")
body("Default data is seeded automatically on the first run: one administrator account and the "
     "categories Food, Transport, Shopping, Education, Entertainment, Bills, Healthcare, Rent and "
     "Other (expense) and Salary, Freelance and Other (income).")

h2("2.6 Module Description")
table(["Module", "Main classes", "Description"], [
    ["Authentication", "LoginFrame, UserDAO, PasswordUtil",
     "Registration with validation, login with salted SHA-256 verification, role detection and logout."],
    ["Dashboard", "DashboardPanel",
     "Monthly income, expense, balance and budget cards, custom-drawn category bar chart, budget "
     "alerts and the eight most recent transactions."],
    ["Transaction management", "TransactionPanel, TransactionDialog, TransactionDAO",
     "Add, edit and delete entries; filter by type, category and date range; keyword search; CSV export."],
    ["Budget management", "BudgetPanel, BudgetDialog, BudgetDAO, Budget",
     "Set a monthly limit per expense category; spent, remaining and status are calculated live."],
    ["Reports", "ReportPanel, CsvUtil",
     "Monthly totals, category breakdown with percentage share, budget vs actual and CSV export."],
    ["Administration", "AdminPanel, UserDAO, CategoryDAO",
     "System overview, promote / demote / delete users, add / delete categories, view all transactions."],
    ["Data access", "Database, DBConnection, DAOs",
     "JDBC connection with MySQL to SQLite failover, table creation, seeding and all SQL queries."],
], [1.4, 1.9, 2.9], 2, "Modules of the system")

# ================================================================== CHAPTER 3
h1("Chapter 3: Implementation")
h2("3.1 Technologies and Tools Used")
table(["Category", "Technology / Tool", "Use in the project"], [
    ["Language", "Java SE 8 (JDK 1.8)", "Core language for all source code"],
    ["GUI", "Java Swing (javax.swing, java.awt)", "Frames, panels, dialogs, tables and event handling"],
    ["Look and feel", "FlatLaf 3.4.1", "Modern flat UI with light and dark themes"],
    ["Database (primary)", "MySQL 8 + MySQL Connector/J 8.0.33", "Optional cloud / local relational database"],
    ["Database (fallback)", "SQLite + sqlite-jdbc 3.45.1", "Embedded, zero-configuration database file"],
    ["Database API", "JDBC (java.sql)", "Connection, PreparedStatement, ResultSet"],
    ["Logging binding", "SLF4J 2.0.9 (api + nop)", "Required by the SQLite driver"],
    ["Security", "java.security (SHA-256, SecureRandom)", "Salted password hashing"],
    ["Date / money", "java.time.LocalDate, java.math.BigDecimal", "Dates and exact currency arithmetic"],
    ["Build", "javac, jar and Windows batch scripts", "build.bat, run.bat, run-tests.bat, package.bat"],
    ["Testing", "Custom TestRunner (no framework)", "18 automated test cases on an in-memory database"],
], [1.45, 2.35, 2.4], 3, "Technologies and tools")

h2("3.2 Project Structure / Package Structure")
code("""
ExpenseManager/
|-- src/
|   |-- Main.java                 entry point: theme, database init, login window
|   |-- model/                    User, Transaction, Budget, Category
|   |-- db/Database.java          facade used by every screen
|   |-- dao/                      DBConnection, UserDAO, CategoryDAO,
|   |                             TransactionDAO, BudgetDAO
|   |-- util/                     PasswordUtil, CurrencyUtil, CsvUtil
|   `-- ui/                       LoginFrame, MainFrame, DashboardPanel,
|                                 TransactionPanel, BudgetPanel, ReportPanel,
|                                 AdminPanel, TransactionDialog, BudgetDialog, UIUtil
|-- test/TestRunner.java          18 automated tests
|-- lib/                          flatlaf, sqlite-jdbc, mysql-connector-j, slf4j jars
|-- data/expense_manager.db       SQLite database (created automatically)
|-- config.properties             db.mode = auto | sqlite | mysql and MySQL settings
|-- dist/ExpenseManager.jar       runnable JAR
`-- build.bat, run.bat, run-tests.bat, package.bat
""", "Directory layout")
body("The project contains 24 Java source files (about 5,400 lines of code) organised in four "
     "packages. Keeping SQL in the dao package and screens in the ui package means a change in one "
     "layer does not ripple into the other.")

h2("3.3 Description of Classes and Interfaces")
table(["Class", "Package", "Responsibility"], [
    ["Main", "(default)", "Sets up FlatLaf, initialises the database and opens LoginFrame on the Event Dispatch Thread."],
    ["User", "model", "Account data (id, name, email, username, phone, role); isAdmin()."],
    ["Transaction", "model", "One income or expense with BigDecimal amount and LocalDate date; isIncome(), isExpense()."],
    ["Budget", "model", "Monthly limit; computes getRemaining(), getUsedPercent() and getStatus()."],
    ["Category", "model", "Income or expense head; toString() returns the name for combo boxes."],
    ["Database", "db", "Facade with static methods for every operation the UI needs."],
    ["DBConnection", "dao", "Singleton JDBC connection, MySQL / SQLite selection, schema creation and seeding."],
    ["UserDAO", "dao", "authenticate(), register(), getAllUsers(), updateUserRole(), deleteUser()."],
    ["CategoryDAO", "dao", "getCategories(), addCategory(), deleteCategory()."],
    ["TransactionDAO", "dao", "CRUD, dynamic search, recent transactions, monthly totals and category breakdown."],
    ["BudgetDAO", "dao", "CRUD for budgets, spent-amount calculation and system overview statistics."],
    ["PasswordUtil", "util", "hash() with a 16-byte random salt and verify() for login."],
    ["CurrencyUtil", "util", "Formats BigDecimal as Indian Rupees (₹12,345.00) and parses user input."],
    ["CsvUtil", "util", "Writes rows to a CSV file, quoting values that contain commas or quotes."],
    ["LoginFrame", "ui", "Login and registration cards (CardLayout) with theme toggle."],
    ["MainFrame", "ui", "Main window: sidebar navigation, theme switch, logout; hosts all panels."],
    ["DashboardPanel", "ui", "Summary cards, CategoryChartPanel (Graphics2D bar chart), alerts, recent table."],
    ["TransactionPanel / TransactionDialog", "ui", "Transaction list with filters and the add / edit form."],
    ["BudgetPanel / BudgetDialog", "ui", "Budget table with coloured status and the add / edit form."],
    ["ReportPanel", "ui", "Monthly report tables and CSV export."],
    ["AdminPanel", "ui", "Tabbed Admin Console: Overview, Users, Categories, All Transactions."],
    ["UIUtil", "ui", "Shared colours, fonts, styled buttons and tables, dialogs and friendly error messages."],
], [1.85, 0.75, 3.6], 3, "Description of classes", size=10)
body("**Interfaces used.** The project implements standard Java interfaces rather than declaring "
     "its own: ActionListener (button and menu events, implemented through anonymous inner "
     "classes), Runnable (code passed to SwingUtilities.invokeLater), TableCellRenderer (through "
     "DefaultTableCellRenderer for the coloured Type, Amount and Status columns) and AutoCloseable "
     "(JDBC objects released by try-with-resources). Inheritance is used throughout the UI: "
     "MainFrame extends JFrame, the panels extend JPanel and the dialogs extend JDialog.")

h2("3.4 Implementation of Major Modules")
h3("3.4.1 Authentication and Roles")
body("During registration UserDAO validates the input, hashes the password with PasswordUtil and "
     "inserts the user with the role USER. Login fetches the stored salt$hash string for the "
     "username, re-hashes the entered password with the same salt and compares the result. The "
     "returned User object travels to MainFrame, which shows the Admin Console button only when "
     "user.isAdmin() is true. Administrators cannot change their own role or delete their own account.")
h3("3.4.2 Transaction Management")
body("TransactionDialog collects the type, category (the list reloads when the type changes), amount, "
     "date, payment method and description. TransactionDAO stores the amount as DECIMAL(12,2) after "
     "rounding with BigDecimal.setScale(2, HALF_UP). The search screen builds its WHERE clause "
     "dynamically: only the filters the user filled in are added, but every value is still bound "
     "through a ? placeholder.")
h3("3.4.3 Budget Management")
body("A budget is unique for a user, category, month and year. When budgets are read, BudgetDAO "
     "runs a SUM query over the user's expense transactions of that category and month and stores "
     "the result in the Budget object. Budget.getStatus() then compares spent and limit with "
     "BigDecimal.compareTo(): above the limit is Over Budget, equal is Budget Reached, at least 80 % "
     "is Warning and anything lower is Within Budget.")
h3("3.4.4 Dashboard and Reports")
body("DashboardPanel and ReportPanel call Database.getMonthlyTotals(), getCategoryTotals() and "
     "getBudgets() for the selected month. The category chart is drawn by an inner class "
     "CategoryChartPanel that overrides paintComponent() and uses Graphics2D with anti-aliasing to "
     "draw rounded bars scaled to the largest category. ReportPanel also computes each category's "
     "percentage share of total spending and can export everything on screen to CSV.")
h3("3.4.5 Administration")
body("AdminPanel uses a JTabbedPane with four tabs. The overview shows the number of users and "
     "transactions and the total income and expense recorded in the system. The Users tab can "
     "promote a user to ADMIN, demote to USER or delete the account (ON DELETE CASCADE removes the "
     "user's transactions and budgets). The Categories tab adds or removes categories, and the last "
     "tab lists every transaction of every user for auditing.")
h3("3.4.6 Database Failover")
body("When the application starts, DBConnection reads config.properties. In auto mode it tries to "
     "connect to MySQL with a three-second login timeout; if the server cannot be reached it logs "
     "the reason and opens the SQLite file instead. The same CREATE TABLE statements are generated "
     "for both engines, with the correct auto-increment and text types for each.")

h2("3.5 Exception Handling")
body("Errors are handled at the right level so that the user always sees a clear message and never a "
     "stack trace:")
bullets([
    "**Validation errors** are raised as IllegalArgumentException with a readable message, for "
    "example \"Amount must be greater than zero.\" or \"Password must be at least 4 characters.\"",
    "**Database errors** (SQLException) are declared with throws in the DAO and facade methods. "
    "Constraint violations are translated into friendly messages, e.g. a UNIQUE violation on "
    "username becomes \"Username 'tanish' is already taken.\"",
    "**Input format errors** are caught in the dialogs: NumberFormatException for the amount and "
    "DateTimeParseException for dates not in YYYY-MM-DD format.",
    "**UI boundary:** every action listener wraps its work in try / catch and shows the message "
    "through UIUtil.error(), using UIUtil.friendlyMessage() to convert technical text.",
    "**Resource safety:** Connection statements and ResultSets are opened in try-with-resources "
    "blocks so they are closed even when an exception occurs.",
    "**Failover:** an exception while connecting to MySQL is caught and the application falls back "
    "to SQLite instead of terminating; only db.mode = mysql makes it a fatal error.",
])
code("""
private void save() {
    try {
        double amount = Double.parseDouble(amountField.getText().trim());
        LocalDate date = LocalDate.parse(dateField.getText().trim());
        ...
        Database.addTransaction(user.getUserId(), category.getCategoryId(),
                amount, date, type, description, payment);
        saved = true;
        dispose();
    } catch (NumberFormatException e) {
        UIUtil.error(this, "Amount must be a valid number (e.g. 150.00).");
    } catch (java.time.format.DateTimeParseException e) {
        UIUtil.error(this, "Date must be YYYY-MM-DD (e.g. 2026-10-21).");
    } catch (Exception e) {
        UIUtil.error(this, UIUtil.friendlyMessage(e));
    }
}
""", "Listing 3.1: Exception handling in TransactionDialog.save()")

h2("3.6 Collection Framework Usage")
table(["Collection", "Where it is used", "Why"], [
    ["List<Transaction> / ArrayList", "TransactionDAO.searchTransactions(), getRecentTransactions(); TransactionPanel",
     "Ordered result rows that are shown in a JTable and exported"],
    ["List<Budget>, List<User>, List<Category>", "BudgetDAO, UserDAO, CategoryDAO, panels",
     "Return query results to the UI in display order"],
    ["List<Object>", "TransactionDAO.searchTransactions()",
     "Collects the parameter values of the dynamically built query before binding them"],
    ["Map<String, BigDecimal> / LinkedHashMap", "TransactionDAO.getCategoryBreakdown()",
     "Category name to total; LinkedHashMap keeps the highest-spend-first order of the SQL result"],
    ["Map<String, Object> / HashMap", "BudgetDAO.getSystemOverview()",
     "Named statistics (userCount, transactionCount, totalIncome, ...) for the Admin Console"],
    ["List<String[]>", "CsvUtil.export(), TransactionPanel, ReportPanel",
     "Rows of the CSV file; the first row is the header"],
    ["Properties", "DBConnection.loadProperties()", "Reads key = value settings from config.properties"],
], [1.75, 2.35, 2.1], 3, "Collections used in the project", size=10)
code("""
Map<String, BigDecimal> map = new LinkedHashMap<>();
try (PreparedStatement stmt = conn.prepareStatement(sql)) {
    stmt.setInt(1, userId);
    stmt.setString(2, type);
    stmt.setString(3, from);
    stmt.setString(4, to);
    try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
            map.put(rs.getString("name"),
                    rs.getBigDecimal("total").setScale(2, RoundingMode.HALF_UP));
        }
    }
}
return map;
""", "Listing 3.2: LinkedHashMap in TransactionDAO.getCategoryBreakdown()")

h2("3.7 Database Connectivity")
body("Database access uses the standard JDBC API. The steps followed are:")
bullets([
    "**Load configuration** from config.properties (db.mode, MySQL URL, user and password, SQLite URL).",
    "**Open the connection** with DriverManager.getConnection(); the JDBC 4 drivers in lib/ register "
    "themselves automatically. For SQLite, PRAGMA foreign_keys = ON is executed so that foreign "
    "keys are enforced.",
    "**Create the schema** with CREATE TABLE IF NOT EXISTS and seed the admin account and default categories.",
    "**Execute queries** with PreparedStatement and ? placeholders; INSERT statements use "
    "Statement.RETURN_GENERATED_KEYS to read the new primary key.",
    "**Read results** through ResultSet and map each row to a model object (mapRow()).",
    "**Release resources** with try-with-resources; the shared Connection is closed on exit.",
], style="List Number")
code("""
if (("auto".equals(mode) || "mysql".equals(mode)) && !mysqlUrl.isEmpty()) {
    try {
        DriverManager.setLoginTimeout(3);   // do not hang if the server is down
        connection = DriverManager.getConnection(mysqlUrl, mysqlUser, mysqlPassword);
        activeEngine = EngineType.MYSQL;
        connected = true;
    } catch (Exception ex) {
        if ("mysql".equals(mode)) {
            throw new SQLException("Failed to connect to required MySQL server: "
                    + ex.getMessage(), ex);
        }
    }
}
if (!connected) {                           // embedded SQLite fallback
    new File("data").mkdirs();
    connection = DriverManager.getConnection(sqliteUrl);
    activeEngine = EngineType.SQLITE;
    try (Statement stmt = connection.createStatement()) {
        stmt.execute("PRAGMA foreign_keys = ON");
    }
}
createTables();
seedData();
""", "Listing 3.3: Connection with MySQL to SQLite failover (DBConnection.init())")

h2("3.8 Important Code Snippets")
code("""
public static String hash(String password) {
    byte[] salt = new byte[SALT_LENGTH];               // 16 random bytes
    new SecureRandom().nextBytes(salt);
    return toHex(salt) + "$" + toHex(sha256(salt, password));
}

private static byte[] sha256(byte[] salt, String password) {
    MessageDigest digest = MessageDigest.getInstance("SHA-256");
    digest.update(salt);
    return digest.digest(password.getBytes(StandardCharsets.UTF_8));
}
""", "Listing 3.4: Salted SHA-256 password hashing (PasswordUtil, simplified)")
code("""
public String getStatus() {
    BigDecimal amt = getAmount();
    BigDecimal spent = getSpentAmount();
    if (spent.compareTo(amt) > 0) {
        return STATUS_OVER;                              // "Over Budget"
    }
    if (spent.compareTo(amt) == 0 && amt.compareTo(BigDecimal.ZERO) > 0) {
        return STATUS_REACHED;                           // "Budget Reached"
    }
    BigDecimal warningThreshold = amt.multiply(WARNING_THRESHOLD)   // 0.80
                                     .setScale(2, RoundingMode.HALF_UP);
    if (spent.compareTo(warningThreshold) >= 0 && amt.compareTo(BigDecimal.ZERO) > 0) {
        return STATUS_WARNING;                           // "Warning"
    }
    return STATUS_WITHIN;                                // "Within Budget"
}
""", "Listing 3.5: Budget status calculation (Budget.getStatus())")
code("""
StringBuilder sql = new StringBuilder(
        "SELECT t.*, c.name AS category_name FROM transactions t "
      + "JOIN categories c ON t.category_id = c.category_id WHERE 1=1 ");
List<Object> params = new ArrayList<>();
if (userId != null && userId > 0) { sql.append("AND t.user_id = ? ");     params.add(userId); }
if (type != null && !"ALL".equalsIgnoreCase(type)) {
                                    sql.append("AND t.type = ? ");        params.add(type); }
if (categoryId > 0)               { sql.append("AND t.category_id = ? "); params.add(categoryId); }
if (fromDate != null)             { sql.append("AND t.date >= ? ");       params.add(fromDate.toString()); }
if (toDate != null)               { sql.append("AND t.date <= ? ");       params.add(toDate.toString()); }
if (keyword != null && !keyword.trim().isEmpty()) {
    sql.append("AND (LOWER(t.description) LIKE ? OR LOWER(c.name) LIKE ?) ");
    String pat = "%" + keyword.trim().toLowerCase() + "%";
    params.add(pat); params.add(pat);
}
sql.append("ORDER BY t.date DESC, t.transaction_id DESC");
try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
    for (int i = 0; i < params.size(); i++) stmt.setObject(i + 1, params.get(i));
    ...
}
""", "Listing 3.6: Dynamic yet injection-safe search (TransactionDAO.searchTransactions())")
code("""
public static void main(String[] args) {
    try {
        com.formdev.flatlaf.FlatDarkLaf.setup();          // modern look and feel
        ui.UIUtil.setDarkTheme(true);
    } catch (Throwable t) {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    }
    Database.init();                                       // connect + create tables
    SwingUtilities.invokeLater(new Runnable() {            // start UI on the EDT
        @Override
        public void run() {
            new LoginFrame().setVisible(true);
        }
    });
}
""", "Listing 3.7: Application entry point (Main.java, simplified)")

# ================================================================== CHAPTER 4
h1("Chapter 4: Results and Screenshots")
body("The screenshots in this chapter were captured from the running application (light theme) "
     "using a demonstration data set for November 2026: a salary of ₹45,000 and freelance income of "
     "₹12,000, twelve expenses across eight categories, and five budgets chosen so that every budget "
     "status appears.")
h2("4.1 Main Application Screen")
body("The application opens with the sign-in screen. New users can switch to the registration card "
     "through the \"Create an account\" link.")
figure(SH + r"\01_login.png", "Sign-in screen", 4, 3.1)
figure(SH + r"\02_register.png", "Registration screen", 4, 3.1)
body("After a successful login the main window opens on the Dashboard. The sidebar shows the logged-in "
     "user, the role and the active database engine, followed by the navigation menu, the theme "
     "switch and the Sign Out button.")
figure(SH + r"\03_dashboard.png", "Dashboard with summary cards, category chart, budget alerts and recent transactions", 4)

h2("4.2 Functional Screenshots")
figure(SH + r"\04_transactions.png", "Transactions screen listing all entries with filters", 4)
figure(SH + r"\05_search.png", "Filtering: Food expenses between 2026-11-01 and 2026-11-30", 4)
figure(SH + r"\06_budgets.png", "Monthly budgets showing all four status values", 4)
figure(SH + r"\07_reports.png", "Monthly report: summary, spending by category and budget vs actual", 4)
body("When an administrator signs in, an extra ADMINISTRATION section with the Admin Console appears "
     "in the sidebar.")
figure(SH + r"\11_admin_overview.png", "Admin Console - system overview", 4)
figure(SH + r"\12_admin_users.png", "Admin Console - user management", 4)
figure(SH + r"\13_admin_categories.png", "Admin Console - category management", 4)
figure(SH + r"\14_admin_transactions.png", "Admin Console - audit of all transactions", 4)

h2("4.3 Input and Output Demonstrations")
h3("4.3.1 Adding a Transaction")
body("Input: an expense of ₹750.00 in the Food category, dated 2026-11-19, paid by UPI with the "
     "description \"Lunch with friends\".")
figure(SH + r"\08_add_transaction.png", "Add Transaction dialog (input)", 4, 3.3)
body("Output: the new row appears at the top of the Transactions table, the Food total on the "
     "dashboard rises from ₹5,200.00 to ₹5,950.00 and, because this is more than 80 % of the "
     "₹6,000.00 Food budget, the Food budget remains in the Warning state.")
h3("4.3.2 Setting a Budget")
figure(SH + r"\10_add_budget.png", "Set Monthly Budget dialog (input)", 4, 3.3)
table(["Category", "Budget limit (input)", "Spent (computed)", "Remaining", "Status (output)"], [
    ["Entertainment", "₹2,000.00", "₹650.00", "₹1,350.00", "Within Budget"],
    ["Transport", "₹2,500.00", "₹900.00", "₹1,600.00", "Within Budget"],
    ["Food", "₹6,000.00", "₹5,200.00", "₹800.00", "Warning (86.7 % used)"],
    ["Rent", "₹12,000.00", "₹12,000.00", "₹0.00", "Budget Reached"],
    ["Shopping", "₹3,000.00", "₹4,100.00", "-₹1,100.00", "Over Budget"],
], [1.2, 1.35, 1.2, 1.1, 1.4], 4, "Budget status output for November 2026")
h3("4.3.3 Exporting to CSV")
body("Output of Export CSV on the filtered Transactions screen (Figure 4.5). The file opens "
     "directly in Microsoft Excel:")
code("""
ID,Date,Category,Type,Amount,Payment Method,Description
6,2026-11-15,Food,EXPENSE,1200.00,UPI,Team dinner
5,2026-11-08,Food,EXPENSE,2150.00,Debit Card,Groceries and snacks
4,2026-11-03,Food,EXPENSE,1850.00,UPI,Mess bill
""", "transactions.csv")
h3("4.3.4 Automated Test Results")
body("Output of run-tests.bat, which runs the 18 test cases against a temporary in-memory database:")
code("""
Simple Expense Manager - Test Suite
===================================
  PASS  Password hashing stores no plain text
  PASS  Register a new user
  PASS  Duplicate username is rejected
  PASS  Login works with correct password
  PASS  Login fails with wrong password
  PASS  Admin account was seeded
  PASS  Default categories were seeded
  PASS  Add income and expense, check monthly totals
  PASS  Negative amount is rejected
  PASS  Search filters by type and keyword
  PASS  Create budget and calculate Over Budget status
  PASS  Duplicate budget for same month is rejected
  PASS  Budget status Within / Warning / Reached
  PASS  Category totals are grouped correctly
  PASS  Delete transaction updates totals
  PASS  Admin can see all users; user count is correct
  PASS  BigDecimal precision prevents floating point drift
  PASS  Dual-mode DB connection provides engine information

18 passed, 0 failed, 18 total
""", "Test suite output")

h2("4.4 Error Handling Demonstrations")
body("Invalid input does not crash the application or corrupt data; the user is shown a clear "
     "message and can correct the entry. The messages below are produced by the application itself.")
figure(SH + r"\09_invalid_input.png", "Invalid input: negative amount and wrong date format", 4, 3.3)
table(["Situation", "Message shown"], [
    ["Wrong username or password", "Invalid username or password."],
    ["Registering a username that already exists", "Username 'tanish' is already taken."],
    ["Amount of zero or less", "Amount must be greater than zero."],
    ["Date not in YYYY-MM-DD format", "Date must be YYYY-MM-DD (e.g. 2026-10-21)."],
    ["Second budget for the same category and month", "A budget for this category and month already exists."],
    ["Administrator deleting or demoting own account", "You cannot delete your own account. / You cannot change your own role."],
], [2.9, 3.3], 4, "Error handling cases")
figure(SH + r"\15_err_login.png", "Error: invalid login", 4, 2.9)
figure(SH + r"\16_err_duplicate.png", "Error: duplicate username", 4, 2.9)
figure(SH + r"\17_err_amount.png", "Error: invalid amount", 4, 2.9)
figure(SH + r"\18_err_date.png", "Error: invalid date format", 4, 3.4)
figure(SH + r"\19_err_budget.png", "Error: duplicate budget", 4, 3.7)

# ================================================================== REFERENCES
h1("References")
refs = [
    "H. Schildt, Java: The Complete Reference, 11th ed. New York, NY, USA: McGraw-Hill Education, 2018.",
    "C. S. Horstmann, Core Java, Volume I: Fundamentals, 11th ed. Boston, MA, USA: Pearson, 2018.",
    "K. Sierra and B. Bates, Head First Java, 2nd ed. Sebastopol, CA, USA: O'Reilly Media, 2005.",
    "Oracle, \"Java Platform, Standard Edition 8 API Specification.\" [Online]. Available: "
    "https://docs.oracle.com/javase/8/docs/api/",
    "Oracle, \"The Java Tutorials: Creating a GUI With Swing.\" [Online]. Available: "
    "https://docs.oracle.com/javase/tutorial/uiswing/",
    "Oracle, \"The Java Tutorials: JDBC Database Access.\" [Online]. Available: "
    "https://docs.oracle.com/javase/tutorial/jdbc/",
    "Oracle, \"The Java Tutorials: Collections.\" [Online]. Available: "
    "https://docs.oracle.com/javase/tutorial/collections/",
    "SQLite Consortium, \"SQLite Documentation.\" [Online]. Available: https://www.sqlite.org/docs.html",
    "Xerial, \"SQLite JDBC Driver.\" [Online]. Available: https://github.com/xerial/sqlite-jdbc",
    "Oracle, \"MySQL Connector/J 8.0 Developer Guide.\" [Online]. Available: "
    "https://dev.mysql.com/doc/connector-j/8.0/en/",
    "FormDev Software, \"FlatLaf - Flat Look and Feel.\" [Online]. Available: https://www.formdev.com/flatlaf/",
    "OWASP Foundation, \"SQL Injection Prevention Cheat Sheet.\" [Online]. Available: "
    "https://cheatsheetseries.owasp.org/cheatsheets/SQL_Injection_Prevention_Cheat_Sheet.html",
    "National Institute of Standards and Technology, \"Secure Hash Standard (SHS),\" FIPS PUB 180-4, 2015.",
    "E. Gamma, R. Helm, R. Johnson and J. Vlissides, Design Patterns: Elements of Reusable "
    "Object-Oriented Software. Reading, MA, USA: Addison-Wesley, 1994.",
]
for k, ref in enumerate(refs, 1):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.left_indent = Inches(0.45)
    p.paragraph_format.first_line_indent = Inches(-0.45)
    p.add_run("[%d]\t%s" % (k, ref))

doc.save(OUT)
print("saved", OUT)

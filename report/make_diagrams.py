"""Draws the report's architecture, UML and ER diagrams as PNG files (Pillow only)."""
import math
from PIL import Image, ImageDraw, ImageFont

OUT = r"D:\ExpenseManager\report\assets"
F = r"C:\Windows\Fonts"
S = 2  # supersampling factor


def font(size, bold=False, mono=False):
    name = "consola.ttf" if mono else ("arialbd.ttf" if bold else "arial.ttf")
    if mono and bold:
        name = "consolab.ttf"
    return ImageFont.truetype(F + "\\" + name, size * S)


INK = (30, 30, 30)
BLUE = (219, 234, 254)
BLUE_D = (37, 99, 235)
GREEN = (220, 252, 231)
AMBER = (254, 243, 199)
ROSE = (255, 228, 230)
GREY = (243, 244, 246)
PURPLE = (237, 233, 254)


class Canvas:
    def __init__(self, w, h):
        self.img = Image.new("RGB", (w * S, h * S), "white")
        self.d = ImageDraw.Draw(self.img)

    def save(self, name):
        w, h = self.img.size
        self.img.resize((w // S, h // S), Image.LANCZOS).save(OUT + "\\" + name)

    def text(self, x, y, s, size=13, bold=False, anchor="mm", fill=INK, mono=False):
        self.d.text((x * S, y * S), s, font=font(size, bold, mono), anchor=anchor, fill=fill)

    def box(self, x, y, w, h, fill=GREY, outline=INK, radius=8, width=2):
        self.d.rounded_rectangle([x * S, y * S, (x + w) * S, (y + h) * S], radius * S,
                                 fill=fill, outline=outline, width=width * S)

    def rect(self, x, y, w, h, fill="white", outline=INK, width=2):
        self.d.rectangle([x * S, y * S, (x + w) * S, (y + h) * S], fill=fill,
                         outline=outline, width=width * S)

    def line(self, pts, width=2, fill=INK, dash=False):
        pts = [(p[0] * S, p[1] * S) for p in pts]
        if not dash:
            self.d.line(pts, fill=fill, width=width * S)
            return
        for (x1, y1), (x2, y2) in zip(pts, pts[1:]):
            L = math.hypot(x2 - x1, y2 - y1)
            n = max(1, int(L / (8 * S)))
            for i in range(0, n, 2):
                a, b = i / n, min(1, (i + 1) / n)
                self.d.line([(x1 + (x2 - x1) * a, y1 + (y2 - y1) * a),
                             (x1 + (x2 - x1) * b, y1 + (y2 - y1) * b)], fill=fill, width=width * S)

    def arrow(self, pts, width=2, fill=INK, dash=False, head="filled"):
        self.line(pts, width, fill, dash)
        (x1, y1), (x2, y2) = pts[-2], pts[-1]
        ang = math.atan2(y2 - y1, x2 - x1)
        L = 12
        p1 = (x2 - L * math.cos(ang - 0.4), y2 - L * math.sin(ang - 0.4))
        p2 = (x2 - L * math.cos(ang + 0.4), y2 - L * math.sin(ang + 0.4))
        tri = [(x2 * S, y2 * S), (p1[0] * S, p1[1] * S), (p2[0] * S, p2[1] * S)]
        if head == "filled":
            self.d.polygon(tri, fill=fill)
        elif head == "hollow":
            self.d.polygon(tri, fill="white", outline=fill, width=width * S)
        else:  # open
            self.d.line([tri[1], tri[0], tri[2]], fill=fill, width=width * S)

    def ellipse(self, cx, cy, w, h, fill=BLUE):
        self.d.ellipse([(cx - w / 2) * S, (cy - h / 2) * S, (cx + w / 2) * S, (cy + h / 2) * S],
                       fill=fill, outline=INK, width=2 * S)

    def diamond(self, cx, cy, w, h, fill=AMBER):
        self.d.polygon([(cx * S, (cy - h / 2) * S), ((cx + w / 2) * S, cy * S),
                        (cx * S, (cy + h / 2) * S), ((cx - w / 2) * S, cy * S)],
                       fill=fill, outline=INK, width=2 * S)

    def dot(self, cx, cy, r, ring=False):
        if ring:
            self.d.ellipse([(cx - r - 5) * S, (cy - r - 5) * S, (cx + r + 5) * S, (cy + r + 5) * S],
                           outline=INK, width=2 * S)
        self.d.ellipse([(cx - r) * S, (cy - r) * S, (cx + r) * S, (cy + r) * S], fill=INK)

    def actor(self, cx, cy, label):
        self.d.ellipse([(cx - 12) * S, (cy - 50) * S, (cx + 12) * S, (cy - 26) * S], outline=INK, width=2 * S)
        self.line([(cx, cy - 26), (cx, cy + 10)])
        self.line([(cx - 22, cy - 14), (cx + 22, cy - 14)])
        self.line([(cx - 18, cy + 40), (cx, cy + 10), (cx + 18, cy + 40)])
        self.text(cx, cy + 56, label, 14, True)


# ---------------------------------------------------------------- architecture
def architecture():
    c = Canvas(900, 640)
    c.text(450, 24, "Layered Architecture of the Expense Tracker & Budget Manager", 16, True)

    def layer(y, h, title, fill, items):
        c.box(40, y, 820, h, fill=fill)
        c.text(60, y + 18, title, 14, True, anchor="lm")
        n = len(items)
        bw = (780 - (n - 1) * 12) / n
        for i, it in enumerate(items):
            x = 60 + i * (bw + 12)
            c.box(x, y + 34, bw, h - 46, fill="white", radius=6)
            lines = it.split("\n")
            for j, ln in enumerate(lines):
                c.text(x + bw / 2, y + 34 + (h - 46) / 2 + (j - (len(lines) - 1) / 2) * 16, ln, 12,
                       j == 0)

    layer(50, 110, "Presentation Layer  (package ui  -  Java Swing + FlatLaf)", BLUE,
          ["LoginFrame\nlogin / register", "MainFrame\nsidebar navigation",
           "Dashboard / Transaction\nBudget / Report Panels", "AdminPanel\nadmin console",
           "Transaction & Budget\nDialogs, UIUtil"])
    layer(200, 90, "Facade  (package db)", PURPLE,
          ["Database  -  one static entry point used by every screen"])
    layer(330, 100, "Data Access Layer  (package dao  -  JDBC PreparedStatement)", GREEN,
          ["UserDAO", "CategoryDAO", "TransactionDAO", "BudgetDAO", "DBConnection\n(Singleton)"])
    c.box(40, 470, 395, 100, fill=AMBER)
    c.text(237, 492, "Cloud / Remote MySQL", 14, True)
    c.text(237, 520, "used when db.mode = auto / mysql", 12)
    c.text(237, 542, "and the server is reachable", 12)
    c.box(465, 470, 395, 100, fill=AMBER)
    c.text(662, 492, "Embedded SQLite", 14, True)
    c.text(662, 520, "data/expense_manager.db", 12, mono=True)
    c.text(662, 542, "automatic offline fallback", 12)

    for x in (250, 450, 650):
        c.arrow([(x, 160), (x, 200)])
        c.arrow([(x, 290), (x, 330)])
    c.arrow([(780, 430), (237, 470)], dash=True)
    c.arrow([(790, 430), (662, 470)])
    c.text(450, 605, "Shared by all layers:  model (User, Transaction, Budget, Category)   |   util (PasswordUtil, CurrencyUtil, CsvUtil)", 12)
    c.save("architecture.png")


# ---------------------------------------------------------------- use case
def use_case():
    c = Canvas(900, 800)
    c.text(450, 24, "Use Case Diagram", 16, True)
    c.rect(220, 50, 460, 690, fill=(250, 250, 252))
    c.text(450, 70, "Expense Tracker & Budget Manager", 14, True)
    user_cases = ["Register Account", "Login / Logout", "Add / Edit / Delete Transaction",
                  "Search & Filter Transactions", "Set Monthly Category Budget",
                  "View Dashboard & Budget Alerts", "Generate Monthly Reports", "Export Data to CSV"]
    admin_cases = ["View System Overview", "Manage Users & Roles", "Manage Categories",
                   "Audit All Transactions"]
    ys = []
    for i, u in enumerate(user_cases):
        y = 110 + i * 52
        c.ellipse(450, y, 300, 40, fill=BLUE)
        c.text(450, y, u, 12)
        ys.append(y)
    ays = []
    for i, u in enumerate(admin_cases):
        y = 540 + i * 52
        c.ellipse(450, y, 300, 40, fill=ROSE)
        c.text(450, y, u, 12)
        ays.append(y)
    c.actor(100, 280, "User")
    c.actor(800, 560, "Administrator")
    for y in ys:
        c.line([(125, 270), (300, y)], width=1)
    for y in ays:
        c.line([(775, 550), (600, y)], width=1)
    # admin is also a user (inherits user use cases)
    # generalization admin -> user
    c.arrow([(800, 630), (800, 760), (100, 760), (100, 345)], head="hollow")
    c.text(450, 776, "Administrator inherits every User use case (generalization)", 11)
    c.save("usecase.png")


# ---------------------------------------------------------------- class diagram
def class_box(c, x, y, w, name, fields, methods, fill, stereo=None):
    lh = 17
    head = 30 + (16 if stereo else 0)
    h = head + lh * len(fields) + 10 + lh * len(methods) + 10
    c.rect(x, y, w, h, fill="white")
    c.rect(x, y, w, head, fill=fill)
    if stereo:
        c.text(x + w / 2, y + 14, stereo, 11)
        c.text(x + w / 2, y + 32, name, 13, True)
    else:
        c.text(x + w / 2, y + head / 2, name, 13, True)
    yy = y + head + 6
    for f in fields:
        c.text(x + 8, yy + lh / 2, f, 11, anchor="lm", mono=True)
        yy += lh
    c.line([(x, yy + 4), (x + w, yy + 4)], width=1)
    yy += 10
    for m in methods:
        c.text(x + 8, yy + lh / 2, m, 11, anchor="lm", mono=True)
        yy += lh
    return (x, y, w, h)


def class_diagram():
    c = Canvas(1180, 900)
    c.text(590, 22, "Class Diagram (model, db, dao and util packages)", 16, True)
    user = class_box(c, 20, 50, 270, "User",
                     ["- userId : int", "- name : String", "- email : String", "- username : String",
                      "- passwordHash : String", "- phone : String", "- role : String"],
                     ["+ isAdmin() : boolean", "+ getters / setters"], BLUE)
    cat = class_box(c, 20, 330, 270, "Category",
                    ["- categoryId : int", "- name : String", "- type : String"],
                    ["+ toString() : String", "+ getters / setters"], BLUE)
    tx = class_box(c, 310, 50, 290, "Transaction",
                   ["- transactionId : int", "- userId : int", "- categoryId : int",
                    "- amount : BigDecimal", "- date : LocalDate", "- type : String",
                    "- description : String", "- paymentMethod : String", "- categoryName : String"],
                   ["+ isIncome() : boolean", "+ isExpense() : boolean", "+ getters / setters"], BLUE)
    bud = class_box(c, 310, 370, 290, "Budget",
                    ["+ WARNING_THRESHOLD = 0.80", "- budgetId : int", "- userId : int",
                     "- categoryId : int", "- amount : BigDecimal", "- month, year : int",
                     "- spentAmount : BigDecimal"],
                    ["+ getRemaining() : BigDecimal", "+ getUsedPercent() : double",
                     "+ getStatus() : String"], BLUE)
    db = class_box(c, 640, 50, 260, "Database", [],
                   ["+ init()", "+ login(u, p) : User", "+ register(...) : User",
                    "+ addTransaction(...)", "+ searchTransactions(...)", "+ createBudget(...)",
                    "+ getBudgets(...) : List", "+ getSystemOverview() : Map"], PURPLE, "<<facade>>")
    conn = class_box(c, 640, 330, 260, "DBConnection",
                     ["- connection : Connection", "- activeEngine : EngineType"],
                     ["+ init()", "+ getConnection()", "+ isMySQL() : boolean",
                      "- createTables()", "- seedData()"], GREEN, "<<singleton>>")
    daos = [("UserDAO", ["+ authenticate(u, p)", "+ register(...)", "+ updateUserRole(...)", "+ deleteUser(id)"]),
            ("CategoryDAO", ["+ getCategories(type)", "+ addCategory(n, t)", "+ deleteCategory(id)"]),
            ("TransactionDAO", ["+ addTransaction(...)", "+ updateTransaction(...)",
                                "+ searchTransactions(...)", "+ getCategoryBreakdown(...)"]),
            ("BudgetDAO", ["+ createBudget(...)", "+ getBudgets(...)", "+ getSpentForCategory(...)"])]
    dao_boxes = []
    for i, (n, ms) in enumerate(daos):
        dao_boxes.append(class_box(c, 930, 50 + i * 150, 235, n, [], ms, GREEN))
    pw = class_box(c, 20, 560, 270, "PasswordUtil", [],
                   ["+ hash(pwd) : String", "+ verify(pwd, stored) : boolean"], AMBER, "<<utility>>")
    cu = class_box(c, 20, 690, 270, "CurrencyUtil", [],
                   ["+ format(BigDecimal) : String", "+ parse(String) : BigDecimal"], AMBER, "<<utility>>")
    csv = class_box(c, 310, 690, 290, "CsvUtil", [], ["+ export(path, rows)"], AMBER, "<<utility>>")

    # associations
    c.line([(290, 120), (310, 120)])
    c.text(300, 108, "1..*", 10)
    c.line([(290, 350), (300, 350), (300, 260), (310, 260)])
    c.text(303, 248, "1..*", 10, anchor="lm")
    c.line([(290, 400), (310, 400)])
    c.text(300, 412, "1..*", 10)
    c.arrow([(455, 300), (455, 370)], head="open", dash=True)
    c.text(470, 335, "spent computed from", 10, anchor="lm")
    c.arrow([(770, 260), (770, 330)], dash=True, head="open")
    c.text(785, 295, "uses", 11, anchor="lm")
    c.line([(900, 150), (915, 150)], dash=False)
    c.line([(915, 70), (915, 570)], dash=True)
    for b in dao_boxes:
        c.arrow([(915, b[1] + 20), (930, b[1] + 20)], head="open")
    c.text(820, 40, "delegates to", 10)
    c.line([(1047, 600), (1047, 640), (770, 640)], dash=True)
    c.arrow([(770, 640), (770, 515)], dash=True, head="open")
    c.text(910, 655, "every DAO calls DBConnection.getConnection()", 10)
    c.text(590, 870, "Solid line = association, dashed arrow = dependency / delegation.  "
                     "UI classes (package ui) call only the Database facade.", 11)
    c.save("classdiagram.png")


# ---------------------------------------------------------------- activity
def activity():
    c = Canvas(820, 1060)
    c.text(410, 24, "Activity Diagram - Adding an Expense and Checking the Budget", 15, True)
    cx = 300

    def act(y, s, fill=BLUE):
        c.box(cx - 150, y - 22, 300, 44, fill=fill, radius=18)
        c.text(cx, y, s, 12)

    c.dot(cx, 70, 12)
    c.arrow([(cx, 82), (cx, 108)])
    act(130, "Enter username and password")
    c.arrow([(cx, 152), (cx, 180)])
    c.diamond(cx, 210, 180, 60)
    c.text(cx, 210, "Credentials valid?", 11)
    c.line([(cx + 90, 210), (560, 210)])
    c.box(560, 188, 200, 44, fill=ROSE, radius=18)
    c.text(660, 210, "Show error message", 12)
    c.text(cx + 120, 198, "[no]", 11)
    c.arrow([(660, 188), (660, 130), (cx + 150, 130)])
    c.text(cx - 20, 252, "[yes]", 11, anchor="rm")
    c.arrow([(cx, 240), (cx, 278)])
    act(300, "Open Transactions screen, click Add Entry")
    c.arrow([(cx, 322), (cx, 358)])
    act(380, "Fill type, category, amount, date, payment")
    c.arrow([(cx, 402), (cx, 440)])
    c.diamond(cx, 470, 180, 60)
    c.text(cx, 470, "Input valid?", 11)
    c.line([(cx + 90, 470), (560, 470)])
    c.box(560, 448, 200, 44, fill=ROSE, radius=18)
    c.text(660, 470, "Show validation error", 12)
    c.text(cx + 120, 458, "[no]", 11)
    c.arrow([(660, 448), (660, 380), (cx + 150, 380)])
    c.text(cx - 20, 512, "[yes]", 11, anchor="rm")
    c.arrow([(cx, 500), (cx, 538)])
    act(560, "INSERT row using PreparedStatement", GREEN)
    c.arrow([(cx, 582), (cx, 618)])
    act(640, "Recalculate spent amount for the month", GREEN)
    c.arrow([(cx, 662), (cx, 698)])
    c.diamond(cx, 730, 200, 64)
    c.text(cx, 730, "Spent >= 80% of budget?", 11)
    c.line([(cx + 100, 730), (560, 730)])
    c.text(cx + 125, 718, "[yes]", 11)
    c.box(560, 708, 220, 44, fill=AMBER, radius=18)
    c.text(670, 730, "Show Warning / Over Budget", 12)
    c.arrow([(670, 752), (670, 850), (cx + 150, 850)])
    c.text(cx - 20, 774, "[no]", 11, anchor="rm")
    c.arrow([(cx, 762), (cx, 828)])
    act(850, "Refresh dashboard cards, chart and tables")
    c.arrow([(cx, 872), (cx, 920)])
    c.dot(cx, 940, 11, ring=True)
    c.save("activity.png")


# ---------------------------------------------------------------- ER diagram
def er():
    c = Canvas(980, 640)
    c.text(490, 24, "Entity Relationship Diagram (database schema)", 16, True)

    def table(x, y, name, cols):
        w = 270
        h = 34 + 22 * len(cols) + 8
        c.rect(x, y, w, h)
        c.rect(x, y, w, 34, fill=BLUE)
        c.text(x + w / 2, y + 17, name, 14, True)
        for i, (k, col, typ) in enumerate(cols):
            yy = y + 34 + 6 + i * 22 + 11
            c.text(x + 10, yy, k, 11, True, anchor="lm", fill=BLUE_D if k == "PK" else (190, 18, 60))
            c.text(x + 44, yy, col, 11, anchor="lm", mono=True)
            c.text(x + w - 10, yy, typ, 11, anchor="rm", fill=(90, 90, 90))
        return x, y, w, h

    u = table(30, 70, "users", [("PK", "user_id", "INTEGER"), ("", "name", "TEXT"),
                               ("UQ", "email", "TEXT"), ("UQ", "username", "TEXT"),
                               ("", "password", "TEXT (salt$hash)"), ("", "phone", "TEXT"),
                               ("", "role", "USER | ADMIN")])
    t = table(355, 70, "transactions", [("PK", "transaction_id", "INTEGER"), ("FK", "user_id", "INT"),
                                       ("FK", "category_id", "INT"), ("", "amount", "DECIMAL(12,2)"),
                                       ("", "date", "TEXT yyyy-mm-dd"), ("", "type", "INCOME|EXPENSE"),
                                       ("", "description", "TEXT"), ("", "payment_method", "TEXT")])
    cat = table(680, 70, "categories", [("PK", "category_id", "INTEGER"), ("", "name", "TEXT"),
                                      ("", "type", "INCOME|EXPENSE"), ("UQ", "(name, type)", "")])
    b = table(355, 380, "budgets", [("PK", "budget_id", "INTEGER"), ("FK", "user_id", "INT"),
                                   ("FK", "category_id", "INT"), ("", "amount", "DECIMAL(12,2)"),
                                   ("", "month", "INT 1-12"), ("", "year", "INT"),
                                   ("UQ", "(user, category, month, year)", "")])

    def rel(p1, p2, l1, l2, label, lp):
        c.line([p1, p2])
        c.text(p1[0] + (8 if p2[0] > p1[0] else -8), p1[1] - 10, l1, 12, True)
        c.text(p2[0] + (-10 if p2[0] > p1[0] else 10), p2[1] - 10, l2, 12, True)
        c.text(lp[0], lp[1], label, 11)

    rel((300, 130), (355, 130), "1", "N", "records", (327, 150))
    rel((680, 130), (625, 130), "1", "N", "classifies", (652, 150))
    c.line([(165, 262), (165, 450), (355, 450)])
    c.text(175, 272, "1", 12, True)
    c.text(343, 438, "N", 12, True)
    c.text(250, 465, "sets", 11)
    c.line([(815, 178), (815, 450), (625, 450)])
    c.text(825, 188, "1", 12, True)
    c.text(637, 438, "N", 12, True)
    c.text(720, 465, "limits", 11)
    c.text(490, 610, "ON DELETE CASCADE: deleting a user removes that user's transactions and budgets.  "
                     "Budget 'spent' and 'status' are computed, never stored.", 11)
    c.save("er.png")


if __name__ == "__main__":
    architecture()
    use_case()
    class_diagram()
    activity()
    er()
    print("diagrams written")

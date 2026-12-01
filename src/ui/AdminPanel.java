package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;

import db.Database;
import model.Category;
import model.Transaction;
import model.User;

/**
 * Administrator-only screen with four tabs:
 *   Overview       — counts and totals for the whole system
 *   Users          — change a role or delete an account
 *   Categories     — add or delete income / expense categories
 *   Transactions   — every entry of every user (read-only)
 */
public class AdminPanel extends JPanel {

    private final User admin;

    private final JLabel usersValue = bigValue();
    private final JLabel transactionsValue = bigValue();
    private final JLabel incomeValue = bigValue();
    private final JLabel expenseValue = bigValue();

    private final JTable usersTable = UIUtil.table(new String[] {
            "User ID", "Full Name", "Username", "Email Address", "System Role"
    });

    private final JComboBox<String> categoryTypeBox =
            new JComboBox<String>(new String[] { "Expense", "Income" });
    private final JTable categoriesTable = UIUtil.table(new String[] {
            "Category ID", "Category Name", "Transaction Type"
    });

    private final JTable allTransactionsTable = UIUtil.table(new String[] {
            "ID", "User", "Date", "Category", "Type", "Amount", "Description"
    });

    public AdminPanel(MainFrame frame, User admin) {
        this.admin = admin;
        setLayout(new BorderLayout());
        setOpaque(false);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UIUtil.boldFont());
        tabs.addTab("  Overview  ", buildOverview());
        tabs.addTab("  Users  ", buildUsers());
        tabs.addTab("  Categories  ", buildCategories());
        tabs.addTab("  All Transactions  ", buildAllTransactions());

        add(tabs, BorderLayout.CENTER);
    }

    @Override
    public Color getBackground() {
        return UIUtil.background();
    }

    // ==================================================================
    // Overview
    // ==================================================================

    private JPanel buildOverview() {
        JPanel panel = new JPanel(new BorderLayout(0, 20)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("System Administration Overview");
        title.setFont(UIUtil.titleFont());
        title.setForeground(UIUtil.text());
        panel.add(title, BorderLayout.NORTH);

        JPanel cards = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        cards.add(card("Registered Users", usersValue, UIUtil.INFO));
        cards.add(card("Total Transactions", transactionsValue, UIUtil.ACCENT_PURPLE));
        cards.add(card("Gross Income Recorded", incomeValue, UIUtil.OK));
        cards.add(card("Gross Expenses Recorded", expenseValue, UIUtil.DANGER));
        panel.add(cards, BorderLayout.CENTER);

        return panel;
    }

    private JPanel card(String title, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 8)) {
            @Override public Color getBackground() { return UIUtil.card(); }
        };
        card.setBackground(UIUtil.card());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UIUtil.border(), 1),
                        BorderFactory.createMatteBorder(4, 0, 0, 0, accent)),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)));
        card.setPreferredSize(new Dimension(300, 120));

        JLabel heading = new JLabel(title);
        heading.setFont(UIUtil.boldFont());
        heading.setForeground(UIUtil.muted());

        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JLabel bigValue() {
        JLabel l = new JLabel("—");
        l.setFont(new Font("Segoe UI", Font.BOLD, 30));
        l.setForeground(UIUtil.text());
        return l;
    }

    // ==================================================================
    // Users
    // ==================================================================

    private JPanel buildUsers() {
        JPanel panel = new JPanel(new BorderLayout(0, 16)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("User Management");
        title.setFont(UIUtil.titleFont());
        title.setForeground(UIUtil.text());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };

        JButton makeAdmin = UIUtil.secondaryButton("Grant Admin Role");
        makeAdmin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                changeRole(User.ROLE_ADMIN);
            }
        });
        JButton makeUser = UIUtil.secondaryButton("Demote to Normal User");
        makeUser.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                changeRole(User.ROLE_USER);
            }
        });
        JButton delete = UIUtil.dangerButton("Delete Account");
        delete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteUser();
            }
        });
        buttons.add(makeAdmin);
        buttons.add(makeUser);
        buttons.add(delete);

        JPanel top = new JPanel(new BorderLayout(0, 12)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        top.add(title, BorderLayout.NORTH);
        top.add(buttons, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);
        panel.add(UIUtil.scroll(usersTable), BorderLayout.CENTER);
        return panel;
    }

    private void changeRole(String role) {
        int row = usersTable.getSelectedRow();
        if (row < 0) {
            UIUtil.info(this, "Select a user first.");
            return;
        }
        int id = (Integer) usersTable.getValueAt(row, 0);
        String username = (String) usersTable.getValueAt(row, 2);
        if (id == admin.getUserId()) {
            UIUtil.error(this, "You cannot change your own role.");
            return;
        }
        if (!UIUtil.confirm(this, "Change " + username + " to " + role + "?")) {
            return;
        }
        try {
            Database.updateUserRole(id, role);
            refresh();
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }
    }

    private void deleteUser() {
        int row = usersTable.getSelectedRow();
        if (row < 0) {
            UIUtil.info(this, "Select a user first.");
            return;
        }
        int id = (Integer) usersTable.getValueAt(row, 0);
        String username = (String) usersTable.getValueAt(row, 2);
        if (id == admin.getUserId()) {
            UIUtil.error(this, "You cannot delete your own account.");
            return;
        }
        if (!UIUtil.confirm(this, "Delete " + username
                + "? Their transactions and budgets will be removed too.")) {
            return;
        }
        try {
            Database.deleteUser(id);
            refresh();
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }
    }

    // ==================================================================
    // Categories
    // ==================================================================

    private JPanel buildCategories() {
        JPanel panel = new JPanel(new BorderLayout(0, 16)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Category Management");
        title.setFont(UIUtil.titleFont());
        title.setForeground(UIUtil.text());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };

        categoryTypeBox.setFont(UIUtil.boldFont());
        categoryTypeBox.setPreferredSize(new Dimension(140, 48));

        JButton add = UIUtil.button("+ Add Category");
        add.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addCategory();
            }
        });
        JButton delete = UIUtil.dangerButton("Delete Selected");
        delete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteCategory();
            }
        });
        buttons.add(UIUtil.label("Type:"));
        buttons.add(categoryTypeBox);
        buttons.add(add);
        buttons.add(delete);

        JPanel top = new JPanel(new BorderLayout(0, 12)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        top.add(title, BorderLayout.NORTH);
        top.add(buttons, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);
        panel.add(UIUtil.scroll(categoriesTable), BorderLayout.CENTER);
        return panel;
    }

    private void addCategory() {
        String name = javax.swing.JOptionPane.showInputDialog(this,
                "Category name:", "Add Category",
                javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.trim().isEmpty()) {
            return;
        }
        String type = "Income".equals(categoryTypeBox.getSelectedItem())
                ? Category.TYPE_INCOME : Category.TYPE_EXPENSE;
        try {
            Database.addCategory(name.trim(), type);
            refresh();
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }
    }

    private void deleteCategory() {
        int row = categoriesTable.getSelectedRow();
        if (row < 0) {
            UIUtil.info(this, "Select a category first.");
            return;
        }
        int id = (Integer) categoriesTable.getValueAt(row, 0);
        String name = (String) categoriesTable.getValueAt(row, 1);
        if (!UIUtil.confirm(this, "Delete the category \"" + name + "\"?")) {
            return;
        }
        try {
            Database.deleteCategory(id);
            refresh();
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }
    }

    // ==================================================================
    // All transactions
    // ==================================================================

    private JPanel buildAllTransactions() {
        JPanel panel = new JPanel(new BorderLayout(0, 16)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Audit Log — All System Transactions");
        title.setFont(UIUtil.titleFont());
        title.setForeground(UIUtil.text());
        panel.add(title, BorderLayout.NORTH);
        panel.add(UIUtil.scroll(allTransactionsTable), BorderLayout.CENTER);
        return panel;
    }

    // ==================================================================
    // Refresh all tabs
    // ==================================================================

    public void refresh() {
        try {
            usersValue.setText(String.valueOf(Database.countUsers()));
            usersValue.setForeground(UIUtil.text());

            transactionsValue.setText(String.valueOf(Database.countAllTransactions()));
            transactionsValue.setForeground(UIUtil.text());

            double[] totals = Database.getAllTimeTotals();
            incomeValue.setText(UIUtil.money(totals[0]));
            incomeValue.setForeground(UIUtil.text());

            expenseValue.setText(UIUtil.money(totals[1]));
            expenseValue.setForeground(UIUtil.text());

            // Users table
            List<User> users = Database.getAllUsers();
            javax.swing.table.DefaultTableModel um =
                    (javax.swing.table.DefaultTableModel) usersTable.getModel();
            um.setRowCount(0);
            for (User u : users) {
                um.addRow(new Object[] {
                        u.getUserId(), u.getName(), u.getUsername(),
                        u.getEmail(), u.getRole()
                });
            }

            // Categories table
            String type = "Income".equals(categoryTypeBox.getSelectedItem())
                    ? Category.TYPE_INCOME : Category.TYPE_EXPENSE;
            List<Category> categories = Database.getCategories(type);
            javax.swing.table.DefaultTableModel cm =
                    (javax.swing.table.DefaultTableModel) categoriesTable.getModel();
            cm.setRowCount(0);
            for (Category c : categories) {
                cm.addRow(new Object[] {
                        c.getCategoryId(), c.getName(), c.getType()
                });
            }

            // All transactions
            List<Transaction> all =
                    Database.searchTransactions(null, null, 0, null, null, null);
            javax.swing.table.DefaultTableModel tm =
                    (javax.swing.table.DefaultTableModel)
                            allTransactionsTable.getModel();
            tm.setRowCount(0);
            for (Transaction t : all) {
                String username = "";
                for (User u : users) {
                    if (u.getUserId() == t.getUserId()) {
                        username = u.getUsername();
                        break;
                    }
                }
                tm.addRow(new Object[] {
                        t.getTransactionId(), username, t.getDate().toString(),
                        t.getCategoryName(), t.getType(),
                        UIUtil.money(t.getAmount()),
                        t.getDescription() == null ? "" : t.getDescription()
                });
            }
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }
    }
}

package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

import db.Database;
import model.Category;
import model.Transaction;
import model.User;
import util.CsvUtil;

/**
 * The transaction history screen: filters at the top, the matching rows in a
 * table, and Add / Edit / Delete / Export buttons underneath.
 */
public class TransactionPanel extends JPanel {

    private final MainFrame frame;
    private final User user;

    private final JComboBox<String> typeFilter =
            new JComboBox<String>(new String[] { "All Types", "Income", "Expense" });
    private final JComboBox<String> categoryFilter = new JComboBox<String>();
    private final JTextField fromField = new JTextField(10);
    private final JTextField toField = new JTextField(10);
    private final JTextField keywordField = new JTextField(14);

    private final JTable table = UIUtil.table(new String[] {
            "ID", "Date", "Category", "Type", "Amount", "Payment", "Description"
    });

    private List<Transaction> loaded = new ArrayList<Transaction>();

    public TransactionPanel(MainFrame frame, User user) {
        this.frame = frame;
        this.user = user;
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        categoryFilter.addItem("All Categories");
        fromField.setToolTipText("From date (YYYY-MM-DD)");
        toField.setToolTipText("To date (YYYY-MM-DD)");

        // Color the Type column (Income = green, Expense = red)
        table.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    c.setBackground(UIUtil.PRIMARY);
                    c.setForeground(Color.WHITE);
                } else {
                    String val = value == null ? "" : value.toString();
                    c.setForeground("INCOME".equalsIgnoreCase(val) ? UIUtil.OK : UIUtil.DANGER);
                    c.setFont(UIUtil.boldFont());
                    if (UIUtil.isDark()) {
                        c.setBackground(row % 2 == 0 ? new Color(12, 12, 16) : new Color(18, 18, 24));
                    } else {
                        c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 253));
                    }
                }
                setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
                return c;
            }
        });

        // Color the Amount column by type
        table.getColumnModel().getColumn(4).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    c.setBackground(UIUtil.PRIMARY);
                    c.setForeground(Color.WHITE);
                } else {
                    String type = String.valueOf(tbl.getValueAt(row, 3));
                    c.setForeground("INCOME".equalsIgnoreCase(type) ? UIUtil.OK : UIUtil.DANGER);
                    c.setFont(UIUtil.boldFont());
                    if (UIUtil.isDark()) {
                        c.setBackground(row % 2 == 0 ? new Color(12, 12, 16) : new Color(18, 18, 24));
                    } else {
                        c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 253));
                    }
                }
                setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
                return c;
            }
        });

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);

        loadCategories();
    }

    @Override
    public Color getBackground() {
        return UIUtil.background();
    }

    // ==================================================================
    // Layout
    // ==================================================================

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 10)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };

        JLabel title = new JLabel("Transactions");
        title.setFont(UIUtil.titleFont());
        title.setForeground(UIUtil.text());

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        filters.add(UIUtil.label("Type:"));
        filters.add(typeFilter);
        filters.add(UIUtil.label("Category:"));
        filters.add(categoryFilter);
        filters.add(UIUtil.label("From:"));
        filters.add(fromField);
        filters.add(UIUtil.label("To:"));
        filters.add(toField);
        filters.add(UIUtil.label("Search:"));
        filters.add(keywordField);

        JButton search = UIUtil.button("Search");
        search.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refresh();
            }
        });
        JButton reset = UIUtil.secondaryButton("Reset");
        reset.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                typeFilter.setSelectedIndex(0);
                categoryFilter.setSelectedIndex(0);
                fromField.setText("");
                toField.setText("");
                keywordField.setText("");
                refresh();
            }
        });
        filters.add(search);
        filters.add(reset);

        // Pressing Enter in the search box also searches.
        keywordField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { refresh(); }
        });

        JPanel top = new JPanel(new BorderLayout()) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        top.add(title, BorderLayout.NORTH);
        top.add(filters, BorderLayout.CENTER);
        return top;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout()) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        center.add(UIUtil.scroll(table), BorderLayout.CENTER);

        JLabel count = new JLabel(" ");
        count.setName("count");
        count.setFont(UIUtil.normalFont());
        count.setForeground(UIUtil.muted());
        center.add(count, BorderLayout.SOUTH);
        return center;
    }

    private JPanel buildButtons() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };

        JButton add = UIUtil.button("+ Add Entry");
        add.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addEntry();
            }
        });

        JButton edit = UIUtil.secondaryButton("Edit");
        edit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editEntry();
            }
        });

        JButton delete = UIUtil.dangerButton("Delete");
        delete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteEntry();
            }
        });

        JButton export = UIUtil.secondaryButton("Export CSV");
        export.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportCsv();
            }
        });

        bar.add(add);
        bar.add(edit);
        bar.add(delete);
        bar.add(export);
        return bar;
    }

    // ==================================================================
    // Actions
    // ==================================================================

    private void loadCategories() {
        try {
            categoryFilter.removeAllItems();
            categoryFilter.addItem("All Categories");
            for (Category c : Database.getCategories(null)) {
                categoryFilter.addItem(c.getName());
            }
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }
    }

    public void refresh() {
        try {
            String type = null;
            switch (typeFilter.getSelectedIndex()) {
                case 1:  type = Transaction.TYPE_INCOME;  break;
                case 2:  type = Transaction.TYPE_EXPENSE; break;
                default: type = null;
            }

            int categoryId = 0;
            String selected = (String) categoryFilter.getSelectedItem();
            if (selected != null && !"All Categories".equals(selected)) {
                for (Category c : Database.getCategories(null)) {
                    if (c.getName().equals(selected)) {
                        categoryId = c.getCategoryId();
                        break;
                    }
                }
            }

            LocalDate from = parseDate(fromField.getText());
            LocalDate to = parseDate(toField.getText());
            if (fromField.getText().trim().length() > 0 && from == null) {
                UIUtil.error(this, "The From date must be in YYYY-MM-DD format.");
                return;
            }
            if (toField.getText().trim().length() > 0 && to == null) {
                UIUtil.error(this, "The To date must be in YYYY-MM-DD format.");
                return;
            }

            loaded = Database.searchTransactions(user.getUserId(), type, categoryId,
                    from, to, keywordField.getText());

            javax.swing.table.DefaultTableModel model =
                    (javax.swing.table.DefaultTableModel) table.getModel();
            model.setRowCount(0);
            for (Transaction t : loaded) {
                model.addRow(new Object[] {
                        t.getTransactionId(),
                        t.getDate().toString(),
                        t.getCategoryName(),
                        t.getType(),
                        UIUtil.money(t.getAmount()),
                        t.getPaymentMethod(),
                        t.getDescription() == null ? "" : t.getDescription()
                });
            }
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }
    }

    private void addEntry() {
        TransactionDialog dialog = new TransactionDialog(frame, user, null);
        if (dialog.showDialog()) {
            refresh();
            frame.showPanel("dashboard");
        }
    }

    private void editEntry() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UIUtil.info(this, "Select a row to edit first.");
            return;
        }
        int id = (Integer) table.getValueAt(row, 0);
        try {
            Transaction t = Database.getTransactionById(id);
            if (t == null) {
                UIUtil.error(this, "That transaction no longer exists.");
                refresh();
                return;
            }
            TransactionDialog dialog = new TransactionDialog(frame, user, t);
            if (dialog.showDialog()) {
                refresh();
                frame.showPanel("dashboard");
            }
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }
    }

    private void deleteEntry() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UIUtil.info(this, "Select a row to delete first.");
            return;
        }
        int id = (Integer) table.getValueAt(row, 0);
        if (!UIUtil.confirm(this, "Delete transaction #" + id + "?")) {
            return;
        }
        try {
            Database.deleteTransaction(id);
            refresh();
            frame.showPanel("dashboard");
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }
    }

    private void exportCsv() {
        if (loaded.isEmpty()) {
            UIUtil.info(this, "There is nothing to export.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("transactions.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        List<String[]> rows = new ArrayList<String[]>();
        rows.add(new String[] { "ID", "Date", "Category", "Type", "Amount",
                "Payment Method", "Description" });
        for (Transaction t : loaded) {
            rows.add(new String[] {
                    String.valueOf(t.getTransactionId()),
                    t.getDate().toString(),
                    t.getCategoryName(),
                    t.getType(),
                    String.format("%.2f", t.getAmount()),
                    t.getPaymentMethod(),
                    t.getDescription() == null ? "" : t.getDescription()
            });
        }
        try {
            CsvUtil.export(chooser.getSelectedFile().getAbsolutePath(), rows);
            UIUtil.info(this, "Exported " + loaded.size() + " row(s) to "
                    + chooser.getSelectedFile().getName());
        } catch (Exception e) {
            UIUtil.error(this, "Could not write the file: " + e.getMessage());
        }
    }

    private static LocalDate parseDate(String text) {
        String trimmed = text == null ? "" : text.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(trimmed);
        } catch (Exception e) {
            return null;
        }
    }
}

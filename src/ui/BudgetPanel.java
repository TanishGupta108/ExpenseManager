package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

import db.Database;
import model.Budget;
import model.User;

/**
 * Monthly budgets: pick a month, see every budget with its spent amount,
 * remaining amount and vivid color-coded status, and add / edit / delete budgets.
 */
public class BudgetPanel extends JPanel {

    private final MainFrame frame;
    private final User user;

    private final JComboBox<String> monthBox;
    private final JComboBox<Integer> yearBox;

    private final JTable table = UIUtil.table(new String[] {
            "ID", "Category", "Budget Limit", "Spent Amount", "Remaining", "Status"
    });

    public BudgetPanel(MainFrame frame, User user) {
        this.frame = frame;
        this.user = user;
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        monthBox = new JComboBox<String>(new String[] {
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        });
        yearBox = new JComboBox<Integer>(new Integer[] {
                2024, 2025, 2026, 2027, 2028
        });
        monthBox.setFont(UIUtil.boldFont());
        yearBox.setFont(UIUtil.boldFont());
        monthBox.setPreferredSize(new Dimension(170, 48));
        yearBox.setPreferredSize(new Dimension(120, 48));

        monthBox.setSelectedIndex(java.time.LocalDate.now().getMonthValue() - 1);
        yearBox.setSelectedItem(Integer.valueOf(java.time.LocalDate.now().getYear()));

        // Colour the Status column with high-contrast pills
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());

        add(buildHeader(), BorderLayout.NORTH);
        add(UIUtil.scroll(table), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);

        ActionListener refresh = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refresh();
            }
        };
        monthBox.addActionListener(refresh);
        yearBox.addActionListener(refresh);
    }

    @Override
    public Color getBackground() {
        return UIUtil.background();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };

        JLabel title = new JLabel("Monthly Budgets");
        title.setFont(UIUtil.titleFont());
        title.setForeground(UIUtil.text());

        JPanel period = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        period.add(UIUtil.label("Month:"));
        period.add(monthBox);
        period.add(yearBox);

        header.add(title, BorderLayout.WEST);
        header.add(period, BorderLayout.EAST);
        return header;
    }

    private JPanel buildButtons() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };

        JButton add = UIUtil.button("+ Set New Budget");
        add.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addBudget();
            }
        });

        JButton edit = UIUtil.secondaryButton("Edit");
        edit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editBudget();
            }
        });

        JButton delete = UIUtil.dangerButton("Delete");
        delete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteBudget();
            }
        });

        bar.add(add);
        bar.add(edit);
        bar.add(delete);
        return bar;
    }

    public void refresh() {
        try {
            int month = monthBox.getSelectedIndex() + 1;
            int year = (Integer) yearBox.getSelectedItem();

            List<Budget> budgets = Database.getBudgets(user.getUserId(), month, year);
            javax.swing.table.DefaultTableModel model =
                    (javax.swing.table.DefaultTableModel) table.getModel();
            model.setRowCount(0);
            for (Budget b : budgets) {
                model.addRow(new Object[] {
                        b.getBudgetId(),
                        b.getCategoryName(),
                        UIUtil.money(b.getAmount()),
                        UIUtil.money(b.getSpentAmount()),
                        UIUtil.money(b.getRemaining()),
                        b.getStatus()
                });
            }
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }
    }

    private void addBudget() {
        BudgetDialog dialog = new BudgetDialog(frame, user,
                monthBox.getSelectedIndex() + 1, (Integer) yearBox.getSelectedItem(),
                null);
        if (dialog.showDialog()) {
            refresh();
            frame.showPanel("dashboard");
        }
    }

    private void editBudget() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UIUtil.info(this, "Select a budget row to edit first.");
            return;
        }
        int id = (Integer) table.getValueAt(row, 0);
        try {
            Budget budget = Database.getBudgetById(id);
            if (budget == null) {
                UIUtil.error(this, "That budget no longer exists.");
                refresh();
                return;
            }
            BudgetDialog dialog = new BudgetDialog(frame, user,
                    monthBox.getSelectedIndex() + 1,
                    (Integer) yearBox.getSelectedItem(), budget);
            if (dialog.showDialog()) {
                refresh();
                frame.showPanel("dashboard");
            }
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }
    }

    private void deleteBudget() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UIUtil.info(this, "Select a budget row to delete first.");
            return;
        }
        int id = (Integer) table.getValueAt(row, 0);
        if (!UIUtil.confirm(this, "Delete this budget?")) {
            return;
        }
        try {
            Database.deleteBudget(id);
            refresh();
            frame.showPanel("dashboard");
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }
    }

    /**
     * Renders the Status cell with vivid, high-contrast colors and flawless background.
     */
    private static class StatusRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value,
                    isSelected, hasFocus, row, column);
            String status = value == null ? "" : value.toString();

            if (isSelected) {
                c.setBackground(UIUtil.PRIMARY);
                c.setForeground(Color.WHITE);
            } else {
                if (UIUtil.isDark()) {
                    c.setBackground(row % 2 == 0 ? new Color(12, 12, 16) : new Color(18, 18, 24));
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 253));
                }
                c.setFont(UIUtil.boldFont());
                if (Budget.STATUS_OVER.equals(status)) {
                    c.setForeground(UIUtil.DANGER);
                } else if (Budget.STATUS_REACHED.equals(status) || Budget.STATUS_WARNING.equals(status)) {
                    c.setForeground(UIUtil.WARNING);
                } else {
                    c.setForeground(UIUtil.OK);
                }
            }
            setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
            return c;
        }
    }
}

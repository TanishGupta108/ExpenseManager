package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import db.Database;
import model.Budget;
import model.User;
import util.CsvUtil;

/**
 * Monthly reports: income vs expense summary, spending broken down by
 * category, and a budget-versus-actual comparison. Everything on screen can
 * be exported to CSV. Full-screen optimized with high-contrast Jet Black styling.
 */
public class ReportPanel extends JPanel {

    private final User user;

    private final JComboBox<String> monthBox;
    private final JComboBox<Integer> yearBox;

    private final JLabel incomeLabel = valueLabel();
    private final JLabel expenseLabel = valueLabel();
    private final JLabel balanceLabel = valueLabel();

    private final JTable categoryTable = UIUtil.table(new String[] {
            "Category", "Amount Spent", "Share Percentage"
    });

    private final JTable budgetTable = UIUtil.table(new String[] {
            "Category", "Budget Limit", "Actual Spent", "Difference", "Status"
    });

    // Kept for CSV export
    private Map<String, Double> categoryTotals;
    private List<Budget> budgets;

    public ReportPanel(MainFrame frame, User user) {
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

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildExportBar(), BorderLayout.SOUTH);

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

        JLabel title = new JLabel("Financial Reports & Analytics");
        title.setFont(UIUtil.titleFont());
        title.setForeground(UIUtil.text());

        JPanel period = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        period.add(UIUtil.label("Period:"));
        period.add(monthBox);
        period.add(yearBox);

        header.add(title, BorderLayout.WEST);
        header.add(period, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 16)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        center.add(buildSummary(), BorderLayout.NORTH);
        center.add(buildTables(), BorderLayout.CENTER);
        return center;
    }

    private JPanel buildSummary() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        row.add(summaryCard("Total Income", incomeLabel, UIUtil.OK));
        row.add(summaryCard("Total Expenses", expenseLabel, UIUtil.DANGER));
        row.add(summaryCard("Net Balance", balanceLabel, UIUtil.INFO));
        return row;
    }

    private JPanel summaryCard(String title, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6)) {
            @Override public Color getBackground() { return UIUtil.card(); }
        };
        card.setBackground(UIUtil.card());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UIUtil.border(), 1),
                        BorderFactory.createMatteBorder(4, 0, 0, 0, accent)),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)));
        card.setPreferredSize(new Dimension(300, 115));

        JLabel heading = new JLabel(title);
        heading.setFont(UIUtil.boldFont());
        heading.setForeground(UIUtil.muted());

        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JLabel valueLabel() {
        JLabel l = new JLabel("—");
        l.setFont(new Font("Segoe UI", Font.BOLD, 30));
        l.setForeground(UIUtil.text());
        return l;
    }

    private JSplitPane buildTables() {
        JPanel top = new JPanel(new BorderLayout(0, 10)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        JLabel catTitle = new JLabel("Spending by Category");
        catTitle.setFont(UIUtil.headingFont());
        catTitle.setForeground(UIUtil.text());
        top.add(catTitle, BorderLayout.NORTH);
        top.add(UIUtil.scroll(categoryTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 10)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        JLabel budTitle = new JLabel("Budget vs Actual Spending");
        budTitle.setFont(UIUtil.headingFont());
        budTitle.setForeground(UIUtil.text());
        bottom.add(budTitle, BorderLayout.NORTH);
        bottom.add(UIUtil.scroll(budgetTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, bottom);
        split.setBorder(null);
        split.setResizeWeight(0.5);
        split.setDividerSize(10);
        split.setBackground(UIUtil.background());
        return split;
    }

    private JPanel buildExportBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        JButton export = UIUtil.button("Export Report to CSV");
        export.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportCsv();
            }
        });
        bar.add(export);
        return bar;
    }

    // ==================================================================
    // Data
    // ==================================================================

    public void refresh() {
        try {
            int month = monthBox.getSelectedIndex() + 1;
            int year = (Integer) yearBox.getSelectedItem();

            double[] totals = Database.getMonthlyTotals(user.getUserId(), month, year);
            double income = totals[0];
            double expense = totals[1];

            incomeLabel.setText(UIUtil.money(income));
            incomeLabel.setForeground(UIUtil.text());

            expenseLabel.setText(UIUtil.money(expense));
            expenseLabel.setForeground(UIUtil.text());

            balanceLabel.setText(UIUtil.money(income - expense));
            balanceLabel.setForeground((income - expense) >= 0 ? UIUtil.text() : UIUtil.DANGER);

            // Category breakdown
            categoryTotals = Database.getCategoryTotals(user.getUserId(),
                    "EXPENSE", month, year);
            DefaultTableModel catModel = (DefaultTableModel) categoryTable.getModel();
            catModel.setRowCount(0);
            double grandTotal = 0;
            for (double v : categoryTotals.values()) {
                grandTotal += v;
            }
            for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
                double share = grandTotal > 0
                        ? entry.getValue() / grandTotal * 100 : 0;
                catModel.addRow(new Object[] {
                        entry.getKey(),
                        UIUtil.money(entry.getValue()),
                        String.format("%.1f%%", share)
                });
            }

            // Budget vs actual
            budgets = Database.getBudgets(user.getUserId(), month, year);
            DefaultTableModel budModel = (DefaultTableModel) budgetTable.getModel();
            budModel.setRowCount(0);
            for (Budget b : budgets) {
                budModel.addRow(new Object[] {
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

    private void exportCsv() {
        int month = monthBox.getSelectedIndex() + 1;
        int year = (Integer) yearBox.getSelectedItem();

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("report-" + year + "-" + month + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            List<String[]> rows = new ArrayList<String[]>();
            rows.add(new String[] { "Expense Manager Report",
                    Database.monthName(month) + " " + year });
            rows.add(new String[] {});
            rows.add(new String[] { "Summary" });
            rows.add(new String[] { "Total Income", incomeLabel.getText() });
            rows.add(new String[] { "Total Expenses", expenseLabel.getText() });
            rows.add(new String[] { "Net Balance", balanceLabel.getText() });
            rows.add(new String[] {});

            rows.add(new String[] { "Category", "Amount Spent", "Share" });
            DefaultTableModel catModel = (DefaultTableModel) categoryTable.getModel();
            for (int r = 0; r < catModel.getRowCount(); r++) {
                rows.add(new String[] {
                        String.valueOf(catModel.getValueAt(r, 0)),
                        String.valueOf(catModel.getValueAt(r, 1)),
                        String.valueOf(catModel.getValueAt(r, 2))
                });
            }
            rows.add(new String[] {});

            rows.add(new String[] { "Category", "Budget", "Actual Spent", "Remaining", "Status" });
            DefaultTableModel budModel = (DefaultTableModel) budgetTable.getModel();
            for (int r = 0; r < budModel.getRowCount(); r++) {
                rows.add(new String[] {
                        String.valueOf(budModel.getValueAt(r, 0)),
                        String.valueOf(budModel.getValueAt(r, 1)),
                        String.valueOf(budModel.getValueAt(r, 2)),
                        String.valueOf(budModel.getValueAt(r, 3)),
                        String.valueOf(budModel.getValueAt(r, 4))
                });
            }

            CsvUtil.export(chooser.getSelectedFile().getAbsolutePath(), rows);
            UIUtil.info(this, "Report exported successfully to:\n"
                    + chooser.getSelectedFile().getAbsolutePath());
        } catch (Exception e) {
            UIUtil.error(this, "Export failed: " + e.getMessage());
        }
    }
}

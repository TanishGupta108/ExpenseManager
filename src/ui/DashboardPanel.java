package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

import db.Database;
import model.Budget;
import model.Transaction;
import model.User;

/**
 * The main dashboard: four large KPI summary cards, a horizontal bar chart
 * of spending by category, budget warnings, and recent transactions.
 * Designed for full-screen readability with 42pt KPI figures and high-contrast styling.
 */
public class DashboardPanel extends JPanel {

    private final User user;

    private final JComboBox<String> monthBox;
    private final JComboBox<Integer> yearBox;

    private final JLabel incomeValue = cardValue();
    private final JLabel expenseValue = cardValue();
    private final JLabel balanceValue = cardValue();
    private final JLabel budgetValue = cardValue();

    private final JLabel incomeSub = cardSub();
    private final JLabel expenseSub = cardSub();
    private final JLabel balanceSub = cardSub();
    private final JLabel budgetSub = cardSub();

    private final JPanel chartPanel = new CategoryChartPanel();
    private final JPanel warningPanel = new JPanel();
    private final JTable recentTable = UIUtil.table(new String[] {
            "Date", "Category", "Type", "Amount", "Description"
    });

    public DashboardPanel(MainFrame frame, User user) {
        this.user = user;
        setLayout(new BorderLayout(0, 24));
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
        monthBox.setPreferredSize(new Dimension(160, 44));
        yearBox.setPreferredSize(new Dimension(110, 44));

        monthBox.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        yearBox.setSelectedItem(Integer.valueOf(LocalDate.now().getYear()));

        ActionListener refresh = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refresh();
            }
        };
        monthBox.addActionListener(refresh);
        yearBox.addActionListener(refresh);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
    }

    @Override
    public Color getBackground() {
        return UIUtil.background();
    }

    // ==================================================================
    // Layout
    // ==================================================================

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };

        JLabel title = new JLabel("Dashboard Overview");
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
        JPanel center = new JPanel(new BorderLayout(0, 24)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        center.add(buildCards(), BorderLayout.NORTH);
        center.add(buildLowerHalf(), BorderLayout.CENTER);
        return center;
    }

    private JPanel buildCards() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        row.add(card("Total Income", incomeValue, incomeSub, UIUtil.OK));
        row.add(card("Total Expenses", expenseValue, expenseSub, UIUtil.DANGER));
        row.add(card("Net Balance", balanceValue, balanceSub, UIUtil.INFO));
        row.add(card("Monthly Budget", budgetValue, budgetSub, UIUtil.ACCENT_PURPLE));
        return row;
    }

    private JPanel card(String title, JLabel value, JLabel sub, Color accent) {
        JPanel card = new JPanel() {
            @Override
            public Color getBackground() {
                return UIUtil.card();
            }
        };
        card.setBackground(UIUtil.card());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UIUtil.border(), 1),
                        BorderFactory.createMatteBorder(6, 0, 0, 0, accent)),
                BorderFactory.createEmptyBorder(20, 24, 20, 24)));
        card.setPreferredSize(new Dimension(335, 185));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel(title);
        heading.setFont(UIUtil.boldFont());
        heading.setForeground(UIUtil.muted());
        heading.setAlignmentX(LEFT_ALIGNMENT);

        value.setAlignmentX(LEFT_ALIGNMENT);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        card.add(heading);
        card.add(Box.createVerticalStrut(10));
        card.add(value);
        card.add(Box.createVerticalStrut(8));
        card.add(sub);
        return card;
    }

    private JLabel cardValue() {
        JLabel l = new JLabel("—");
        l.setFont(UIUtil.statNumberFont());
        l.setForeground(UIUtil.text());
        return l;
    }

    private JLabel cardSub() {
        JLabel l = new JLabel(" ");
        l.setFont(UIUtil.boldSmallFont());
        l.setForeground(UIUtil.muted());
        return l;
    }

    private JPanel buildLowerHalf() {
        JPanel lower = new JPanel(new BorderLayout(24, 0)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };

        // Left: chart + warnings
        JPanel left = new JPanel(new BorderLayout(0, 16)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        left.add(sectionTitle("Spending by Category"), BorderLayout.NORTH);

        chartPanel.setBackground(UIUtil.card());
        chartPanel.setBorder(BorderFactory.createLineBorder(UIUtil.border(), 1));
        chartPanel.setPreferredSize(new Dimension(0, 320));
        left.add(chartPanel, BorderLayout.CENTER);

        warningPanel.setLayout(new BoxLayout(warningPanel, BoxLayout.Y_AXIS));
        left.add(warningPanel, BorderLayout.SOUTH);

        // Right: recent transactions
        JPanel right = new JPanel(new BorderLayout(0, 16)) {
            @Override public Color getBackground() { return UIUtil.background(); }
        };
        right.add(sectionTitle("Recent Transactions"), BorderLayout.NORTH);
        right.add(UIUtil.scroll(recentTable), BorderLayout.CENTER);
        right.setPreferredSize(new Dimension(540, 0));

        lower.add(left, BorderLayout.CENTER);
        lower.add(right, BorderLayout.EAST);
        return lower;
    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIUtil.headingFont());
        l.setForeground(UIUtil.text());
        return l;
    }

    // ==================================================================
    // Data loading
    // ==================================================================

    public void refresh() {
        try {
            int month = monthBox.getSelectedIndex() + 1;
            int year = (Integer) yearBox.getSelectedItem();

            double[] totals = Database.getMonthlyTotals(user.getUserId(), month, year);
            double income = totals[0];
            double expense = totals[1];
            double balance = income - expense;

            double totalBudget = Database.getTotalBudget(user.getUserId(), month, year);
            double budgetLeft = totalBudget - expense;

            incomeValue.setText(UIUtil.money(income));
            incomeValue.setForeground(UIUtil.text());

            expenseValue.setText(UIUtil.money(expense));
            expenseValue.setForeground(UIUtil.text());

            balanceValue.setText(UIUtil.money(balance));
            balanceValue.setForeground(balance >= 0 ? UIUtil.text() : UIUtil.DANGER);

            budgetValue.setText(UIUtil.money(totalBudget));
            budgetValue.setForeground(UIUtil.text());

            incomeSub.setText("total money received");
            incomeSub.setForeground(UIUtil.muted());

            expenseSub.setText("total money spent");
            expenseSub.setForeground(UIUtil.muted());

            balanceSub.setText(balance >= 0 ? "net positive savings" : "negative / overspending");
            balanceSub.setForeground(balance >= 0 ? UIUtil.muted() : UIUtil.DANGER);

            if (totalBudget > 0) {
                budgetSub.setText(UIUtil.money(budgetLeft) + " remaining to spend");
                budgetSub.setForeground(budgetLeft >= 0 ? UIUtil.muted() : UIUtil.DANGER);
            } else {
                budgetSub.setText("no budget defined for this month");
                budgetSub.setForeground(UIUtil.muted());
            }

            // Chart data
            Map<String, Double> byCategory =
                    Database.getCategoryTotals(user.getUserId(), "EXPENSE", month, year);
            ((CategoryChartPanel) chartPanel).setData(byCategory);
            chartPanel.repaint();

            // Budget warnings
            rebuildWarnings(Database.getBudgets(user.getUserId(), month, year));

            // Recent transactions
            List<Transaction> recent =
                    Database.getRecentTransactions(user.getUserId(), 8);
            javax.swing.table.DefaultTableModel model =
                    (javax.swing.table.DefaultTableModel) recentTable.getModel();
            model.setRowCount(0);
            for (Transaction t : recent) {
                model.addRow(new Object[] {
                        t.getDate().toString(),
                        t.getCategoryName(),
                        t.getType(),
                        UIUtil.money(t.getAmount()),
                        t.getDescription() == null ? "" : t.getDescription()
                });
            }
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }
    }

    private void rebuildWarnings(List<Budget> budgets) {
        warningPanel.removeAll();
        warningPanel.setBackground(UIUtil.card());
        warningPanel.setBorder(BorderFactory.createLineBorder(UIUtil.border(), 1));

        JLabel heading = new JLabel("  Budget Alerts");
        heading.setFont(UIUtil.headingFont());
        heading.setForeground(UIUtil.text());
        heading.setBorder(BorderFactory.createEmptyBorder(14, 14, 12, 14));
        heading.setAlignmentX(LEFT_ALIGNMENT);
        warningPanel.add(heading);

        int shown = 0;
        for (Budget b : budgets) {
            if (Budget.STATUS_WITHIN.equals(b.getStatus())) {
                continue;
            }
            JLabel line = new JLabel("  " + b.getCategoryName() + ": "
                    + UIUtil.money(b.getSpentAmount()) + " of "
                    + UIUtil.money(b.getAmount()) + "  —  " + b.getStatus());
            line.setFont(UIUtil.boldFont());
            if (Budget.STATUS_OVER.equals(b.getStatus())) {
                line.setForeground(UIUtil.DANGER);
            } else {
                line.setForeground(UIUtil.WARNING);
            }
            line.setAlignmentX(LEFT_ALIGNMENT);
            line.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
            warningPanel.add(line);
            shown++;
        }
        if (shown == 0) {
            JLabel none = new JLabel("  All budgets are safely within spending limits.");
            none.setFont(UIUtil.normalFont());
            none.setForeground(UIUtil.muted());
            none.setAlignmentX(LEFT_ALIGNMENT);
            none.setBorder(BorderFactory.createEmptyBorder(6, 14, 14, 14));
            warningPanel.add(none);
        }
        warningPanel.revalidate();
    }

    // ==================================================================
    // Custom Bar Chart using Graphics2D
    // ==================================================================

    private static class CategoryChartPanel extends JPanel {

        private static final Color[] BAR_COLORS = {
            new Color(16, 185, 129),   // Emerald
            new Color(99, 102, 241),   // Indigo
            new Color(245, 158, 11),   // Amber
            new Color(244, 63, 94),    // Rose
            new Color(6, 182, 212),    // Cyan
            new Color(168, 85, 247),   // Purple
            new Color(59, 130, 246),   // Blue
            new Color(234, 88, 12)     // Orange
        };

        private Map<String, Double> data = new java.util.LinkedHashMap<String, Double>();

        public void setData(Map<String, Double> data) {
            this.data = data;
        }

        @Override
        public Color getBackground() {
            return UIUtil.card();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

            int width = getWidth() - 40;
            int height = getHeight() - 40;
            if (data.isEmpty() || width <= 0 || height <= 0) {
                g2.setColor(UIUtil.muted());
                g2.setFont(UIUtil.normalFont());
                g2.drawString("No expenses recorded for this month.", 28, getHeight() / 2);
                g2.dispose();
                return;
            }

            double max = 1;
            for (double value : data.values()) {
                if (value > max) {
                    max = value;
                }
            }

            int rows = data.size();
            int barHeight = Math.max(28, Math.min(44, (height - 10) / rows - 12));
            int gap = Math.max(6, (height - rows * barHeight) / (rows + 1));
            int y = gap + 10;
            int labelWidth = 170;
            int colorIdx = 0;

            for (Map.Entry<String, Double> entry : data.entrySet()) {
                String name = entry.getKey();
                double value = entry.getValue();
                int barWidth = (int) ((width - labelWidth - 130) * (value / max));

                // Category label
                g2.setColor(UIUtil.text());
                g2.setFont(UIUtil.boldFont());
                g2.drawString(name, 18, y + barHeight - 9);

                // Background track
                Color trackColor = UIUtil.isDark()
                        ? new Color(24, 24, 34) : new Color(235, 238, 246);
                g2.setColor(trackColor);
                g2.fillRoundRect(labelWidth + 10, y, width - labelWidth - 120, barHeight, 14, 14);

                // Colored bar
                Color barColor = BAR_COLORS[colorIdx % BAR_COLORS.length];
                colorIdx++;
                g2.setColor(barColor);
                g2.fillRoundRect(labelWidth + 10, y, Math.max(12, barWidth), barHeight, 14, 14);

                // Value text
                g2.setColor(UIUtil.text());
                g2.setFont(UIUtil.boldFont());
                g2.drawString(UIUtil.money(value),
                        labelWidth + width - labelWidth - 100, y + barHeight - 9);

                y += barHeight + gap;
            }
            g2.dispose();
        }
    }
}

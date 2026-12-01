package ui;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import db.Database;
import model.Budget;
import model.Category;
import model.User;

/**
 * Modal dialog to add or edit one monthly budget.
 * Styled with high-contrast Jet Black cards and large inputs.
 */
public class BudgetDialog extends JDialog {

    private final User user;
    private final Budget existing;

    private final JComboBox<Category> categoryBox = new JComboBox<Category>();
    private final JTextField amountField = new JTextField(14);
    private final JComboBox<String> monthBox;
    private final JComboBox<Integer> yearBox;

    private boolean saved = false;

    public BudgetDialog(java.awt.Frame owner, User user, int month, int year,
                        Budget existing) {
        super(owner, existing == null ? "Add Budget Limit" : "Edit Budget Limit",
                Dialog.ModalityType.APPLICATION_MODAL);
        this.user = user;
        this.existing = existing;

        monthBox = new JComboBox<String>(new String[] {
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        });
        yearBox = new JComboBox<Integer>(new Integer[] {
                2024, 2025, 2026, 2027, 2028
        });
        monthBox.setSelectedIndex(month - 1);
        yearBox.setSelectedItem(Integer.valueOf(year));

        buildUi();
        prefill();
        pack();
        setMinimumSize(new Dimension(500, 420));
        setLocationRelativeTo(owner);
    }

    private void buildUi() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(UIUtil.card());
        panel.setBorder(BorderFactory.createEmptyBorder(28, 32, 24, 32));

        JLabel title = new JLabel(existing == null ? "Set Monthly Budget" : "Edit Monthly Budget");
        title.setFont(UIUtil.headingFont());
        title.setForeground(UIUtil.text());
        panel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UIUtil.card());
        addField(form, 0, "Expense Category", categoryBox);
        addField(form, 1, "Monthly Spending Limit", amountField);
        addField(form, 2, "Month", monthBox);
        addField(form, 3, "Year", yearBox);
        panel.add(form, BorderLayout.CENTER);

        // Only expense categories can be budgeted
        try {
            List<Category> categories = Database.getCategories(Category.TYPE_EXPENSE);
            for (Category c : categories) {
                categoryBox.addItem(c);
            }
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }

        JButton save = UIUtil.button("Save Budget");
        save.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                save();
            }
        });
        JButton cancel = UIUtil.secondaryButton("Cancel");
        cancel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttons.setBackground(UIUtil.card());
        buttons.add(cancel);
        buttons.add(save);
        panel.add(buttons, BorderLayout.SOUTH);

        amountField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { save(); }
        });

        setContentPane(panel);
        getContentPane().setBackground(UIUtil.card());
    }

    private void prefill() {
        if (existing == null) {
            amountField.setText("");
            return;
        }
        for (int i = 0; i < categoryBox.getItemCount(); i++) {
            Category c = categoryBox.getItemAt(i);
            if (c.getCategoryId() == existing.getCategoryId()) {
                categoryBox.setSelectedIndex(i);
                break;
            }
        }
        amountField.setText(String.format("%.2f", existing.getAmount()));
        monthBox.setSelectedIndex(existing.getMonth() - 1);
        yearBox.setSelectedItem(Integer.valueOf(existing.getYear()));
    }

    private void save() {
        try {
            Category category = (Category) categoryBox.getSelectedItem();
            if (category == null) {
                UIUtil.error(this, "There are no expense categories yet. Please add one first.");
                return;
            }
            double amount = Double.parseDouble(amountField.getText().trim());
            if (amount <= 0) {
                UIUtil.error(this, "Budget amount must be greater than zero.");
                return;
            }
            int month = monthBox.getSelectedIndex() + 1;
            int year = (Integer) yearBox.getSelectedItem();

            if (existing == null) {
                Database.createBudget(user.getUserId(), category.getCategoryId(),
                        amount, month, year);
            } else {
                Database.updateBudget(existing.getBudgetId(),
                        category.getCategoryId(), amount, month, year);
            }
            saved = true;
            dispose();
        } catch (NumberFormatException e) {
            UIUtil.error(this, "Please enter a valid budget amount (e.g. 5000.00).");
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }
    }

    public boolean showDialog() {
        setVisible(true);
        return saved;
    }

    private void addField(JPanel panel, int row, String labelText,
                          java.awt.Component field) {
        GridBagConstraints label = new GridBagConstraints();
        label.gridx = 0;
        label.gridy = row;
        label.anchor = GridBagConstraints.WEST;
        label.insets = new Insets(8, 0, 8, 18);
        panel.add(UIUtil.label(labelText), label);

        field.setFont(UIUtil.normalFont());
        if (field instanceof JTextField) {
            ((JTextField) field).setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UIUtil.border(), 1),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        }

        GridBagConstraints value = new GridBagConstraints();
        value.gridx = 1;
        value.gridy = row;
        value.fill = GridBagConstraints.HORIZONTAL;
        value.weightx = 1;
        value.insets = new Insets(8, 0, 8, 0);
        panel.add(field, value);
    }
}

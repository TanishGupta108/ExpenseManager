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
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import db.Database;
import model.Category;
import model.Transaction;
import model.User;

/**
 * Modal dialog used to add or edit a transaction.
 * Styled with high-contrast Jet Black cards and large inputs.
 */
public class TransactionDialog extends JDialog {

    private final User user;
    private final Transaction existing;

    private final JComboBox<String> typeBox =
            new JComboBox<String>(new String[] { "Expense", "Income" });
    private final JComboBox<Category> categoryBox = new JComboBox<Category>();
    private final JTextField amountField = new JTextField(16);
    private final JTextField dateField = new JTextField(16);
    private final JComboBox<String> paymentBox;
    private final JTextField descriptionField = new JTextField(16);

    private boolean saved = false;

    public TransactionDialog(java.awt.Frame owner, User user, Transaction existing) {
        super(owner, existing == null ? "Add Transaction" : "Edit Transaction",
                Dialog.ModalityType.APPLICATION_MODAL);
        this.user = user;
        this.existing = existing;

        paymentBox = new JComboBox<String>(Database.getPaymentMethods());
        buildUi();
        prefill();
        pack();
        setMinimumSize(new Dimension(520, 480));
        setLocationRelativeTo(owner);
    }

    private void buildUi() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(UIUtil.card());
        panel.setBorder(BorderFactory.createEmptyBorder(28, 32, 24, 32));

        JLabel title = new JLabel(existing == null ? "New Transaction" : "Edit Transaction");
        title.setFont(UIUtil.headingFont());
        title.setForeground(UIUtil.text());
        panel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UIUtil.card());
        addField(form, 0, "Transaction Type", typeBox);
        addField(form, 1, "Category", categoryBox);
        addField(form, 2, "Amount (₹)", amountField);
        addField(form, 3, "Date (YYYY-MM-DD)", dateField);
        addField(form, 4, "Payment Method", paymentBox);
        addField(form, 5, "Description", descriptionField);
        panel.add(form, BorderLayout.CENTER);

        JButton save = UIUtil.button("Save Transaction");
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

        // Switching type reloads matching categories
        typeBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadCategories();
            }
        });
        loadCategories();

        amountField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { save(); }
        });

        setContentPane(panel);
        getContentPane().setBackground(UIUtil.card());
    }

    private void prefill() {
        if (existing == null) {
            typeBox.setSelectedItem("Expense");
            dateField.setText(LocalDate.now().toString());
            loadCategories();
            return;
        }
        typeBox.setSelectedItem(existing.isExpense() ? "Expense" : "Income");
        loadCategories();
        for (int i = 0; i < categoryBox.getItemCount(); i++) {
            Category c = (Category) categoryBox.getItemAt(i);
            if (c.getCategoryId() == existing.getCategoryId()) {
                categoryBox.setSelectedIndex(i);
                break;
            }
        }
        amountField.setText(String.format("%.2f", existing.getAmount()));
        dateField.setText(existing.getDate().toString());
        paymentBox.setSelectedItem(existing.getPaymentMethod());
        descriptionField.setText(existing.getDescription() == null
                ? "" : existing.getDescription());
    }

    private void loadCategories() {
        String typeName = (String) typeBox.getSelectedItem();
        String type = "Income".equals(typeName)
                ? Category.TYPE_INCOME : Category.TYPE_EXPENSE;
        try {
            categoryBox.removeAllItems();
            List<Category> categories = Database.getCategories(type);
            for (Category c : categories) {
                categoryBox.addItem(c);
            }
        } catch (Exception e) {
            UIUtil.error(this, UIUtil.friendlyMessage(e));
        }
    }

    private void save() {
        try {
            Category category = (Category) categoryBox.getSelectedItem();
            if (category == null) {
                UIUtil.error(this, "Please select or create a category first.");
                return;
            }
            double amount = Double.parseDouble(amountField.getText().trim());
            if (amount <= 0) {
                UIUtil.error(this, "Amount must be greater than zero.");
                return;
            }
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            String payment = (String) paymentBox.getSelectedItem();
            String description = descriptionField.getText().trim();
            String typeName = (String) typeBox.getSelectedItem();
            String type = "Income".equals(typeName)
                    ? Category.TYPE_INCOME : Category.TYPE_EXPENSE;

            if (existing == null) {
                Database.addTransaction(user.getUserId(), category.getCategoryId(),
                        amount, date, type, description, payment);
            } else {
                Database.updateTransaction(existing.getTransactionId(),
                        category.getCategoryId(), amount, date, type,
                        description, payment);
            }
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

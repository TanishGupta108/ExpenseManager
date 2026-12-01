package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import db.Database;
import model.User;

/**
 * Modern login and registration screen with full dark/light theme support.
 * Perfectly centered and full-width aligned components.
 */
public class LoginFrame extends JFrame {

    private static final String LOGIN = "login";
    private static final String REGISTER = "register";

    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);

    // login fields
    private final JTextField loginUsername = new JTextField();
    private final JPasswordField loginPassword = new JPasswordField();

    // registration fields
    private final JTextField regName = new JTextField();
    private final JTextField regEmail = new JTextField();
    private final JTextField regUsername = new JTextField();
    private final JPasswordField regPassword = new JPasswordField();
    private final JTextField regPhone = new JTextField();

    public LoginFrame() {
        setTitle("Expense Tracker — Sign In");
        setSize(580, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(UIUtil.background());

        // Placeholder hints
        loginUsername.putClientProperty("JTextField.placeholderText", "Username (e.g. admin)");
        loginPassword.putClientProperty("JTextField.placeholderText", "Password (e.g. admin123)");
        regName.putClientProperty("JTextField.placeholderText", "Your Full Name");
        regEmail.putClientProperty("JTextField.placeholderText", "email@example.com");
        regUsername.putClientProperty("JTextField.placeholderText", "Unique Username");
        regPassword.putClientProperty("JTextField.placeholderText", "Password (min 4 chars)");
        regPhone.putClientProperty("JTextField.placeholderText", "Phone number");

        cardPanel.setBackground(UIUtil.background());
        cardPanel.add(buildLoginPanel(), LOGIN);
        cardPanel.add(buildRegisterPanel(), REGISTER);
        add(cardPanel);
        cards.show(cardPanel, LOGIN);
    }

    private void rebuildUI() {
        getContentPane().setBackground(UIUtil.background());
        cardPanel.removeAll();
        cardPanel.setBackground(UIUtil.background());
        cardPanel.add(buildLoginPanel(), LOGIN);
        cardPanel.add(buildRegisterPanel(), REGISTER);
        cards.show(cardPanel, LOGIN);
        SwingUtilities.updateComponentTreeUI(this);
        revalidate();
        repaint();
    }

    // ==================================================================
    // Login side
    // ==================================================================

    private JPanel buildLoginPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UIUtil.background());
        outer.setBorder(BorderFactory.createEmptyBorder(24, 44, 32, 44));

        // Top bar with theme toggle
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topBar.setBackground(UIUtil.background());
        final JButton themeBtn = new JButton(UIUtil.isDark() ? "Light Mode" : "Dark Mode");
        themeBtn.setFont(UIUtil.boldSmallFont());
        themeBtn.setBackground(UIUtil.isDark() ? new Color(24, 24, 36) : new Color(226, 232, 240));
        themeBtn.setForeground(UIUtil.text());
        themeBtn.setFocusPainted(false);
        themeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        themeBtn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        themeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                UIUtil.setDarkTheme(!UIUtil.isDark());
                rebuildUI();
            }
        });
        topBar.add(themeBtn);
        outer.add(topBar, BorderLayout.NORTH);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UIUtil.card());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIUtil.border(), 1),
                BorderFactory.createEmptyBorder(32, 36, 32, 36)));

        // App Icon + Title
        JLabel icon = new JLabel("💰");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 46));
        icon.setAlignmentX(CENTER_ALIGNMENT);
        panel.add(icon);
        panel.add(Box.createVerticalStrut(6));

        JLabel title = new JLabel("Expense Tracker");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(UIUtil.PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(4));

        JLabel subtitle = new JLabel("Sign in to track your personal finances");
        subtitle.setFont(UIUtil.normalFont());
        subtitle.setForeground(UIUtil.muted());
        subtitle.setAlignmentX(CENTER_ALIGNMENT);
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(26));

        // Fields
        panel.add(fieldLabel("Username"));
        panel.add(Box.createVerticalStrut(6));
        styleField(loginUsername);
        panel.add(loginUsername);
        panel.add(Box.createVerticalStrut(16));

        panel.add(fieldLabel("Password"));
        panel.add(Box.createVerticalStrut(6));
        styleField(loginPassword);
        panel.add(loginPassword);
        panel.add(Box.createVerticalStrut(24));

        // Sign In button
        JButton loginButton = UIUtil.button("Sign In");
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        loginButton.setPreferredSize(new Dimension(Integer.MAX_VALUE, 52));
        loginButton.setAlignmentX(CENTER_ALIGNMENT);
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                doLogin();
            }
        });
        panel.add(loginButton);
        panel.add(Box.createVerticalStrut(12));

        // Quick Admin button
        JButton quickAdmin = UIUtil.secondaryButton("Quick Demo Login (admin / admin123)");
        quickAdmin.setFont(UIUtil.smallFont());
        quickAdmin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        quickAdmin.setPreferredSize(new Dimension(Integer.MAX_VALUE, 48));
        quickAdmin.setAlignmentX(CENTER_ALIGNMENT);
        quickAdmin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loginUsername.setText("admin");
                loginPassword.setText("admin123");
            }
        });
        panel.add(quickAdmin);
        panel.add(Box.createVerticalStrut(16));

        // Link to register
        JButton toRegister = linkButton("New here? Create an account");
        toRegister.setAlignmentX(CENTER_ALIGNMENT);
        toRegister.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearRegisterForm();
                cards.show(cardPanel, REGISTER);
            }
        });
        panel.add(toRegister);

        // Pressing Enter signs in
        loginUsername.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { doLogin(); }
        });
        loginPassword.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { doLogin(); }
        });

        outer.add(panel, BorderLayout.CENTER);
        return outer;
    }

    private void doLogin() {
        String username = loginUsername.getText().trim();
        String password = new String(loginPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            UIUtil.error(this, "Please enter both username and password.");
            return;
        }
        try {
            User user = Database.login(username, password);
            if (user == null) {
                UIUtil.error(this, "Invalid username or password.");
                return;
            }
            openMainWindow(user);
        } catch (Exception ex) {
            UIUtil.error(this, UIUtil.friendlyMessage(ex));
        }
    }

    // ==================================================================
    // Registration side
    // ==================================================================

    private JPanel buildRegisterPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UIUtil.background());
        outer.setBorder(BorderFactory.createEmptyBorder(24, 44, 28, 44));

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UIUtil.card());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIUtil.border(), 1),
                BorderFactory.createEmptyBorder(28, 36, 28, 36)));

        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UIUtil.PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(18));

        // Fields
        String[] labels = { "Full Name", "Email", "Username", "Password", "Phone" };
        JTextField[] fields = { regName, regEmail, regUsername, regPassword, regPhone };
        for (int i = 0; i < labels.length; i++) {
            panel.add(fieldLabel(labels[i]));
            panel.add(Box.createVerticalStrut(4));
            styleField(fields[i]);
            panel.add(fields[i]);
            panel.add(Box.createVerticalStrut(12));
        }
        panel.add(Box.createVerticalStrut(6));

        JButton registerButton = UIUtil.button("Register");
        registerButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        registerButton.setPreferredSize(new Dimension(Integer.MAX_VALUE, 52));
        registerButton.setAlignmentX(CENTER_ALIGNMENT);
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                doRegister();
            }
        });
        panel.add(registerButton);
        panel.add(Box.createVerticalStrut(12));

        JButton toLogin = linkButton("Already have an account? Sign in");
        toLogin.setAlignmentX(CENTER_ALIGNMENT);
        toLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cards.show(cardPanel, LOGIN);
            }
        });
        panel.add(toLogin);

        outer.add(panel, BorderLayout.CENTER);
        return outer;
    }

    private void doRegister() {
        try {
            User user = Database.register(
                    regName.getText().trim(),
                    regEmail.getText().trim(),
                    regUsername.getText().trim(),
                    new String(regPassword.getPassword()),
                    regPhone.getText().trim());
            UIUtil.info(this, "Account created! You are now signed in.");
            openMainWindow(user);
        } catch (Exception ex) {
            UIUtil.error(this, UIUtil.friendlyMessage(ex));
        }
    }

    private void clearRegisterForm() {
        regName.setText("");
        regEmail.setText("");
        regUsername.setText("");
        regPassword.setText("");
        regPhone.setText("");
    }

    // ==================================================================
    // Helpers
    // ==================================================================

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIUtil.boldFont());
        l.setForeground(UIUtil.text());
        l.setAlignmentX(CENTER_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        l.setHorizontalAlignment(JLabel.LEFT);
        return l;
    }

    private void styleField(JTextField field) {
        field.setFont(UIUtil.normalFont());
        field.setBackground(UIUtil.inputBg());
        field.setForeground(UIUtil.text());
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        field.setPreferredSize(new Dimension(Integer.MAX_VALUE, 52));
        field.setAlignmentX(CENTER_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIUtil.border(), 1),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
    }

    private JButton linkButton(String text) {
        JButton b = new JButton(text);
        b.setFont(UIUtil.boldSmallFont());
        b.setForeground(UIUtil.PRIMARY);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setHorizontalAlignment(JButton.CENTER);
        return b;
    }

    /** Swaps the login window for the main application window. */
    private void openMainWindow(User user) {
        dispose();
        MainFrame frame = new MainFrame(user);
        frame.setVisible(true);
    }
}

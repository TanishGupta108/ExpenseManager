package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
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
import javax.swing.SwingUtilities;

import model.User;

/**
 * The main application window shown after login.
 * Full-screen optimized, featuring:
 * - Jet-Black obsidian sidebar with modern glowing active pills
 * - Real-time cloud/local sync status indicator
 * - Instant theme toggle (Jet Black Obsidian vs Crisp White)
 * - Auto-maximized display on high-res monitors
 */
public class MainFrame extends JFrame {

    private final User user;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);

    private DashboardPanel dashboardPanel;
    private TransactionPanel transactionPanel;
    private BudgetPanel budgetPanel;
    private ReportPanel reportPanel;
    private AdminPanel adminPanel;

    private JButton dashboardButton;
    private JButton transactionButton;
    private JButton budgetButton;
    private JButton reportButton;
    private JButton adminButton;
    private String currentKey = "dashboard";
    private JPanel sidebarRef;
    private JButton themeToggleRef;

    public MainFrame(User user) {
        this.user = user;
        setTitle("Expense Tracker & Financial Manager — " + user.getName()
                + (user.isAdmin() ? " (Administrator)" : ""));
        setSize(1500, 950);
        setMinimumSize(new Dimension(1200, 800));
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Full-screen by default!
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIUtil.background());

        buildSidebar();
        buildContent();
        showPanel("dashboard");
    }

    // ==================================================================
    // Sidebar
    // ==================================================================

    private void buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UIUtil.sidebar());
        sidebar.setPreferredSize(new Dimension(310, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, UIUtil.border()),
                BorderFactory.createEmptyBorder(32, 22, 32, 22)));
        sidebarRef = sidebar;

        // ── Brand Header ──
        JLabel appTitle = new JLabel("ExpenseTracker");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        appTitle.setForeground(Color.WHITE);
        appTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(appTitle);

        JLabel appSub = new JLabel("Smart Money Management");
        appSub.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        appSub.setForeground(new Color(150, 165, 185));
        appSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(appSub);
        sidebar.add(Box.createVerticalStrut(20));

        // ── User Profile Card ──
        JPanel userCard = new JPanel();
        userCard.setLayout(new BoxLayout(userCard, BoxLayout.Y_AXIS));
        userCard.setBackground(new Color(18, 20, 30));
        userCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(38, 42, 60), 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        userCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        userCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JLabel userLabel = new JLabel(user.getName());
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        userLabel.setForeground(Color.WHITE);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        userCard.add(userLabel);
        userCard.add(Box.createVerticalStrut(4));

        boolean isCloud = dao.DBConnection.isMySQL();
        JLabel statusBadge = new JLabel(
                (user.isAdmin() ? "Admin  •  " : "Member  •  ")
                + (isCloud ? "Cloud Synced" : "SQLite Offline"));
        statusBadge.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statusBadge.setForeground(isCloud ? UIUtil.OK : UIUtil.WARNING);
        statusBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        userCard.add(statusBadge);

        sidebar.add(userCard);
        sidebar.add(Box.createVerticalStrut(28));

        // ── Navigation Section ──
        JLabel navHeader = new JLabel("MENU");
        navHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
        navHeader.setForeground(new Color(120, 135, 160));
        navHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(navHeader);
        sidebar.add(Box.createVerticalStrut(14));

        dashboardButton = navButton("Dashboard");
        transactionButton = navButton("Transactions");
        budgetButton = navButton("Budgets");
        reportButton = navButton("Reports");
        sidebar.add(dashboardButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(transactionButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(budgetButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(reportButton);

        // ── Admin Section (if admin) ──
        if (user.isAdmin()) {
            sidebar.add(Box.createVerticalStrut(24));
            JLabel adminHeader = new JLabel("ADMINISTRATION");
            adminHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
            adminHeader.setForeground(new Color(120, 135, 160));
            adminHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(adminHeader);
            sidebar.add(Box.createVerticalStrut(14));
            adminButton = navButton("Admin Console");
            sidebar.add(adminButton);
        }

        sidebar.add(Box.createVerticalGlue());

        // ── Theme Switcher ──
        themeToggleRef = new JButton(UIUtil.isDark() ? "Light Mode" : "Dark Mode");
        themeToggleRef.setFont(new Font("Segoe UI", Font.BOLD, 17));
        themeToggleRef.setBackground(UIUtil.isDark() ? new Color(24, 24, 38) : new Color(30, 41, 59));
        themeToggleRef.setForeground(new Color(230, 235, 245));
        themeToggleRef.setFocusPainted(false);
        themeToggleRef.setAlignmentX(Component.LEFT_ALIGNMENT);
        themeToggleRef.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        themeToggleRef.setPreferredSize(new Dimension(Integer.MAX_VALUE, 52));
        themeToggleRef.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        themeToggleRef.setOpaque(true);
        themeToggleRef.setCursor(new Cursor(Cursor.HAND_CURSOR));
        themeToggleRef.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleTheme();
            }
        });
        sidebar.add(themeToggleRef);
        sidebar.add(Box.createVerticalStrut(12));

        // ── Logout Button ──
        JButton logout = new JButton("Sign Out");
        logout.setFont(new Font("Segoe UI", Font.BOLD, 17));
        logout.setBackground(new Color(45, 55, 72));
        logout.setForeground(Color.WHITE);
        logout.setFocusPainted(false);
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        logout.setPreferredSize(new Dimension(Integer.MAX_VALUE, 52));
        logout.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        logout.setOpaque(true);
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });
        sidebar.add(logout);

        add(sidebar, BorderLayout.WEST);
    }

    private void toggleTheme() {
        boolean newDark = !UIUtil.isDark();
        UIUtil.setDarkTheme(newDark);

        themeToggleRef.setText(newDark ? "Light Mode" : "Dark Mode");
        themeToggleRef.setBackground(newDark ? new Color(24, 24, 38) : new Color(30, 41, 59));

        // Update main container
        getContentPane().setBackground(UIUtil.background());
        sidebarRef.setBackground(UIUtil.sidebar());
        sidebarRef.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, UIUtil.border()),
                BorderFactory.createEmptyBorder(32, 22, 32, 22)));

        rebuildPanels();
        SwingUtilities.updateComponentTreeUI(MainFrame.this);
        showPanel(currentKey);
        revalidate();
        repaint();
    }

    private JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 18));
        b.setBackground(UIUtil.sidebar());
        b.setForeground(new Color(210, 220, 235));
        b.setFocusPainted(false);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        b.setPreferredSize(new Dimension(Integer.MAX_VALUE, 54));
        b.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);

        final String lower = text.toLowerCase();
        final String key = lower.contains("admin") ? "admin"
                : lower.contains("transaction") ? "transactions"
                : lower.contains("budget") ? "budgets"
                : lower.contains("report") ? "reports"
                : "dashboard";
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                currentKey = key;
                showPanel(key);
            }
        });
        return b;
    }

    private void markActive(JButton active) {
        JButton[] all = { dashboardButton, transactionButton, budgetButton,
                          reportButton, adminButton };
        for (JButton b : all) {
            if (b == null) {
                continue;
            }
            boolean isActive = (b == active);
            b.setBackground(isActive ? UIUtil.PRIMARY : UIUtil.sidebar());
            b.setForeground(isActive ? Color.WHITE : new Color(210, 220, 235));
        }
    }

    // ==================================================================
    // Content area
    // ==================================================================

    private void buildContent() {
        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            public Color getBackground() {
                return UIUtil.background();
            }
        };
        wrapper.setBackground(UIUtil.background());

        rebuildPanels();

        wrapper.add(content, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);
    }

    private void rebuildPanels() {
        content.removeAll();
        content.setOpaque(false);
        content.setBackground(UIUtil.background());

        dashboardPanel = new DashboardPanel(this, user);
        transactionPanel = new TransactionPanel(this, user);
        budgetPanel = new BudgetPanel(this, user);
        reportPanel = new ReportPanel(this, user);

        content.add(wrap(dashboardPanel), "dashboard");
        content.add(wrap(transactionPanel), "transactions");
        content.add(wrap(budgetPanel), "budgets");
        content.add(wrap(reportPanel), "reports");

        if (user.isAdmin()) {
            adminPanel = new AdminPanel(this, user);
            content.add(wrap(adminPanel), "admin");
        }
    }

    /** Wraps each panel with spacious full-screen breathing room. */
    private JPanel wrap(Component panel) {
        JPanel holder = new JPanel(new BorderLayout()) {
            @Override
            public Color getBackground() {
                return UIUtil.background();
            }
        };
        holder.setBackground(UIUtil.background());
        holder.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        holder.add(panel, BorderLayout.CENTER);
        return holder;
    }

    /** Shows a panel by name and refreshes its data. */
    public void showPanel(String key) {
        this.currentKey = key;
        if ("dashboard".equals(key)) {
            dashboardPanel.refresh();
            markActive(dashboardButton);
        } else if ("transactions".equals(key)) {
            transactionPanel.refresh();
            markActive(transactionButton);
        } else if ("budgets".equals(key)) {
            budgetPanel.refresh();
            markActive(budgetButton);
        } else if ("reports".equals(key)) {
            reportPanel.refresh();
            markActive(reportButton);
        } else if ("admin".equals(key) && adminPanel != null) {
            adminPanel.refresh();
            markActive(adminButton);
        }
        cards.show(content, key);
    }

    private void logout() {
        dispose();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
}

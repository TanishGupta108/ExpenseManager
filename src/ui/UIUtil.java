package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import util.CurrencyUtil;

/**
 * Ultra-Premium Design System & Theme Engine.
 *
 * Featuring:
 * - Pure Pitch-Black Jet Black Dark Mode (#000000)
 * - Vivid high-contrast neon accents (Cyber Emerald, Vivid Coral, Electric Indigo, Bright Amber)
 * - Large, crisp, commanding typography optimized for full-screen / maximized displays
 * - 60px spacious table rows with alternating obsidian rows and crystal clear fonts
 * - Bulletproof cell and component styling guaranteeing zero washed-out grey or invisible text
 */
public final class UIUtil {

    private static boolean darkTheme = false;

    // ─────────────── Vibrant Modern Accents ───────────────
    public static final Color ACCENT_INDIGO  = new Color(129, 140, 248);  // Electric Indigo #818CF8
    public static final Color ACCENT_EMERALD = new Color(52, 211, 153);   // Cyber Emerald #34D399
    public static final Color ACCENT_ROSE    = new Color(251, 113, 133);  // Vivid Coral/Rose #FB7185
    public static final Color ACCENT_AMBER   = new Color(251, 191, 36);   // Bright Amber Gold #FBBF24
    public static final Color ACCENT_BLUE    = new Color(56, 189, 248);   // Neon Sky Blue #38BDF8
    public static final Color ACCENT_PURPLE  = new Color(192, 132, 252);  // Electric Purple #C084FC

    public static Color PRIMARY      = ACCENT_INDIGO;
    public static Color OK           = ACCENT_EMERALD;
    public static Color DANGER       = ACCENT_ROSE;
    public static Color WARNING      = ACCENT_AMBER;
    public static Color INFO         = ACCENT_BLUE;

    // ─────────────── Theme-Dependent Dynamic Tokens ───────────────
    public static Color BACKGROUND      = new Color(245, 246, 250);
    public static Color CARD            = Color.WHITE;
    public static Color TEXT            = new Color(15, 23, 42);
    public static Color MUTED           = new Color(100, 116, 139);
    public static Color BORDER          = new Color(226, 232, 240);
    public static Color SIDEBAR         = new Color(15, 23, 42);
    public static Color INPUT_BG        = Color.WHITE;
    public static Color TABLE_HEADER_BG = new Color(238, 242, 248);
    public static Color TABLE_ALT_ROW   = new Color(248, 250, 253);

    static {
        applyThemeTokens(false);
    }

    private UIUtil() {
    }

    // ════════════════ Theme Engine ════════════════

    public static boolean isDark() {
        return darkTheme;
    }

    /**
     * Switches the entire app between Jet-Black Dark and Crisp Light mode.
     * Applies FlatLaf theme + custom overrides forcefully.
     */
    public static void setDarkTheme(boolean dark) {
        darkTheme = dark;
        applyThemeTokens(dark);
        try {
            if (dark) {
                com.formdev.flatlaf.FlatDarkLaf.setup();
            } else {
                com.formdev.flatlaf.FlatLightLaf.setup();
            }
            configureFlatLafProperties();
            com.formdev.flatlaf.FlatLaf.updateUI();
        } catch (Throwable ignored) {
        }
    }

    /**
     * PURE JET-BLACK Dark Mode (deepest pitch black #000000, obsidian cards #0C0C12, pure white text #FFFFFF).
     * Crisp High-Contrast Light Mode (clean slate #0F172A on pure white cards).
     */
    private static void applyThemeTokens(boolean dark) {
        if (dark) {
            // ── TRUE JET-BLACK OBSIDIAN DARK MODE ──
            BACKGROUND      = new Color(0, 0, 0);          // Pitch Black #000000
            CARD            = new Color(12, 12, 16);       // Deep Obsidian #0C0C10
            TEXT            = new Color(255, 255, 255);    // Pure Brilliant White #FFFFFF
            MUTED           = new Color(165, 175, 195);    // High-legibility silver/slate #A5AFC3
            BORDER          = new Color(34, 34, 46);       // Crisp dark border #22222E
            SIDEBAR         = new Color(6, 6, 9);          // True Jet Black sidebar #060609
            INPUT_BG        = new Color(16, 16, 23);       // Sleek input background #101017
            TABLE_HEADER_BG = new Color(8, 8, 12);         // Jet black table header #08080C
            TABLE_ALT_ROW   = new Color(18, 18, 24);       // Alternating obsidian row #121218

            PRIMARY         = new Color(129, 140, 248);    // Vivid Electric Indigo
            OK              = new Color(52, 211, 153);     // Cyber Emerald
            DANGER          = new Color(251, 113, 133);    // Vivid Coral
            WARNING         = new Color(251, 191, 36);     // Bright Amber
            INFO            = new Color(56, 189, 248);     // Neon Sky Blue
        } else {
            // ── CRISP HIGH-CONTRAST LIGHT MODE ──
            BACKGROUND      = new Color(245, 246, 250);    // Soft pearl background
            CARD            = Color.WHITE;                  // Pure white cards
            TEXT            = new Color(15, 23, 42);        // Pitch dark slate-900
            MUTED           = new Color(80, 95, 120);       // Slate-600 subtitle
            BORDER          = new Color(224, 230, 240);     // Clean border
            SIDEBAR         = new Color(15, 23, 42);        // Deep navy sidebar
            INPUT_BG        = Color.WHITE;
            TABLE_HEADER_BG = new Color(238, 242, 248);
            TABLE_ALT_ROW   = new Color(248, 250, 253);

            PRIMARY         = new Color(99, 102, 241);      // Deep Indigo
            OK              = new Color(16, 185, 129);     // Emerald
            DANGER          = new Color(244, 63, 94);      // Rose
            WARNING         = new Color(234, 138, 0);      // Warm Amber
            INFO            = new Color(37, 99, 235);      // Royal Blue
        }
    }

    /**
     * Injects every Swing component property with our jet black colors and large fonts.
     */
    public static void configureFlatLafProperties() {
        Font normal   = normalFont();
        Font bold     = boldFont();
        Font heading  = headingFont();
        Font title    = titleFont();

        // ── Global Large Typography ──
        UIManager.put("defaultFont", normal);
        UIManager.put("Label.font", normal);
        UIManager.put("Button.font", bold);
        UIManager.put("Table.font", normal);
        UIManager.put("TableHeader.font", heading);
        UIManager.put("TextField.font", normal);
        UIManager.put("PasswordField.font", normal);
        UIManager.put("ComboBox.font", normal);
        UIManager.put("TabbedPane.font", bold);
        UIManager.put("TitledBorder.font", bold);
        UIManager.put("CheckBox.font", normal);
        UIManager.put("RadioButton.font", normal);
        UIManager.put("MenuItem.font", normal);
        UIManager.put("Menu.font", bold);
        UIManager.put("List.font", normal);
        UIManager.put("Tree.font", normal);
        UIManager.put("ToolTip.font", normal);
        UIManager.put("OptionPane.messageFont", normal);
        UIManager.put("OptionPane.buttonFont", bold);

        // ── Modern Rounded Corners & Dimensions ──
        UIManager.put("Button.arc", 18);
        UIManager.put("Component.arc", 16);
        UIManager.put("TextComponent.arc", 16);
        UIManager.put("ProgressBar.arc", 16);
        UIManager.put("CheckBox.arc", 8);

        // ── Spacious Table Dimensions for Full-Screen ──
        UIManager.put("Table.rowHeight", 60);
        UIManager.put("TableHeader.height", 56);

        // ── Focus Ring ──
        UIManager.put("Component.focusWidth", 2);
        UIManager.put("Component.focusColor", PRIMARY);

        // ── Active Theme Colors ──
        Color bg = BACKGROUND;
        Color cardBg = CARD;
        Color fg = TEXT;
        Color mutedFg = MUTED;
        Color borderColor = BORDER;
        Color inputBg = INPUT_BG;

        // Root & Panels (Pure Jet Black in dark mode, NEVER washed out grey)
        UIManager.put("RootPane.background", bg);
        UIManager.put("Panel.background", bg);
        UIManager.put("Panel.foreground", fg);

        // Labels
        UIManager.put("Label.foreground", fg);
        UIManager.put("Label.disabledForeground", mutedFg);

        // Tables
        UIManager.put("Table.background", cardBg);
        UIManager.put("Table.foreground", fg);
        UIManager.put("Table.gridColor", borderColor);
        UIManager.put("Table.selectionBackground", PRIMARY);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("TableHeader.background", TABLE_HEADER_BG);
        UIManager.put("TableHeader.foreground", fg);
        UIManager.put("TableHeader.separatorColor", borderColor);
        UIManager.put("TableHeader.bottomSeparatorColor", borderColor);
        UIManager.put("Table.alternateRowColor", TABLE_ALT_ROW);

        // Inputs & Text fields
        UIManager.put("TextField.background", inputBg);
        UIManager.put("TextField.foreground", fg);
        UIManager.put("TextField.placeholderForeground", mutedFg);
        UIManager.put("TextField.caretForeground", fg);
        UIManager.put("TextField.selectionBackground", PRIMARY);
        UIManager.put("TextField.selectionForeground", Color.WHITE);

        UIManager.put("PasswordField.background", inputBg);
        UIManager.put("PasswordField.foreground", fg);
        UIManager.put("PasswordField.placeholderForeground", mutedFg);
        UIManager.put("PasswordField.caretForeground", fg);
        UIManager.put("PasswordField.selectionBackground", PRIMARY);
        UIManager.put("PasswordField.selectionForeground", Color.WHITE);

        // ComboBox & Dropdown popups
        UIManager.put("ComboBox.background", inputBg);
        UIManager.put("ComboBox.foreground", fg);
        UIManager.put("ComboBox.buttonBackground", darkTheme ? new Color(24, 24, 34) : new Color(235, 238, 246));
        UIManager.put("ComboBox.selectionBackground", PRIMARY);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("ComboBox.popup.background", cardBg);

        // Buttons
        UIManager.put("Button.background", darkTheme ? new Color(24, 24, 36) : new Color(232, 236, 244));
        UIManager.put("Button.foreground", fg);
        UIManager.put("Button.hoverBackground", darkTheme ? new Color(36, 36, 52) : new Color(220, 226, 238));

        // ScrollPane & ScrollBar
        UIManager.put("ScrollPane.background", bg);
        UIManager.put("Viewport.background", cardBg);
        UIManager.put("ScrollBar.track", darkTheme ? new Color(6, 6, 9) : new Color(240, 242, 248));
        UIManager.put("ScrollBar.thumb", darkTheme ? new Color(42, 42, 60) : new Color(190, 200, 212));
        UIManager.put("ScrollBar.width", 14);

        // TabbedPane
        UIManager.put("TabbedPane.background", bg);
        UIManager.put("TabbedPane.foreground", fg);
        UIManager.put("TabbedPane.selectedBackground", cardBg);
        UIManager.put("TabbedPane.selectedForeground", fg);
        UIManager.put("TabbedPane.underlineColor", PRIMARY);
        UIManager.put("TabbedPane.contentAreaColor", cardBg);
        UIManager.put("TabbedPane.hoverColor", darkTheme ? new Color(22, 22, 32) : new Color(230, 235, 245));

        // OptionPane & Dialogs
        UIManager.put("OptionPane.background", cardBg);
        UIManager.put("OptionPane.messageForeground", fg);
        UIManager.put("Dialog.background", cardBg);

        // Tooltip
        UIManager.put("ToolTip.background", darkTheme ? new Color(22, 22, 32) : new Color(250, 251, 254));
        UIManager.put("ToolTip.foreground", fg);

        // SplitPane
        UIManager.put("SplitPane.background", bg);
        UIManager.put("SplitPaneDivider.draggingColor", PRIMARY);

        // List & Popups
        UIManager.put("List.background", cardBg);
        UIManager.put("List.foreground", fg);
        UIManager.put("List.selectionBackground", PRIMARY);
        UIManager.put("List.selectionForeground", Color.WHITE);

        UIManager.put("PopupMenu.background", cardBg);
        UIManager.put("PopupMenu.foreground", fg);
        UIManager.put("PopupMenu.borderColor", borderColor);
        UIManager.put("MenuItem.background", cardBg);
        UIManager.put("MenuItem.foreground", fg);
        UIManager.put("MenuItem.selectionBackground", PRIMARY);
        UIManager.put("MenuItem.selectionForeground", Color.WHITE);
    }

    // ════════════════ Color Accessors ════════════════

    public static Color background() {
        return BACKGROUND;
    }

    public static Color card() {
        return CARD;
    }

    public static Color text() {
        return TEXT;
    }

    public static Color muted() {
        return MUTED;
    }

    public static Color border() {
        return BORDER;
    }

    public static Color sidebar() {
        return SIDEBAR;
    }

    public static Color inputBg() {
        return INPUT_BG;
    }

    // ════════════════ LARGE Full-Screen Typography ════════════════

    /** 38pt Bold — commanding page titles like "Dashboard Overview", "Transactions" */
    public static Font titleFont() {
        return new Font("Segoe UI", Font.BOLD, 38);
    }

    /** 26pt Bold — section headings and dialog titles */
    public static Font headingFont() {
        return new Font("Segoe UI", Font.BOLD, 26);
    }

    /** 19pt Plain — clear, comfortable, large body text for full-screen readability */
    public static Font normalFont() {
        return new Font("Segoe UI", Font.PLAIN, 19);
    }

    /** 19pt Bold — for buttons, form labels, emphasized text */
    public static Font boldFont() {
        return new Font("Segoe UI", Font.BOLD, 19);
    }

    /** 16pt Plain — for subtitles, captions, timestamps */
    public static Font smallFont() {
        return new Font("Segoe UI", Font.PLAIN, 16);
    }

    /** 16pt Bold — for badges, status indicators, small pills */
    public static Font boldSmallFont() {
        return new Font("Segoe UI", Font.BOLD, 16);
    }

    /** 46pt Bold — massive, breathtaking KPI numbers on summary cards */
    public static Font statNumberFont() {
        return new Font("Segoe UI", Font.BOLD, 46);
    }

    // ════════════════ Widget Helpers ════════════════

    /** Field/section label with bold font and theme text color. */
    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(boldFont());
        l.setForeground(text());
        return l;
    }

    /** Primary action button — large 19pt bold with generous padding and hand cursor. */
    public static JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(boldFont());
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(15, 28, 15, 28));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    /** Secondary/neutral button with clean border and active theme text color. */
    public static JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(boldFont());
        b.setBackground(isDark() ? new Color(26, 26, 38) : new Color(226, 232, 240));
        b.setForeground(text());
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(15, 26, 15, 26));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    /** Red danger button for destructive actions. */
    public static JButton dangerButton(String text) {
        JButton b = new JButton(text);
        b.setFont(boldFont());
        b.setBackground(DANGER);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(15, 26, 15, 26));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    /**
     * Builds a premium styled table: 60px tall rows, 19pt font,
     * alternating obsidian row colors, and vibrant indigo selection highlight.
     */
    public static JTable table(String[] columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        styleTable(table);
        return table;
    }

    /**
     * Applies full-screen styling and bulletproof cell rendering to any JTable.
     */
    public static void styleTable(JTable table) {
        table.setFont(normalFont());
        table.setRowHeight(60);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setBackground(card());
        table.setForeground(text());

        // Header
        table.getTableHeader().setFont(boldFont());
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 56));
        table.getTableHeader().setBackground(isDark() ? TABLE_HEADER_BG : new Color(238, 242, 248));
        table.getTableHeader().setForeground(text());

        table.setSelectionBackground(PRIMARY);
        table.setSelectionForeground(Color.WHITE);

        // Universal Custom Cell Renderer guaranteeing 100% proper colors
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    c.setBackground(PRIMARY);
                    c.setForeground(Color.WHITE);
                } else {
                    if (isDark()) {
                        c.setBackground(row % 2 == 0
                                ? new Color(12, 12, 16)    // Jet Obsidian Card
                                : new Color(18, 18, 24));   // Alternating Obsidian Row
                        c.setForeground(Color.WHITE);       // Pure crisp white text
                    } else {
                        c.setBackground(row % 2 == 0
                                ? Color.WHITE
                                : new Color(248, 250, 253));
                        c.setForeground(new Color(15, 23, 42)); // Jet dark text
                    }
                }
                setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    /** Wraps a component in a scroll pane with themed border and matching viewport. */
    public static JScrollPane scroll(Component component) {
        JScrollPane pane = new JScrollPane(component);
        pane.setBorder(BorderFactory.createLineBorder(border(), 1));
        pane.getViewport().setBackground(card());
        pane.setBackground(card());
        return pane;
    }

    // ════════════════ Dialogs & Messages ════════════════

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Expense Tracker",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Expense Tracker",
                JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Expense Tracker",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE)
                == JOptionPane.YES_OPTION;
    }

    // ════════════════ Currency Formatting ════════════════

    public static String money(double amount) {
        return CurrencyUtil.format(amount);
    }

    public static String money(BigDecimal amount) {
        return CurrencyUtil.format(amount);
    }

    public static String friendlyMessage(Exception e) {
        String msg = e.getMessage();
        if (msg == null || msg.trim().isEmpty()) {
            return "Something went wrong. Please try again.";
        }
        if (msg.contains("UNIQUE constraint failed: users.username")) {
            return "That username is already taken.";
        }
        if (msg.contains("UNIQUE constraint failed: users.email")) {
            return "That email is already registered.";
        }
        if (msg.contains("UNIQUE constraint failed")) {
            return "That entry already exists.";
        }
        return msg;
    }
}

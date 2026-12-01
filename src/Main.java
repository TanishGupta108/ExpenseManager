import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import db.Database;
import ui.LoginFrame;

/**
 * Entry point of the Modern Expense Tracker & Budget Management System.
 *
 * 1. Initializes the modern FlatLaf theme (IntelliJ Look and Feel).
 * 2. Forces our premium design tokens (large fonts, high-contrast colors).
 * 3. Connects to the Database (Cloud MySQL with automatic SQLite fallback).
 * 4. Launches the modern Login window.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        // ── Step 1: Set up Jet-Black Obsidian Dark Theme ──
        try {
            com.formdev.flatlaf.FlatDarkLaf.setup();
            ui.UIUtil.setDarkTheme(true);
            ui.UIUtil.configureFlatLafProperties();
            com.formdev.flatlaf.FlatLaf.updateUI();
        } catch (Throwable t) {
            // Fallback: system look and feel
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }

        // ── Step 2: Initialize database ──
        try {
            Database.init();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Database initialization error:\n" + e.getMessage(),
                    "Expense Tracker", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // ── Step 3: Launch the login window ──
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
}

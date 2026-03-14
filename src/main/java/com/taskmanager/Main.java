package com.taskmanager;

import com.taskmanager.ui.MainFrame;

import javax.swing.*;
import java.awt.Color;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Main {

    public static void main(String[] args) {
        setupLogging();
        Logger.getLogger("").info("Smart Task Manager starting...");

        SwingUtilities.invokeLater(() -> {
            try {
                // Use cross-platform L&F so our custom colors are not overridden
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                Logger.getLogger(Main.class.getName())
                        .warning("Could not set look-and-feel: " + e.getMessage());
            }

            // ── Global dark theme overrides ──────────────────────────
            Color BG_DARK    = new Color(18, 18, 28);
            Color BG_PANEL   = new Color(26, 26, 40);
            Color BG_CARD    = new Color(34, 34, 52);
            Color TEXT_PRIMARY = new Color(220, 225, 240);
            Color TEXT_MUTED   = new Color(120, 130, 160);
            Color ACCENT_BLUE  = new Color(64, 156, 255);
            Color BORDER      = new Color(50, 55, 80);

            // Tabs
            UIManager.put("TabbedPane.background",           BG_CARD);
            UIManager.put("TabbedPane.foreground",           TEXT_PRIMARY);
            UIManager.put("TabbedPane.selected",             BG_PANEL);
            UIManager.put("TabbedPane.selectedForeground",   TEXT_PRIMARY);
            UIManager.put("TabbedPane.unselectedForeground", TEXT_MUTED);
            UIManager.put("TabbedPane.contentAreaColor",     BG_CARD);
            UIManager.put("TabbedPane.light",                BORDER);
            UIManager.put("TabbedPane.highlight",            BG_PANEL);
            UIManager.put("TabbedPane.shadow",               BG_DARK);
            UIManager.put("TabbedPane.darkShadow",           BG_DARK);

            // ComboBox (Priority dropdown)
            UIManager.put("ComboBox.background",             BG_DARK);
            UIManager.put("ComboBox.foreground",             TEXT_PRIMARY);
            UIManager.put("ComboBox.selectionBackground",    ACCENT_BLUE);
            UIManager.put("ComboBox.selectionForeground",    Color.WHITE);
            UIManager.put("ComboBox.buttonBackground",       BG_DARK);
            UIManager.put("ComboBox.buttonShadow",           BORDER);
            UIManager.put("ComboBox.buttonDarkShadow",       BG_DARK);
            UIManager.put("ComboBox.buttonHighlight",        BG_PANEL);

            // Scroll bars
            UIManager.put("ScrollBar.background",            BG_CARD);
            UIManager.put("ScrollBar.thumb",                 BORDER);
            UIManager.put("ScrollBar.track",                 BG_DARK);

            // Text fields
            UIManager.put("TextField.background",            BG_DARK);
            UIManager.put("TextField.foreground",            TEXT_PRIMARY);
            UIManager.put("TextField.caretForeground",       ACCENT_BLUE);
            UIManager.put("TextField.selectionBackground",   ACCENT_BLUE);
            UIManager.put("TextArea.background",             BG_DARK);
            UIManager.put("TextArea.foreground",             TEXT_PRIMARY);
            UIManager.put("TextArea.caretForeground",        ACCENT_BLUE);

            // Panels and general backgrounds
            UIManager.put("Panel.background",                BG_DARK);
            UIManager.put("Label.foreground",                TEXT_PRIMARY);
            UIManager.put("CheckBox.background",             BG_CARD);
            UIManager.put("CheckBox.foreground",             TEXT_MUTED);

            // Option pane (popup dialogs)
            UIManager.put("OptionPane.background",           BG_PANEL);
            UIManager.put("OptionPane.messageForeground",    TEXT_PRIMARY);
            UIManager.put("Button.background",               BG_CARD);
            UIManager.put("Button.foreground",               TEXT_PRIMARY);

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }

    private static void setupLogging() {
        try {
            Logger rootLogger = Logger.getLogger("");
            for (var handler : rootLogger.getHandlers()) {
                rootLogger.removeHandler(handler);
            }
            FileHandler fileHandler = new FileHandler("app.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            rootLogger.addHandler(fileHandler);

            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setFormatter(new SimpleFormatter());
            rootLogger.addHandler(consoleHandler);

        } catch (Exception e) {
            System.err.println("Logging setup failed: " + e.getMessage());
        }
    }
}
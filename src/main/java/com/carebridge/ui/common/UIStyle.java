package com.carebridge.ui.common;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

/** Colors, fonts and small factory methods so every screen looks consistent. */
public final class UIStyle {

    public static final Color PRIMARY = new Color(0x0E7C7B);   // clinical teal
    public static final Color HEADER = new Color(0x0B3B3C);    // deep teal for the top bar
    public static final Color SUCCESS = new Color(0x2E8B57);
    public static final Color DANGER = new Color(0xC0392B);
    public static final Color WARNING = new Color(0xD68910);
    public static final Color NEUTRAL = new Color(0x5D6D7E);
    public static final Color INFO = new Color(0x2471A3);

    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 20);
    public static final Font SUBTITLE_FONT = new Font("SansSerif", Font.PLAIN, 13);

    private UIStyle() {
    }

    /** Uses FlatLaf when available (added in pom.xml), otherwise falls back to Nimbus. */
    public static void installLookAndFeel() {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception flatLafMissing) {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception ignored) {
                // keep the default look and feel
            }
        }
        UIManager.put("Table.rowHeight", 26);
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
    }

    public static JButton button(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /** A page header: a title with a one-line explanation under it. */
    public static JPanel header(String title, String subtitle) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(4, 2, 8, 2));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(HEADER);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(SUBTITLE_FONT);
        subtitleLabel.setForeground(NEUTRAL);
        panel.add(titleLabel);
        panel.add(subtitleLabel);
        return panel;
    }
}

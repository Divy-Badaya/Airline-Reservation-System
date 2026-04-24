package com.airline.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Utility class providing shared UI constants, colors, fonts, and factory methods
 * for creating consistently styled Swing components across the application.
 */
public class UIUtils {

    // ─── Color Palette (Dark Theme) ───────────────────────────────────────────
    public static final Color BG_DARK       = new Color(0x12, 0x12, 0x1A);   // #12121A - deepest background
    public static final Color BG_MEDIUM     = new Color(0x1A, 0x1A, 0x2E);   // #1A1A2E - panel background
    public static final Color BG_LIGHT      = new Color(0x16, 0x21, 0x3E);   // #16213E - card / input background
    public static final Color BG_CARD       = new Color(0x1E, 0x29, 0x4A);   // #1E294A - elevated card
    public static final Color ACCENT        = new Color(0xE9, 0x45, 0x60);   // #E94560 - primary accent (red-pink)
    public static final Color ACCENT_HOVER  = new Color(0xFF, 0x55, 0x72);   // #FF5572 - accent hover
    public static final Color ACCENT_BLUE   = new Color(0x00, 0xB4, 0xD8);   // #00B4D8 - secondary accent (sky blue)
    public static final Color SUCCESS       = new Color(0x06, 0xD6, 0xA0);   // #06D6A0 - green success
    public static final Color WARNING       = new Color(0xFF, 0xD1, 0x66);   // #FFD166 - yellow warning
    public static final Color DANGER        = new Color(0xEF, 0x47, 0x6F);   // #EF476F - red danger
    public static final Color TEXT_PRIMARY  = new Color(0xEA, 0xEA, 0xEA);   // #EAEAEA - primary text
    public static final Color TEXT_SECONDARY= new Color(0x8A, 0x8A, 0xA0);   // #8A8AA0 - muted text
    public static final Color TEXT_DIM      = new Color(0x5A, 0x5A, 0x72);   // #5A5A72 - dim text
    public static final Color BORDER        = new Color(0x2A, 0x2A, 0x45);   // #2A2A45 - subtle border
    public static final Color SEAT_AVAILABLE= new Color(0x06, 0xD6, 0xA0);   // green
    public static final Color SEAT_BOOKED   = new Color(0xEF, 0x47, 0x6F);   // red
    public static final Color SEAT_SELECTED = new Color(0x00, 0xB4, 0xD8);   // blue

    // ─── Fonts ────────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE     = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_SUBTITLE  = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_HEADING   = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY      = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL     = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON    = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_TABLE     = new Font("Segoe UI", Font.PLAIN, 13);

    // ─── Dimensions ──────────────────────────────────────────────────────────
    public static final int PADDING = 20;
    public static final int PADDING_SM = 10;
    public static final Dimension BUTTON_SIZE = new Dimension(180, 42);
    public static final Dimension FIELD_SIZE  = new Dimension(280, 38);

    // ─── Private Constructor ─────────────────────────────────────────────────
    private UIUtils() {}

    // ═══════════════════════════════════════════════════════════════════════════
    //  Factory Methods — Styled Components
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Creates a styled JButton with the accent color scheme.
     */
    public static JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setBackground(ACCENT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(BUTTON_SIZE);
        button.setOpaque(true);

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(ACCENT_HOVER);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(ACCENT);
            }
        });

        return button;
    }

    /**
     * Creates a styled secondary button (blue accent).
     */
    public static JButton createSecondaryButton(String text) {
        JButton button = createStyledButton(text);
        button.setBackground(ACCENT_BLUE);
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(ACCENT_BLUE.brighter());
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(ACCENT_BLUE);
            }
        });
        return button;
    }

    /**
     * Creates a styled danger button (red).
     */
    public static JButton createDangerButton(String text) {
        JButton button = createStyledButton(text);
        button.setBackground(DANGER);
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(DANGER.brighter());
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(DANGER);
            }
        });
        return button;
    }

    /**
     * Creates a styled text field with dark theme.
     */
    public static JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_LIGHT);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setPreferredSize(FIELD_SIZE);
        return field;
    }

    /**
     * Creates a styled password field with dark theme.
     */
    public static JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_LIGHT);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setPreferredSize(FIELD_SIZE);
        return field;
    }

    /**
     * Creates a styled JComboBox with dark theme.
     */
    public static <T> JComboBox<T> createStyledComboBox(T[] items) {
        JComboBox<T> comboBox = new JComboBox<>(items);
        comboBox.setFont(FONT_BODY);
        comboBox.setForeground(TEXT_PRIMARY);
        comboBox.setBackground(BG_LIGHT);
        comboBox.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        comboBox.setPreferredSize(FIELD_SIZE);
        return comboBox;
    }

    /**
     * Creates a styled JLabel.
     */
    public static JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BODY);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    /**
     * Creates a title label with large, bold font.
     */
    public static JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(FONT_TITLE);
        label.setForeground(ACCENT);
        return label;
    }

    /**
     * Creates a subtitle label.
     */
    public static JLabel createSubtitleLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(FONT_SUBTITLE);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    /**
     * Creates a header panel with a title and optional subtitle.
     */
    public static JPanel createHeaderPanel(String title, String subtitle) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));

        JLabel titleLabel = createTitleLabel(title);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);

        if (subtitle != null && !subtitle.isEmpty()) {
            panel.add(Box.createVerticalStrut(8));
            JLabel subLabel = new JLabel(subtitle, SwingConstants.CENTER);
            subLabel.setFont(FONT_BODY);
            subLabel.setForeground(TEXT_SECONDARY);
            subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(subLabel);
        }

        return panel;
    }

    /**
     * Creates a styled JPanel with dark background.
     */
    public static JPanel createPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BG_DARK);
        return panel;
    }

    /**
     * Creates a styled card-like panel with elevated background.
     */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(PADDING, PADDING, PADDING, PADDING)
        ));
        return panel;
    }

    /**
     * Configures a JTable for dark theme styling.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_TABLE);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(BG_MEDIUM);
        table.setSelectionBackground(ACCENT_BLUE.darker());
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(BORDER);
        table.setRowHeight(35);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_HEADING);
        header.setForeground(Color.WHITE);
        header.setBackground(BG_LIGHT);
        header.setBorder(BorderFactory.createLineBorder(BORDER));
        header.setReorderingAllowed(false);

        // Center-align cell content
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    /**
     * Creates a styled JScrollPane wrapping the given component.
     */
    public static JScrollPane createStyledScrollPane(Component view) {
        JScrollPane scrollPane = new JScrollPane(view);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.getViewport().setBackground(BG_MEDIUM);
        return scrollPane;
    }

    /**
     * Shows a styled success dialog.
     */
    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Shows a styled error dialog.
     */
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Shows a styled confirmation dialog. Returns true if user clicked YES.
     */
    public static boolean showConfirm(Component parent, String message) {
        int result = JOptionPane.showConfirmDialog(parent, message, "Confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }

    /**
     * Creates a form row with label and component, suitable for GridBagLayout forms.
     */
    public static void addFormRow(JPanel panel, GridBagConstraints gbc,
                                  int row, String labelText, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        JLabel label = createStyledLabel(labelText);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);
    }
}

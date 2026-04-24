package com.airline.ui;

import com.airline.model.User;
import com.airline.service.AuthService;
import com.airline.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Admin users panel showing all registered users in a table.
 */
public class AdminUsersPanel extends JPanel {

    private final MainFrame mainFrame;
    private final AuthService authService = new AuthService();

    private DefaultTableModel tableModel;
    private JTable usersTable;

    public AdminUsersPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UIUtils.BG_DARK);
        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(10, 20, 20, 20));
        initComponents();
    }

    private void initComponents() {
        // ── Header ──
        add(UIUtils.createHeaderPanel("Registered Users", "View all system users"), BorderLayout.NORTH);

        // ── Table ──
        String[] columns = {"ID", "Name", "Email", "Role"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        usersTable = new JTable(tableModel);
        UIUtils.styleTable(usersTable);
        usersTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        usersTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        usersTable.getColumnModel().getColumn(2).setPreferredWidth(250);
        usersTable.getColumnModel().getColumn(3).setPreferredWidth(80);

        add(UIUtils.createStyledScrollPane(usersTable), BorderLayout.CENTER);

        // ── Footer: User count ──
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        footer.setBackground(UIUtils.BG_DARK);
        JLabel countLabel = UIUtils.createStyledLabel("Total users will be shown above.");
        countLabel.setFont(UIUtils.FONT_SMALL);
        countLabel.setForeground(UIUtils.TEXT_DIM);
        footer.add(countLabel);
        add(footer, BorderLayout.SOUTH);
    }

    /**
     * Refreshes the users table from the database.
     */
    public void refreshData() {
        List<User> users = authService.getAllUsers();
        tableModel.setRowCount(0);

        for (User u : users) {
            tableModel.addRow(new Object[]{
                u.getId(),
                u.getName(),
                u.getEmail(),
                u.getRole()
            });
        }
    }
}

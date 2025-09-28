package com.expensetracker;

import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class BudgetSetupFrame extends JFrame {
    private int userId;
    private JTextField budgetField;
    private JButton saveBtn;

    public BudgetSetupFrame(int userId) {
        this.userId = userId;
        setTitle("Set  Budget");
        setSize(300, 150);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel label = new JLabel("Enter the budget:");
        label.setBounds(30, 20, 200, 25);
        add(label);

        budgetField = new JTextField();
        budgetField.setBounds(30, 50, 200, 25);
        add(budgetField);

        saveBtn = new JButton("Save");
        saveBtn.setBounds(90, 85, 100, 25);
        add(saveBtn);

        saveBtn.addActionListener(e -> saveBudget());

        setVisible(true);
    }

    private void saveBudget() {
        try {
            double budget = Double.parseDouble(budgetField.getText());
            Connection conn = DBConnection.getConnection();
            String sql = "UPDATE users SET budget = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setDouble(1, budget);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Budget saved successfully!");
            dispose();
            new DashboardFrame(userId);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Enter a valid number!");
        }
    }
}

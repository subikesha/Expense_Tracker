package com.expensetracker;

import javax.swing.*;
import java.sql.*;

public class AddExpenseFrame extends JFrame {
    private int userId;
    private JTextField categoryField, amountField;
    private JTextArea descriptionArea;
    private JButton saveBtn;

    public AddExpenseFrame(int userId) {
        this.userId = userId;

        setTitle("Add Expense");
        setSize(400, 300);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel catLabel = new JLabel("Category:");
        catLabel.setBounds(30, 20, 100, 25);
        add(catLabel);

        categoryField = new JTextField();
        categoryField.setBounds(140, 20, 200, 25);
        add(categoryField);

        JLabel amtLabel = new JLabel("Amount:");
        amtLabel.setBounds(30, 60, 100, 25);
        add(amtLabel);

        amountField = new JTextField();
        amountField.setBounds(140, 60, 200, 25);
        add(amountField);

        JLabel descLabel = new JLabel("Description:");
        descLabel.setBounds(30, 100, 100, 25);
        add(descLabel);

        descriptionArea = new JTextArea();
        descriptionArea.setBounds(140, 100, 200, 60);
        add(descriptionArea);

        saveBtn = new JButton("Add Expense");
        saveBtn.setBounds(140, 180, 150, 30);
        add(saveBtn);

        saveBtn.addActionListener(e -> addExpense());

        setVisible(true);
    }

    private void addExpense() {
        String category = categoryField.getText().trim();
        String amountText = amountField.getText().trim();
        String description = descriptionArea.getText().trim();

        if (category.isEmpty() || amountText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both category and amount.");
            return;
        }

        try {
            double amount = Double.parseDouble(amountText);
            Connection conn = DBConnection.getConnection();

            // 1. Get user's budget
            String budgetQuery = "SELECT budget FROM users WHERE id = ?";
            PreparedStatement budgetStmt = conn.prepareStatement(budgetQuery);
            budgetStmt.setInt(1, userId);
            ResultSet budgetRs = budgetStmt.executeQuery();
            double budget = 0;
            if (budgetRs.next()) {
                budget = budgetRs.getDouble("budget");
            }

            // 2. Get total expenses for current month
            String totalQuery = "SELECT SUM(amount) AS total FROM expenses WHERE user_id = ? AND MONTH(date) = MONTH(CURRENT_DATE()) AND YEAR(date) = YEAR(CURRENT_DATE())";
            PreparedStatement totalStmt = conn.prepareStatement(totalQuery);
            totalStmt.setInt(1, userId);
            ResultSet totalRs = totalStmt.executeQuery();
            double totalSpent = 0;
            if (totalRs.next()) {
                totalSpent = totalRs.getDouble("total");
            }

            double updatedTotal = totalSpent + amount;

            // 3. Check and confirm if budget will be exceeded
            if (budget > 0 && updatedTotal > budget) {
                int choice = JOptionPane.showConfirmDialog(this,
                        "This expense will exceed your monthly budget.\nDo you still want to continue?",
                        "Budget Warning",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);

                if (choice != JOptionPane.YES_OPTION) {
                    JOptionPane.showMessageDialog(this, "Expense not added.");
                    return; // User chose NO or closed the dialog
                }
            }

            // 4. Insert the expense
            String sql = "INSERT INTO expenses (user_id, category, amount, description) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setString(2, category);
            stmt.setDouble(3, amount);
            stmt.setString(4, description);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Expense added successfully!");
            dispose();

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Enter a valid number for amount.");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding expense.");
        }
    }
}


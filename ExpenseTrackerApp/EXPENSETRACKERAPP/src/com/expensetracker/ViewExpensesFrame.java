package com.expensetracker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ViewExpensesFrame extends JFrame {
    private int userId;
    private JTable expenseTable;

    public ViewExpensesFrame(int userId) {
        this.userId = userId;

        setTitle("View Expenses");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Closes only this window

        // Set layout for the frame
        setLayout(new BorderLayout());

        // Table and model setup
        String[] columns = {"ID", "Category", "Amount", "Description", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        expenseTable = new JTable(model);

        // ScrollPane wrapping the table
        JScrollPane scrollPane = new JScrollPane(expenseTable);
        add(scrollPane, BorderLayout.CENTER);

        // Load expenses into table
        loadExpenses(model);

        setVisible(true);
    }

    private void loadExpenses(DefaultTableModel model) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT id, category, amount, description, date FROM expenses WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("category"),
                    rs.getDouble("amount"),
                    rs.getString("description"),
                    rs.getDate("date")
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading expenses: " + e.getMessage());
        }
    }
}

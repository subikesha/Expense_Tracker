package com.expensetracker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class DeleteExpenseFrame extends JFrame {
    private int userId;
    private JTable table;
    private DefaultTableModel model;

    public DeleteExpenseFrame(int userId) {
        this.userId = userId;

        setTitle("Delete Expense");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(null);

        model = new DefaultTableModel(new String[]{"ID", "Category", "Amount", "Description", "Date"}, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(20, 20, 550, 250);
        add(scrollPane);

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.setBounds(200, 290, 180, 30);
        add(deleteBtn);

        deleteBtn.addActionListener(e -> deleteSelected());

        loadExpenses();

        setVisible(true);
    }

    private void loadExpenses() {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM expenses WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("category"),
                    rs.getDouble("amount"),
                    rs.getString("description"),
                    rs.getDate("date")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void deleteSelected() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            int expenseId = (int) model.getValueAt(selectedRow, 0);

            try (Connection conn = DBConnection.getConnection()) {
                String sql = "DELETE FROM expenses WHERE id = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, expenseId);
                stmt.executeUpdate();
                model.removeRow(selectedRow);
                JOptionPane.showMessageDialog(this, "Expense deleted.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a row to delete.");
        }
    }
}

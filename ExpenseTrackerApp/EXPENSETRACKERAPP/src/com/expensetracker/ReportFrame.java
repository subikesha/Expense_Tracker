package com.expensetracker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class ReportFrame extends JFrame {
    private int userId;
    private JLabel totalSpentLabel;

    public ReportFrame(int userId) {
        this.userId = userId;
        setTitle("Expense Report & Analysis");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        // Main container with padding and vertical layout
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top Input Panel (Dates + Button)
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.add(new JLabel("Start Date (YYYY-MM-DD):"));
        JTextField startDateField = new JTextField(10);
        inputPanel.add(startDateField);

        inputPanel.add(new JLabel("End Date (YYYY-MM-DD):"));
        JTextField endDateField = new JTextField(10);
        inputPanel.add(endDateField);

        JButton generateButton = new JButton("Generate Report");
        inputPanel.add(generateButton);

        panel.add(inputPanel);

        // Table Panel
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("Category");
        model.addColumn("Total Spent");
        model.addColumn("Percentage (%)");  // Added percentage column

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(650, 300));
        panel.add(scrollPane);

        // Bottom Total Spent
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalSpentLabel = new JLabel("Total Spent: ₹ 0.0");
        bottomPanel.add(totalSpentLabel);
        panel.add(bottomPanel);

        // Button action
        generateButton.addActionListener(e -> {
            model.setRowCount(0);
            String start = startDateField.getText().trim();
            String end = endDateField.getText().trim();

            if (start.isEmpty() || end.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both start and end dates.");
                return;
            }

            Map<String, Double> data = getReport(start, end);
            double total = 0.0;

            // Calculate total sum first
            for (Double value : data.values()) {
                total += value;
            }

            // Add rows with percentage calculation
            for (Map.Entry<String, Double> entry : data.entrySet()) {
                double percentage = total == 0 ? 0 : (entry.getValue() / total) * 100;
                model.addRow(new Object[]{
                        entry.getKey(),
                        entry.getValue(),
                        String.format("%.2f%%", percentage)
                });
            }

            totalSpentLabel.setText("Total Spent: ₹ " + total);
        });

        add(panel); // Add the main panel to the frame
        revalidate(); // Recalculate layout
        repaint();    // Redraw UI
    }

    private Map<String, Double> getReport(String startDate, String endDate) {
        Map<String, Double> data = new HashMap<>();

        String sql = "SELECT category, SUM(amount) AS total_spent FROM expenses " +
                     "WHERE user_id = ? AND date BETWEEN ? AND ? GROUP BY category";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, startDate + " 00:00:00");
            stmt.setString(3, endDate + " 23:59:59");

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                data.put(rs.getString("category"), rs.getDouble("total_spent"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching report");
        }

        return data;
    }
}

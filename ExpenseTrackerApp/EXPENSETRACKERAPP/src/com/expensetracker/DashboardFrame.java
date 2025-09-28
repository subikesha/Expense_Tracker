package com.expensetracker;

import javax.swing.*;

public class DashboardFrame extends JFrame {
    private int userId;

    public DashboardFrame(int userId) {
        this.userId = userId;
        setTitle("Expense Tracker Dashboard");
        setSize(350, 300);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JButton addBtn = new JButton("Add Expense");
        JButton viewBtn = new JButton("View Expenses");
        JButton deleteBtn = new JButton("Delete Expense");
        JButton btnReport = new JButton("Report & Analysis"); 

        addBtn.setBounds(90, 50, 150, 30);
        viewBtn.setBounds(90, 100, 150, 30);
        deleteBtn.setBounds(90, 150, 150, 30);
        btnReport.setBounds(90, 200, 150, 30);

        add(addBtn);
        add(viewBtn);
        add(deleteBtn);
        add(btnReport);

        addBtn.addActionListener(e -> new AddExpenseFrame(userId));
        viewBtn.addActionListener(e -> new ViewExpensesFrame(userId));
        deleteBtn.addActionListener(e -> new DeleteExpenseFrame(userId));
        btnReport.addActionListener(e -> new ReportFrame(userId).setVisible(true));  

        setVisible(true);
    }
}

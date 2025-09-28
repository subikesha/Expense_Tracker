package com.expensetracker;

import java.sql.*;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/ExpenseTrackerDB";
    private static final String USER = "root";
    private static final String PASSWORD = "root"; // <-- CHANGE THIS

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

package com.expensetracker;

import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class LoginRegisterFrame extends JFrame {
    JTextField usernameField;
    JPasswordField passwordField;
    JButton loginBtn, registerBtn;

    public LoginRegisterFrame() {
        setTitle("Login / Register");
        setSize(300, 200);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(30, 30, 80, 25);
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(120, 30, 130, 25);
        add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(30, 70, 80, 25);
        add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(120, 70, 130, 25);
        add(passwordField);

        loginBtn = new JButton("Login");
        loginBtn.setBounds(30, 110, 100, 25);
        add(loginBtn);

        registerBtn = new JButton("Register");
        registerBtn.setBounds(150, 110, 100, 25);
        add(registerBtn);

        // Login action
        loginBtn.addActionListener(e -> login());

        // Register action
        registerBtn.addActionListener(e -> register());

        setVisible(true);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and password cannot be empty.");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                double budget = rs.getDouble("budget");
                int userId = rs.getInt("id");
                dispose();
                if (budget == 0) {
                    new BudgetSetupFrame(userId);
                } else {
                    new DashboardFrame(userId);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void register() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and password cannot be empty.");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Registration successful! Please login.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Username already exists or an error occurred.");
        }
    }

    public static void main(String[] args) {
        new LoginRegisterFrame();
    }
}


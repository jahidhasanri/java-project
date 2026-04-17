package com.rifat.finance.ui;

import com.rifat.finance.dao.TransactionDAO;
import com.rifat.finance.dao.UserDAO;
import com.rifat.finance.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;

public class LoginUI extends JFrame {

    private final UserDAO userDAO;
    private final TransactionDAO txDAO;

    public LoginUI(UserDAO userDAO, TransactionDAO txDAO) {
        super("Finance Tracker - Login");
        this.userDAO = userDAO;
        this.txDAO = txDAO;

        setSize(400, 260);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        add(mainPanel);

        // TITLE
        JLabel title = new JLabel("Finance Tracker Login", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        mainPanel.add(title, BorderLayout.NORTH);

        // FORM PANEL
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        formPanel.add(new JLabel("Username:"));
        formPanel.add(usernameField);
        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // BUTTON PANEL
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");

        loginBtn.setBackground(new Color(0, 120, 215));
        loginBtn.setForeground(Color.WHITE);

        registerBtn.setBackground(new Color(0, 150, 80));
        registerBtn.setForeground(Color.WHITE);

        buttonPanel.add(loginBtn);
        buttonPanel.add(registerBtn);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // LOGIN ACTION
        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            try {
                if (userDAO.login(username, password).isPresent()) {
                    JOptionPane.showMessageDialog(this, "Login successful!");
                    dispose();
                    new FinanceAppUI(userDAO, txDAO, username).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });

        // REGISTER ACTION
        registerBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter username & password");
                return;
            }

            try {
                if (userDAO.exists(username)) {
                    JOptionPane.showMessageDialog(this, "Username already exists!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                userDAO.save(new User(username, password));
                JOptionPane.showMessageDialog(this, "User registered successfully!");

            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });
    }
}
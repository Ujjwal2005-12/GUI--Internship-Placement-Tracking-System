/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

import javax.swing.*;
import java.awt.*;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class LoginFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginBtn;
    private JCheckBox showPasswordCheckBox;

    public LoginFrame() {
        setTitle("Placement Management System - Login");
        setSize(350, 220);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        // Create main panel with padding
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Email field
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Email:"), gbc);
        
        emailField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);
        
        // Password field
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Password:"), gbc);
        
        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);
        
        // Show password checkbox
        gbc.gridx = 1;
        gbc.gridy = 2;
        showPasswordCheckBox = new JCheckBox("Show Password");
        showPasswordCheckBox.addActionListener(e -> togglePasswordVisibility());
        formPanel.add(showPasswordCheckBox, gbc);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        loginBtn = new JButton("Login");
        buttonPanel.add(loginBtn);
        
        // Add panels to main panel
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Add action listeners
        loginBtn.addActionListener(e -> login());
        
        // Allow Enter key to trigger login
        getRootPane().setDefaultButton(loginBtn);
        
        // Clear fields on focus (optional convenience)
        emailField.addActionListener(e -> login());
        passwordField.addActionListener(e -> login());
        
        setVisible(true);
    }
    
    private void togglePasswordVisibility() {
        if (showPasswordCheckBox.isSelected()) {
            passwordField.setEchoChar((char) 0); // Show password
        } else {
            passwordField.setEchoChar('*'); // Hide password
        }
    }
    
    private void login() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        // Input validation
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter your email address", 
                "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            emailField.requestFocus();
            return;
        }
        
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter your password", 
                "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            passwordField.requestFocus();
            return;
        }
        
        // Basic email format validation
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid email address", 
                "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            emailField.requestFocus();
            return;
        }
        
        // Disable login button during API call
        loginBtn.setEnabled(false);
        loginBtn.setText("Logging in...");
        
        // Show loading cursor
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        // Perform login in background thread
        new SwingWorker<JsonObject, Void>() {
            private String errorMessage = null;
            
            @Override
            protected JsonObject doInBackground() throws Exception {
                try {
                    // Escape JSON strings to prevent injection
                    String escapedEmail = escapeJson(email);
                    String escapedPassword = escapeJson(password);
                    String json = "{ \"email\":\"" + escapedEmail + "\", \"password\":\"" + escapedPassword + "\" }";
                    
                    String response = ApiClient.post("/api/v1/auth/login", json);
                    System.out.println("Login response: " + response);
                    
                    return JsonParser.parseString(response).getAsJsonObject();
                    
                } catch (Exception e) {
                    errorMessage = e.getMessage();
                    return null;
                }
            }
            
            @Override
            protected void done() {
                // Reset UI
                loginBtn.setEnabled(true);
                loginBtn.setText("Login");
                setCursor(Cursor.getDefaultCursor());
                
                try {
                    JsonObject obj = get();
                    
                    if (obj != null && obj.has("token") && obj.has("user")) {
                        String token = obj.get("token").getAsString();
                        ApiClient.setToken(token);
                        
                        JsonObject user = obj.getAsJsonObject("user");
                        String role = user.get("role").getAsString();
                        String name = user.has("name") ? user.get("name").getAsString() : "";
                        
                        // Show success message
                        JOptionPane.showMessageDialog(LoginFrame.this, 
                            "Welcome " + name + "!\nLogged in as: " + role,
                            "Login Successful", 
                            JOptionPane.INFORMATION_MESSAGE);
                        
                        // Open appropriate dashboard
                        if (role.equals("COMPANY")) {
                            SwingUtilities.invokeLater(() -> new CompanyFrame());
                        } else if (role.equals("STUDENT")) {
                            SwingUtilities.invokeLater(() -> new MainFrame());
                        } else {
                            JOptionPane.showMessageDialog(LoginFrame.this, 
                                "Unknown role: " + role, 
                                "Error", 
                                JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        
                        // Close login window
                        dispose();
                        
                    } else if (obj != null && obj.has("message")) {
                        // Handle error message from server
                        JOptionPane.showMessageDialog(LoginFrame.this, 
                            obj.get("message").getAsString(), 
                            "Login Failed", 
                            JOptionPane.ERROR_MESSAGE);
                        passwordField.setText(""); // Clear password field on failure
                        passwordField.requestFocus();
                        
                    } else if (errorMessage != null) {
                        // Handle connection errors
                        JOptionPane.showMessageDialog(LoginFrame.this, 
                            "Connection error: " + errorMessage + "\nPlease check if the server is running.",
                            "Network Error", 
                            JOptionPane.ERROR_MESSAGE);
                    } else {
                        // Handle unexpected response
                        JOptionPane.showMessageDialog(LoginFrame.this, 
                            "Unexpected server response. Please try again.",
                            "Login Failed", 
                            JOptionPane.ERROR_MESSAGE);
                    }
                    
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(LoginFrame.this, 
                        "Error: " + e.getMessage(),
                        "Login Error", 
                        JOptionPane.ERROR_MESSAGE);
                    passwordField.setText("");
                }
            }
        }.execute();
    }
    
    // Helper method to escape JSON strings to prevent injection
    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
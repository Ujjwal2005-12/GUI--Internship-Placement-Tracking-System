/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class CompanyFrame extends JFrame {

    private JTable applicantsTable;
    private DefaultTableModel applicantsTableModel;
    private JTextField driveIdFieldForApplicants;

    public CompanyFrame() {
        setTitle("Company Dashboard");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();

        tabs.add("Profile", createProfilePanel());
        tabs.add("Create Drive", createCreateDrivePanel());
        tabs.add("Applicants", createApplicantsPanel());
        tabs.add("Create Round", createRoundsPanel()); // Renamed for clarity

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> logout());

        add(tabs, BorderLayout.CENTER);
        add(logoutBtn, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel createRoundsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField driveIdField = new JTextField(15);
        JTextField roundNameField = new JTextField(15);
        JTextField seqField = new JTextField(15);

        JButton createBtn = new JButton("Create Round");

        // Row 0
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Drive ID:"), gbc);
        gbc.gridx = 1;
        panel.add(driveIdField, gbc);

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Round Name:"), gbc);
        gbc.gridx = 1;
        panel.add(roundNameField, gbc);

        // Row 2
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Sequence No:"), gbc);
        gbc.gridx = 1;
        panel.add(seqField, gbc);

        // Row 3
        gbc.gridx = 1;
        gbc.gridy = 3;
        panel.add(createBtn, gbc);

        createBtn.addActionListener(e -> {
            String driveId = driveIdField.getText().trim();
            String roundName = roundNameField.getText().trim();
            String seqNo = seqField.getText().trim();

            if (driveId.isEmpty() || roundName.isEmpty() || seqNo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                Integer.parseInt(seqNo); // Validate sequence number
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Sequence No must be a number", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            createBtn.setEnabled(false);
            createBtn.setText("Creating...");

            new SwingWorker<Void, Void>() {
                protected Void doInBackground() throws Exception {
                    String json = "{ \"name\":\"" + roundName + "\", \"seq_no\":" + seqNo + " }";
                    String res = ApiClient.post("/api/v1/drives/" + driveId + "/rounds", json);
                    System.out.println("Round created: " + res);
                    return null;
                }

                protected void done() {
                    createBtn.setEnabled(true);
                    createBtn.setText("Create Round");
                    JOptionPane.showMessageDialog(CompanyFrame.this, "Round created successfully!");
                    driveIdField.setText("");
                    roundNameField.setText("");
                    seqField.setText("");
                }
            }.execute();
        });

        return panel;
    }

    private void logout() {
        ApiClient.setToken("");
        this.dispose();
        new LoginFrame().setVisible(true);
    }

    private JPanel createApplicantsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel - Drive ID input
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Drive ID:"));
        driveIdFieldForApplicants = new JTextField(10);
        topPanel.add(driveIdFieldForApplicants);
        
        JButton loadBtn = new JButton("Load Applicants");
        topPanel.add(loadBtn);

        // Table
        String[] columns = {"App ID", "Student ID", "Status"};
        applicantsTableModel = new DefaultTableModel(columns, 0);
        applicantsTable = new JTable(applicantsTableModel);
        JScrollPane scrollPane = new JScrollPane(applicantsTable);
        applicantsTable.setFillsViewportHeight(true);

        // Bottom panel - Action buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton passRoundBtn = new JButton("✓ PASS Current Round");
        JButton failRoundBtn = new JButton("✗ FAIL Current Round");
        JButton refreshBtn = new JButton("⟳ Refresh");
        
        bottomPanel.add(passRoundBtn);
        bottomPanel.add(failRoundBtn);
        bottomPanel.add(refreshBtn);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        // Load applicants
        loadBtn.addActionListener(e -> loadApplicants());

        // PASS/FAIL round actions
        passRoundBtn.addActionListener(e -> updateRoundResult("PASS"));
        failRoundBtn.addActionListener(e -> updateRoundResult("FAIL"));
        
        // Refresh
        refreshBtn.addActionListener(e -> loadApplicants());

        return panel;
    }

    private void loadApplicants() {
        String driveId = driveIdFieldForApplicants.getText().trim();
        
        if (driveId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Drive ID", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Clear existing data
        applicantsTableModel.setRowCount(0);
        
        // Show loading indicator
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new SwingWorker<Void, Void>() {
            JsonArray applicantsArray;

            protected Void doInBackground() throws Exception {
                String res = ApiClient.get("/api/v1/drives/" + driveId + "/applications");
                System.out.println("Applicants loaded: " + res);
                applicantsArray = JsonParser.parseString(res).getAsJsonArray();
                return null;
            }

            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                
                if (applicantsArray != null && applicantsArray.size() > 0) {
                    for (int i = 0; i < applicantsArray.size(); i++) {
                        JsonObject a = applicantsArray.get(i).getAsJsonObject();
                        Object[] row = {
                            a.get("id").getAsInt(),
                            a.get("student_id").getAsInt(),
                            a.get("status").getAsString()
                        };
                        applicantsTableModel.addRow(row);
                    }
                    JOptionPane.showMessageDialog(CompanyFrame.this, 
                        "Loaded " + applicantsArray.size() + " applicants", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(CompanyFrame.this, 
                        "No applicants found for Drive ID: " + driveId, 
                        "Info", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        }.execute();
    }

    private void updateRoundResult(String result) {
        int selectedRow = applicantsTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select an applicant first", 
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int applicationId = (int) applicantsTableModel.getValueAt(selectedRow, 0);
        String currentStatus = (String) applicantsTableModel.getValueAt(selectedRow, 2);
        
        // Get round number from company
        String roundNumber = JOptionPane.showInputDialog(this, 
            "Enter Round Number (1, 2, 3...):\nCurrent Status: " + currentStatus,
            "Update Round Result", JOptionPane.QUESTION_MESSAGE);
        
        if (roundNumber == null || roundNumber.trim().isEmpty()) {
            return;
        }
        
        try {
            int roundNum = Integer.parseInt(roundNumber);
            if (roundNum < 1) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid round number (1, 2, 3...)", 
                "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Confirm action
        int confirm = JOptionPane.showConfirmDialog(this,
            "Mark applicant as " + result + " for Round " + roundNumber + "?",
            "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new SwingWorker<Void, Void>() {
            boolean success = false;
            String errorMessage = "";

            protected Void doInBackground() throws Exception {
                try {
                    // According to your API: POST /api/v1/rounds/:roundId/results
                    // This updates applications.status to ROUND_X_PASS or REJECTED
                    String json = "{ \"student_id\":" + 
                                  applicantsTableModel.getValueAt(selectedRow, 1) + 
                                  ", \"status\":\"" + result + "\" }";
                    
                    // You need to map round number to round ID
                    // For now, assuming company knows round ID
                    String roundId = JOptionPane.showInputDialog(CompanyFrame.this, 
                        "Enter Round ID (from database):", 
                        "Round ID Required", JOptionPane.QUESTION_MESSAGE);
                    
                    if (roundId == null || roundId.trim().isEmpty()) {
                        errorMessage = "Round ID required";
                        return null;
                    }
                    
                    String response = ApiClient.post("/api/v1/rounds/" + roundId + "/results", json);
                    System.out.println("Round result response: " + response);
                    success = true;
                } catch (Exception ex) {
                    errorMessage = ex.getMessage();
                    success = false;
                }
                return null;
            }

            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                if (success) {
                    JOptionPane.showMessageDialog(CompanyFrame.this, 
                        "Round " + roundNumber + " marked as " + result + " successfully!", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadApplicants(); // Refresh the table
                } else {
                    JOptionPane.showMessageDialog(CompanyFrame.this, 
                        "Failed to update: " + errorMessage, 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(15);
        JTextField domainField = new JTextField(15);

        JButton loadBtn = new JButton("Load Profile");
        JButton updateBtn = new JButton("Update Profile");

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Company Name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Domain:"), gbc);
        gbc.gridx = 1;
        panel.add(domainField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(loadBtn, gbc);
        gbc.gridx = 1;
        panel.add(updateBtn, gbc);

        // Load profile
        loadBtn.addActionListener(e -> {
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new SwingWorker<Void, Void>() {
                JsonObject profileData;
                
                protected Void doInBackground() throws Exception {
                    String res = ApiClient.get("/api/v1/company/me");
                    profileData = JsonParser.parseString(res).getAsJsonObject();
                    return null;
                }
                
                protected void done() {
                    setCursor(Cursor.getDefaultCursor());
                    if (profileData != null) {
                        nameField.setText(profileData.get("name").getAsString());
                        domainField.setText(profileData.get("domain").getAsString());
                    } else {
                        JOptionPane.showMessageDialog(CompanyFrame.this, 
                            "Failed to load profile", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        });

        // Update profile
        updateBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String domain = domainField.getText().trim();
            
            if (name.isEmpty() || domain.isEmpty()) {
                JOptionPane.showMessageDialog(CompanyFrame.this, 
                    "Please fill all fields", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new SwingWorker<Void, Void>() {
                boolean success = false;
                
                protected Void doInBackground() throws Exception {
                    String json = "{ \"name\":\"" + name + "\", \"domain\":\"" + domain + "\" }";
                    ApiClient.put("/api/v1/company/me", json);
                    success = true;
                    return null;
                }
                
                protected void done() {
                    setCursor(Cursor.getDefaultCursor());
                    if (success) {
                        JOptionPane.showMessageDialog(CompanyFrame.this, 
                            "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(CompanyFrame.this, 
                            "Failed to update profile", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        });

        return panel;
    }

    private JPanel createCreateDrivePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField titleField = new JTextField(15);
        JTextField cgpaField = new JTextField(15);
        JTextField deadlineField = new JTextField(15);
        JTextField locationField = new JTextField(15); // Added optional field
        JTextField descriptionField = new JTextField(15); // Added optional field

        JButton createBtn = new JButton("Create Drive");

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Drive Title:"), gbc);
        gbc.gridx = 1;
        panel.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Minimum CGPA:"), gbc);
        gbc.gridx = 1;
        panel.add(cgpaField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Deadline (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        panel.add(deadlineField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Location (Optional):"), gbc);
        gbc.gridx = 1;
        panel.add(locationField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Description (Optional):"), gbc);
        gbc.gridx = 1;
        panel.add(descriptionField, gbc);

        gbc.gridx = 1;
        gbc.gridy = 5;
        panel.add(createBtn, gbc);

        createBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String cgpa = cgpaField.getText().trim();
            String deadline = deadlineField.getText().trim();

            if (title.isEmpty() || cgpa.isEmpty() || deadline.isEmpty()) {
                JOptionPane.showMessageDialog(CompanyFrame.this, 
                    "Please fill all required fields (*)", 
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                double cgpaVal = Double.parseDouble(cgpa);
                if (cgpaVal < 0 || cgpaVal > 10) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(CompanyFrame.this, 
                    "CGPA must be a number between 0 and 10", 
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!deadline.matches("\\d{4}-\\d{2}-\\d{2}")) {
                JOptionPane.showMessageDialog(CompanyFrame.this, 
                    "Deadline must be in format: YYYY-MM-DD", 
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            createBtn.setEnabled(false);
            createBtn.setText("Creating...");

            new SwingWorker<Void, Void>() {
                protected Void doInBackground() throws Exception {
                    StringBuilder json = new StringBuilder();
                    json.append("{ \"title\":\"").append(title).append("\"");
                    json.append(", \"min_cgpa\":").append(cgpa);
                    json.append(", \"deadline\":\"").append(deadline).append("\"");
                    json.append(", \"status\":\"OPEN\"");
                    
                    if (!locationField.getText().trim().isEmpty()) {
                        json.append(", \"location\":\"").append(locationField.getText().trim()).append("\"");
                    }
                    if (!descriptionField.getText().trim().isEmpty()) {
                        json.append(", \"description\":\"").append(descriptionField.getText().trim()).append("\"");
                    }
                    json.append(" }");
                    
                    String res = ApiClient.post("/api/v1/drives", json.toString());
                    System.out.println("Drive created response: " + res);
                    return null;
                }

                protected void done() {
                    createBtn.setEnabled(true);
                    createBtn.setText("Create Drive");
                    JOptionPane.showMessageDialog(CompanyFrame.this, 
                        "Drive created successfully!", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    
                    // Clear fields
                    titleField.setText("");
                    cgpaField.setText("");
                    deadlineField.setText("");
                    locationField.setText("");
                    descriptionField.setText("");
                }
            }.execute();
        });

        return panel;
    }
}
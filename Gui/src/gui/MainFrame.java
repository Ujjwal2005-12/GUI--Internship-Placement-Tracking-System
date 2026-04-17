/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonArray;

public class MainFrame extends JFrame {
    
    private JTable drivesTable;
    private DefaultTableModel drivesTableModel;
    
    private JTable applicationsTable;
    private DefaultTableModel applicationsTableModel;
    
    private JTable offersTable;
    private DefaultTableModel offersTableModel;

    public MainFrame() {
        setTitle("Placement System - Student Dashboard");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        
        tabs.add("👤 My Profile", createProfilePanel());
        tabs.add("🚀 Open Drives", createDrivesPanel());
        tabs.add("📋 My Applications", createApplicationsPanel());
        tabs.add("📢 Announcements", createAnnouncementsPanel());
        tabs.add("🎯 Offers", createOffersPanel());
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> logout());
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(logoutBtn);
        
        add(tabs, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to logout?", 
            "Logout", 
            JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            ApiClient.setToken("");
            this.dispose();
            new LoginFrame().setVisible(true);
        }
    }
    
    // ==================== PROFILE PANEL (READ-ONLY) ====================
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField nameField = new JTextField(20);
        nameField.setEditable(false);
        nameField.setBackground(Color.LIGHT_GRAY);
        
        JTextField emailField = new JTextField(20);
        emailField.setEditable(false);
        emailField.setBackground(Color.LIGHT_GRAY);
        
        JTextField batchField = new JTextField(20);
        batchField.setEditable(false);
        batchField.setBackground(Color.LIGHT_GRAY);
        
        JTextField branchField = new JTextField(20);
        branchField.setEditable(false);
        branchField.setBackground(Color.LIGHT_GRAY);
        
        JTextField cgpaField = new JTextField(20);
        cgpaField.setEditable(false);
        cgpaField.setBackground(Color.LIGHT_GRAY);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        panel.add(emailField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Batch (Year):"), gbc);
        gbc.gridx = 1;
        panel.add(batchField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Branch:"), gbc);
        gbc.gridx = 1;
        panel.add(branchField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("CGPA:"), gbc);
        gbc.gridx = 1;
        panel.add(cgpaField, gbc);
        
        JButton refreshBtn = new JButton("Refresh Profile");
        gbc.gridx = 1;
        gbc.gridy = 5;
        panel.add(refreshBtn, gbc);
        
        loadStudentProfile(nameField, emailField, batchField, branchField, cgpaField);
        refreshBtn.addActionListener(e -> loadStudentProfile(nameField, emailField, batchField, branchField, cgpaField));
        
        return panel;
    }
    
    private void loadStudentProfile(JTextField nameField, JTextField emailField, 
                                    JTextField batchField, JTextField branchField, 
                                    JTextField cgpaField) {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        new SwingWorker<JsonObject, Void>() {
            protected JsonObject doInBackground() throws Exception {
                String res = ApiClient.get("/api/v1/students/me");
                System.out.println("Student profile: " + res);
                return JsonParser.parseString(res).getAsJsonObject();
            }
            
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    JsonObject obj = get();
                    
                    nameField.setText(obj.has("name") && !obj.get("name").isJsonNull() ? 
                                     obj.get("name").getAsString() : "Not set");
                    emailField.setText(obj.has("email") && !obj.get("email").isJsonNull() ? 
                                      obj.get("email").getAsString() : "Not set");
                    batchField.setText(obj.has("batch") && !obj.get("batch").isJsonNull() ? 
                                      obj.get("batch").getAsString() : "Not set");
                    branchField.setText(obj.has("branch") && !obj.get("branch").isJsonNull() ? 
                                       obj.get("branch").getAsString() : "Not set");
                    cgpaField.setText(obj.has("cgpa") && !obj.get("cgpa").isJsonNull() ? 
                                     String.valueOf(obj.get("cgpa").getAsDouble()) : "Not set");
                    
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MainFrame.this, 
                        "Error loading profile: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
    
    // ==================== DRIVES PANEL ====================
    private JPanel createDrivesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        String[] columns = {"Drive ID", "Company", "Title", "Min CGPA", "Deadline", "Status"};
        drivesTableModel = new DefaultTableModel(columns, 0);
        drivesTable = new JTable(drivesTableModel);
        drivesTable.setRowHeight(25);
        
        // Center align numeric columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        drivesTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        drivesTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        
        JScrollPane scrollPane = new JScrollPane(drivesTable);
        drivesTable.setFillsViewportHeight(true);
        
        JButton refreshBtn = new JButton("🔄 Refresh Drives");
        JButton applyBtn = new JButton("✅ Apply to Selected Drive");
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnPanel.add(refreshBtn);
        btnPanel.add(applyBtn);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        
        refreshBtn.addActionListener(e -> loadDrives());
        applyBtn.addActionListener(e -> applyToDrive());
        
        loadDrives();
        
        return panel;
    }
    
    private void loadDrives() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        new SwingWorker<Void, Void>() {
            JsonArray drivesArray;
            
            protected Void doInBackground() throws Exception {
                String response = ApiClient.get("/api/v1/drives");
                System.out.println("Drives response: " + response);
                JsonObject obj = JsonParser.parseString(response).getAsJsonObject();
                drivesArray = obj.getAsJsonArray("drives");
                return null;
            }
            
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                drivesTableModel.setRowCount(0);
                
                if (drivesArray != null && drivesArray.size() > 0) {
                    for (int i = 0; i < drivesArray.size(); i++) {
                        JsonObject d = drivesArray.get(i).getAsJsonObject();
                        String status = d.has("status") ? d.get("status").getAsString() : "OPEN";
                        
                        // Show only OPEN drives
                        if (status.equals("OPEN")) {
                            String companyName = d.has("company_name") ? d.get("company_name").getAsString() : "Company";
                            
                            Object[] row = {
                                d.get("id").getAsInt(),
                                companyName,
                                d.get("title").getAsString(),
                                d.get("min_cgpa").getAsDouble(),
                                d.get("deadline").getAsString(),
                                status
                            };
                            drivesTableModel.addRow(row);
                        }
                    }
                    
                    if (drivesTableModel.getRowCount() == 0) {
                        JOptionPane.showMessageDialog(MainFrame.this, 
                            "No open drives available at the moment.", 
                            "Info", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        }.execute();
    }
    
    private void applyToDrive() {
        int row = drivesTable.getSelectedRow();
        
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a drive first", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int driveId = (int) drivesTableModel.getValueAt(row, 0);
        String driveTitle = (String) drivesTableModel.getValueAt(row, 2);
        double minCgpa = (double) drivesTableModel.getValueAt(row, 3);
        
        // First, get student's CGPA to validate
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        new SwingWorker<Void, Void>() {
            double studentCgpa = 0;
            boolean canApply = true;
            
            protected Void doInBackground() throws Exception {
                try {
                    String profileRes = ApiClient.get("/api/v1/students/me");
                    JsonObject profile = JsonParser.parseString(profileRes).getAsJsonObject();
                    if (profile.has("cgpa") && !profile.get("cgpa").isJsonNull()) {
                        studentCgpa = profile.get("cgpa").getAsDouble();
                        if (studentCgpa < minCgpa) {
                            canApply = false;
                        }
                    }
                } catch (Exception ex) {
                    System.out.println("Error checking CGPA: " + ex.getMessage());
                }
                return null;
            }
            
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                
                if (!canApply) {
                    JOptionPane.showMessageDialog(MainFrame.this, 
                        "You cannot apply to this drive.\nMinimum CGPA required: " + minCgpa + "\nYour CGPA: " + studentCgpa,
                        "Eligibility Check Failed", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                int confirm = JOptionPane.showConfirmDialog(MainFrame.this, 
                    "Apply to drive: " + driveTitle + "?\nMinimum CGPA: " + minCgpa + "\nYour CGPA: " + studentCgpa,
                    "Confirm Application", JOptionPane.YES_NO_OPTION);
                
                if (confirm != JOptionPane.YES_OPTION) return;
                
                submitApplication(driveId, driveTitle);
            }
        }.execute();
    }
    
    private void submitApplication(int driveId, String driveTitle) {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        new SwingWorker<Void, Void>() {
            boolean success = false;
            String message = "";
            
            protected Void doInBackground() throws Exception {
                try {
                    String response = ApiClient.post("/api/v1/drives/" + driveId + "/applications", "{}");
                    System.out.println("Apply response: " + response);
                    success = true;
                    message = "Successfully applied to " + driveTitle;
                } catch (Exception ex) {
                    message = ex.getMessage();
                }
                return null;
            }
            
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                if (success) {
                    JOptionPane.showMessageDialog(MainFrame.this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadMyApplications(); // Refresh applications tab
                } else {
                    JOptionPane.showMessageDialog(MainFrame.this, "Failed to apply: " + message, "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
    
    // ==================== MY APPLICATIONS PANEL (NOW WORKING!) ====================
    private JPanel createApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        String[] columns = {"Application ID", "Drive Title", "Company", "Current Status", "Applied On"};
        applicationsTableModel = new DefaultTableModel(columns, 0);
        applicationsTable = new JTable(applicationsTableModel);
        applicationsTable.setRowHeight(30);
        
        // Custom renderer for status colors
        applicationsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected && column == 3) {
                    String status = (String) table.getValueAt(row, 3);
                    if (status.contains("SELECTED")) {
                        c.setBackground(new Color(144, 238, 144)); // Light green
                    } else if (status.contains("Rejected")) {
                        c.setBackground(new Color(255, 182, 193)); // Light red
                    } else if (status.contains("Passed")) {
                        c.setBackground(new Color(173, 216, 230)); // Light blue
                    } else {
                        c.setBackground(new Color(255, 255, 200)); // Light yellow for pending
                    }
                } else if (!isSelected) {
                    c.setBackground(Color.WHITE);
                }
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(applicationsTable);
        applicationsTable.setFillsViewportHeight(true);
        
        JButton refreshBtn = new JButton("🔄 Refresh Application Status");
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(refreshBtn, BorderLayout.SOUTH);
        
        refreshBtn.addActionListener(e -> loadMyApplications());
        
        // Load applications when tab is selected
        panel.addPropertyChangeListener("ancestor", evt -> {
            if (evt.getNewValue() != null) {
                loadMyApplications();
            }
        });
        
        loadMyApplications();
        
        return panel;
    }
    
    private void loadMyApplications() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        new SwingWorker<Void, Void>() {
            JsonArray applicationsArray;
            String errorMessage = null;
            
            protected Void doInBackground() throws Exception {
                try {
                    String response = ApiClient.get("/api/v1/students/me/applications");
                    System.out.println("My applications response: " + response);
                    applicationsArray = JsonParser.parseString(response).getAsJsonArray();
                } catch (Exception e) {
                    errorMessage = e.getMessage();
                    applicationsArray = new JsonArray();
                }
                return null;
            }
            
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                applicationsTableModel.setRowCount(0);
                
                if (errorMessage != null) {
                    applicationsTableModel.addRow(new Object[]{
                        "⚠️", "Error", "", "Failed to load: " + errorMessage, ""
                    });
                    return;
                }
                
                if (applicationsArray != null && applicationsArray.size() > 0) {
                    for (int i = 0; i < applicationsArray.size(); i++) {
                        JsonObject app = applicationsArray.get(i).getAsJsonObject();
                        String status = app.get("status").getAsString();
                        String displayStatus = formatStatus(status);
                        
                        // Format date
                        String appliedDate = "N/A";
                        if (app.has("applied_at") && !app.get("applied_at").isJsonNull()) {
                            String dateStr = app.get("applied_at").getAsString();
                            appliedDate = dateStr.length() > 10 ? dateStr.substring(0, 10) : dateStr;
                        }
                        
                        Object[] row = {
                            app.get("id").getAsInt(),
                            app.has("drive_title") ? app.get("drive_title").getAsString() : "N/A",
                            app.has("company_name") ? app.get("company_name").getAsString() : "N/A",
                            displayStatus,
                            appliedDate
                        };
                        applicationsTableModel.addRow(row);
                    }
                } else {
                    applicationsTableModel.addRow(new Object[]{
                        "", "No applications found", "", "Apply to drives to see them here", ""
                    });
                }
            }
        }.execute();
    }
    
    private String formatStatus(String status) {
        switch (status) {
            case "PENDING": return "⏳ Pending Review";
            case "ROUND_1_PASS": return "✅ Round 1 Passed";
            case "ROUND_2_PASS": return "✅✅ Round 2 Passed";
            case "ROUND_3_PASS": return "✅✅✅ Round 3 Passed";
            case "SELECTED": return "🎉 SELECTED!";
            case "REJECTED": return "❌ Rejected";
            default: return "📋 " + status;
        }
    }
    
    // ==================== ANNOUNCEMENTS PANEL ====================
    private JPanel createAnnouncementsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        DefaultListModel<String> model = new DefaultListModel<>();
        JList<String> list = new JList<>(model);
        list.setFont(new Font("Arial", Font.PLAIN, 12));
        list.setFixedCellHeight(50);
        JScrollPane scrollPane = new JScrollPane(list);
        
        JButton loadBtn = new JButton("📢 Load Announcements");
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(loadBtn, BorderLayout.SOUTH);
        
        loadBtn.addActionListener(e -> {
            model.clear();
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            
            new SwingWorker<Void, String>() {
                protected Void doInBackground() throws Exception {
                    String response = ApiClient.get("/api/v1/announcements");
                    System.out.println("Announcements: " + response);
                    
                    JsonArray arr = JsonParser.parseString(response).getAsJsonArray();
                    for (int i = 0; i < arr.size(); i++) {
                        JsonObject a = arr.get(i).getAsJsonObject();
                        String title = a.get("title").getAsString();
                        String message = a.get("message").getAsString();
                        publish("📢 " + title);
                        publish("   " + message);
                        publish("----------------------------------------");
                    }
                    return null;
                }
                
                protected void process(java.util.List<String> chunks) {
                    for (String item : chunks) {
                        model.addElement(item);
                    }
                }
                
                protected void done() {
                    setCursor(Cursor.getDefaultCursor());
                    if (model.isEmpty()) {
                        model.addElement("No announcements available");
                    }
                }
            }.execute();
        });
        
        return panel;
    }
    
    // ==================== OFFERS PANEL ====================
    private JPanel createOffersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        String[] columns = {"Offer ID", "Company", "Drive", "Package (LPA)", "Status", "Valid Till"};
        offersTableModel = new DefaultTableModel(columns, 0);
        offersTable = new JTable(offersTableModel);
        offersTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(offersTable);
        offersTable.setFillsViewportHeight(true);
        
        JButton loadBtn = new JButton("🔄 Load Offers");
        JButton acceptBtn = new JButton("✅ Accept Offer");
        JButton rejectBtn = new JButton("❌ Reject Offer");
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnPanel.add(loadBtn);
        btnPanel.add(acceptBtn);
        btnPanel.add(rejectBtn);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        
        loadBtn.addActionListener(e -> loadOffers());
        acceptBtn.addActionListener(e -> updateOffer("ACCEPTED"));
        rejectBtn.addActionListener(e -> updateOffer("REJECTED"));
        
        // Load offers when tab is selected
        panel.addPropertyChangeListener("ancestor", evt -> {
            if (evt.getNewValue() != null) {
                loadOffers();
            }
        });
        
        return panel;
    }
    
    private void loadOffers() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        new SwingWorker<Void, Void>() {
            JsonArray offersArray;
            
            protected Void doInBackground() throws Exception {
                String response = ApiClient.get("/api/v1/offers/students/me");
                System.out.println("Offers response: " + response);
                offersArray = JsonParser.parseString(response).getAsJsonArray();
                return null;
            }
            
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                offersTableModel.setRowCount(0);
                
                if (offersArray != null && offersArray.size() > 0) {
                    for (int i = 0; i < offersArray.size(); i++) {
                        JsonObject o = offersArray.get(i).getAsJsonObject();
                        String status = o.get("status").getAsString();
                        String displayStatus = status.equals("PENDING") ? "⏳ Pending Decision" :
                                              (status.equals("ACCEPTED") ? "✅ ACCEPTED" : "❌ REJECTED");
                        
                        Object[] row = {
                            o.get("id").getAsInt(),
                            o.has("company_name") ? o.get("company_name").getAsString() : "Company",
                            o.get("title").getAsString(),
                            String.format("%.2f", o.get("package").getAsDouble()),
                            displayStatus,
                            o.has("valid_until") ? o.get("valid_until").getAsString() : "N/A"
                        };
                        offersTableModel.addRow(row);
                    }
                } else {
                    offersTableModel.addRow(new Object[]{"", "", "No offers available", "", "", ""});
                }
            }
        }.execute();
    }
    
    private void updateOffer(String status) {
        int row = offersTable.getSelectedRow();
        
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an offer first", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int offerId = (int) offersTableModel.getValueAt(row, 0);
        String currentStatus = (String) offersTableModel.getValueAt(row, 4);
        
        if (!currentStatus.contains("Pending")) {
            JOptionPane.showMessageDialog(this, "This offer has already been " + currentStatus, "Cannot Update", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to " + status.toLowerCase() + " this offer?\n\nThis action cannot be undone.", 
            "Confirm " + status, 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        new SwingWorker<Void, Void>() {
            boolean success = false;
            String responseMessage = "";
            
            protected Void doInBackground() throws Exception {
                try {
                    String json = "{ \"status\":\"" + status + "\" }";
                    String res = ApiClient.put("/api/v1/offers/" + offerId, json);
                    System.out.println("Offer update response: " + res);
                    success = true;
                    responseMessage = "Offer " + status.toLowerCase() + " successfully!";
                } catch (Exception ex) {
                    responseMessage = ex.getMessage();
                }
                return null;
            }
            
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                if (success) {
                    JOptionPane.showMessageDialog(MainFrame.this, responseMessage, "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadOffers(); // Refresh the offers list
                    loadMyApplications(); // Also refresh applications as status might have changed
                } else {
                    JOptionPane.showMessageDialog(MainFrame.this, "Failed to update offer: " + responseMessage, "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
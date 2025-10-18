import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;

public class RegPage extends javax.swing.JFrame {
    private ResultSet courses; // ResultSet passed from CourseReg page
    private String selectedLevel;
    private String selectedSession;
    private String selectedSemester;
    private DefaultTableModel tableModel;
    private JLabel totalUnitsLabel;
    
    // Database connection
    private Connection conn = null;
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String USER = "root";
    private static final String PASS = "Emmadom1234@";
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(RegPage.class.getName());

    
    public RegPage(String level, String session, String semester) {
        logger.info("RegPage constructor called with: " + level + ", " + session + ", " + semester);
        
        this.selectedLevel = level;
        this.selectedSession = session;
        this.selectedSemester = semester;
        
        try {
            logger.info("Calling initComponents()...");
            initComponents();
            logger.info("initComponents() completed successfully");
            
            logger.info("Calling setupTable()...");
            setupTable();
            logger.info("setupTable() completed successfully");
            
            logger.info("Calling populateFormFields()...");
            populateFormFields();
            logger.info("populateFormFields() completed successfully");
            
            // Use SwingUtilities.invokeLater to ensure components are fully loaded
            javax.swing.SwingUtilities.invokeLater(() -> {
                createAndPlaceTotalUnitsLabel();
            });
            
            logger.info("RegPage constructor completed successfully");
            
        } catch (Exception e) {
            logger.severe("Error in RegPage constructor at step: " + e.getClass().getSimpleName());
            logger.severe("Error message: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    // Default constructor (needed for main method)
    public RegPage() {
        initComponents();
        setupTable();
        setTitle("Register Courses!");
    }
    private void createAndPlaceTotalUnitsLabel() {
    totalUnitsLabel = new JLabel("Selected Courses: 0 | Total Units: 0");
    totalUnitsLabel.setFont(new java.awt.Font("Tahoma", 1, 12)); // Bold
    totalUnitsLabel.setForeground(java.awt.Color.BLACK);
    coursePanel.add(totalUnitsLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(1050, 280, 300, 30));
    totalUnitsLabel.setVisible(true);
}
    
    // Method to receive courses from CourseReg page
    public void setCourses(ResultSet courses) {
        this.courses = courses;
        loadCoursesToTable();
    }
    
    private void setupTable() {
        // Setup table model
        String[] columnNames = {"Select", "Course Code", "Course Name", "Unit Load"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0) return Boolean.class; // Checkbox column
                return String.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; // Only checkbox column is editable
            }
        };
        
        courses_table.setModel(tableModel);
        
        // Set column widths
        courses_table.getColumnModel().getColumn(0).setMaxWidth(60); // Select column
        courses_table.getColumnModel().getColumn(1).setPreferredWidth(120); // Course Code
        courses_table.getColumnModel().getColumn(2).setPreferredWidth(300); // Course Name
        courses_table.getColumnModel().getColumn(3).setMaxWidth(100); // Unit Load
        
        // Add listener to update total units when checkbox is changed
        tableModel.addTableModelListener(e -> updateTotalUnits());
    }
    
    private void populateFormFields() {
        try {
            logger.info("Checking UserSession data...");
            
            UserSession session = UserSession.getInstance();
            if (session == null) {
                logger.severe("UserSession.getInstance() returned null!");
                return;
            }
            
            String fullName = session.getFullName();
            logger.info("Full name from session: " + fullName);
            
            String regNo = session.getRegistrationNumber();
            logger.info("Reg no from session: " + regNo);
            
            // Populate student information from UserSession
            if (fullName != null && txt_name != null) {
                txt_name.setText(fullName.toUpperCase());
            } else {
                logger.warning("Either fullName is null (" + fullName + ") or txt_name is null (" + txt_name + ")");
            }
            
            if (regNo != null && txt_regno != null) {
                txt_regno.setText(regNo);
            } else {
                logger.warning("Either regNo is null (" + regNo + ") or txt_regno is null (" + txt_regno + ")");
            }
            
            // Set the combo boxes to show selected criteria
            if (selectedLevel != null && combo_level != null) {
                combo_level.setSelectedItem(selectedLevel);
            }
            
            if (selectedSession != null && combo_session != null) {
                combo_session.setSelectedItem(selectedSession);
            }
            
            if (selectedSemester != null && combo_semester != null) {
                combo_semester.setSelectedItem(selectedSemester);
            }
            
            // Make ALL form fields read-only/uneditable since they're pre-populated
            txt_name.setEditable(false);
            txt_regno.setEditable(false);
            combo_level.setEnabled(false);
            combo_session.setEnabled(false);
            combo_semester.setEnabled(false);
            
        } catch (Exception e) {
            logger.severe("Error in populateFormFields: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
        
    
    private void loadCoursesToTable() {
        if (courses == null) {
            JOptionPane.showMessageDialog(this, "No courses data available.");
            return;
        }
        
        try {
            // Clear existing rows
            tableModel.setRowCount(0);
            
            // Reset cursor to beginning
            courses.beforeFirst();
            
            // Add courses to table
            while (courses.next()) {
                Object[] row = {
                    Boolean.FALSE, // Checkbox - default unchecked
                    courses.getString("course_code"),
                    courses.getString("course_name"),
                    courses.getInt("unit_load")
                };
                tableModel.addRow(row);
            }
            
            updateTotalUnits();
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading courses: " + e.getMessage());
        }
    }
    
    
    private void updateTotalUnits() {
        int totalUnits = 0;
        int selectedCount = 0;
        
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Boolean selected = (Boolean) tableModel.getValueAt(i, 0);
            if (selected != null && selected) {
                try {
                    totalUnits += Integer.parseInt(tableModel.getValueAt(i, 3).toString());
                    selectedCount++;
                } catch (NumberFormatException e) {
                    logger.warning("Invalid unit load value at row " + i);
                }
            }
        }
        
        if (totalUnitsLabel != null) {
            totalUnitsLabel.setText("Selected Courses: " + selectedCount + " | Total Units: " + totalUnits);
        }
        // Enable/disable register button based on selection
        btn_Register.setEnabled(selectedCount > 0);
    }
    
    private void registerCourses() {
        List<String> selectedCourses = new ArrayList<>();
        int totalUnits = 0;
        
        // Get selected courses
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Boolean selected = (Boolean) tableModel.getValueAt(i, 0);
            if (selected != null && selected) {
                String courseCode = tableModel.getValueAt(i, 1).toString();
                int units = Integer.parseInt(tableModel.getValueAt(i, 3).toString());
                selectedCourses.add(courseCode);
                totalUnits += units;
            }
        }
        
        if (selectedCourses.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select at least one course to register.");
            return;
        }
        
        // Check if UserSession has required data
        if (UserSession.getInstance().getRegistrationNumber() == null || 
            UserSession.getInstance().getRegistrationNumber().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Registration number not available. Please login again.");
            return;
        }
        
        // Confirm registration
        int choice = JOptionPane.showConfirmDialog(this,
            "You are about to register for " + selectedCourses.size() + " courses (" + totalUnits + " units).\n" +
            "Selected courses: " + String.join(", ", selectedCourses) + "\n\n" +
            "Do you want to proceed?",
            "Confirm Registration",
            JOptionPane.YES_NO_OPTION);
        
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        
        // Register courses in database
        PreparedStatement pstmt = null;
        PreparedStatement checkStmt = null;
        try {
            conn = DriverManager.getConnection(DB_URL, USER, PASS);
            conn.setAutoCommit(false); // Start transaction
            
            // Check if courses are already registered for this student, level, session, and semester
            String checkQuery = "SELECT course_code FROM registrations WHERE reg_no = ? AND level = ? AND session = ? AND semester = ? AND course_code = ?";
            checkStmt = conn.prepareStatement(checkQuery);
            
            String insertQuery = "INSERT INTO registrations (reg_no, course_code, course_name, unit_load, level, session, semester, registration_date) " +
                               "VALUES (?, ?, ?, ?, ?, ?, ?, NOW())";
            pstmt = conn.prepareStatement(insertQuery);
            
            String regNo = UserSession.getInstance().getRegistrationNumber();
            List<String> duplicateCourses = new ArrayList<>();
            int registeredCount = 0;
            
            // Check each selected course and insert if not already registered
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                Boolean selected = (Boolean) tableModel.getValueAt(i, 0);
                if (selected != null && selected) {
                    String courseCode = tableModel.getValueAt(i, 1).toString();
                    
                    // Check if already registered
                    checkStmt.setString(1, regNo);
                    checkStmt.setString(2, selectedLevel);
                    checkStmt.setString(3, selectedSession);
                    checkStmt.setString(4, selectedSemester);
                    checkStmt.setString(5, courseCode);
                    
                    try (ResultSet rs = checkStmt.executeQuery()) {
                        if (rs.next()) {
                            duplicateCourses.add(courseCode);
                        } else {
                            // Insert new registration
                            pstmt.setString(1, regNo);
                            pstmt.setString(2, courseCode);
                            pstmt.setString(3, tableModel.getValueAt(i, 2).toString()); // course_name
                            try {
                                pstmt.setInt(4, Integer.parseInt(tableModel.getValueAt(i, 3).toString())); // unit_load
                            } catch (NumberFormatException e) {
                                pstmt.setInt(4, 0); // Default to 0 if parsing fails
                            }
                            pstmt.setString(5, selectedLevel);
                            pstmt.setString(6, selectedSession);
                            pstmt.setString(7, selectedSemester);
                            
                            pstmt.addBatch();
                            registeredCount++;
                   }
                    }
                }
            }
            
            if (registeredCount > 0) {
                pstmt.executeBatch();
                conn.commit(); // Commit transaction
            }
            
            // Show appropriate message
            StringBuilder message = new StringBuilder();
            if (registeredCount > 0) {
                message.append("Registration successful!\n")
                      .append("Registered ").append(registeredCount).append(" new courses.\n");
            }
            
            if (!duplicateCourses.isEmpty()) {
                message.append("The following courses were already registered: ")
                      .append(String.join(", ", duplicateCourses));
            }
            
            if (message.length() == 0) {
                message.append("All selected courses were already registered.");
            }
            
            JOptionPane.showMessageDialog(this,
                message.toString(),
                registeredCount > 0 ? "Success" : "Info",
                registeredCount > 0 ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
            
            // Go back to student dashboard only if registration was successful
            if (registeredCount > 0) {
                StudentDashboard dashboard = new StudentDashboard();
                dashboard.setVisible(true);
                this.dispose();
            }
            
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback(); // Rollback on error
            } catch (SQLException ex) {
                logger.severe("Error rolling back transaction: " + ex.getMessage());
            }
            
            logger.severe("Error during registration: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                "Error during registration: " + e.getMessage(),
                "Registration Error",
                JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                logger.severe("Error closing connection: " + e.getMessage());
            }
        }
    }
    
     private void addCourses() {
        // Implementation for adding additional courses
        // This could open a new dialog or refresh the course list
        JOptionPane.showMessageDialog(this, 
            "Add courses functionality to be implemented", 
            "Info", 
            JOptionPane.INFORMATION_MESSAGE);
    }
     
     // Override dispose to clean up resources
    @Override
    public void dispose() {
        try {
            if (courses != null && !courses.isClosed()) {
                courses.close();
            }
        } catch (SQLException e) {
            logger.warning("Error closing ResultSet: " + e.getMessage());
        }
        super.dispose();
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        txt_name = new javax.swing.JTextField();
        txt_regno = new javax.swing.JTextField();
        combo_semester = new javax.swing.JComboBox<>();
        combo_level = new javax.swing.JComboBox<>();
        combo_session = new javax.swing.JComboBox<>();
        jPanel3 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        coursePanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        courses_table = new javax.swing.JTable();
        btn_back = new javax.swing.JButton();
        btn_Register = new javax.swing.JButton();
        btn_addcourses = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Tahoma", 0, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("REGISTER COURSES");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 60, 330, 40));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 160));

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel2.setText("SESSION:");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(1080, 200, 80, 30));

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel3.setText("NAME:");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 210, 60, 30));

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel4.setText("REG NO:");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 260, 60, 30));

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel5.setText("LEVEL :");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 210, 60, 30));

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel6.setText("SEMESTER :");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 250, 80, 30));

        txt_name.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jPanel1.add(txt_name, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 212, 400, 30));

        txt_regno.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jPanel1.add(txt_regno, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 260, 140, 30));

        combo_semester.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "FIRST SEMESTER", "SECOND SEMESTER" }));
        combo_semester.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                combo_semesterActionPerformed(evt);
            }
        });
        jPanel1.add(combo_semester, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 250, 150, 30));

        combo_level.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "100 LEVEL", "200 LEVEL", "300 LEVEL", "400 LEVEL" }));
        combo_level.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                combo_levelActionPerformed(evt);
            }
        });
        jPanel1.add(combo_level, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 212, 150, 30));

        combo_session.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "2024/2025", "2023/2024", "2022/2023", "2021/2022", "2020/2021" }));
        combo_session.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                combo_sessionActionPerformed(evt);
            }
        });
        jPanel1.add(combo_session, new org.netbeans.lib.awtextra.AbsoluteConstraints(1160, 200, 140, 30));

        jPanel3.setBackground(new java.awt.Color(0, 102, 102));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("COURSES");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 10, 130, -1));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 350, 1590, 30));

        coursePanel.setBackground(new java.awt.Color(255, 255, 255));
        coursePanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        courses_table.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jScrollPane1.setViewportView(courses_table);

        coursePanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 20, 1270, 270));

        jPanel1.add(coursePanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 390, 1370, 320));

        btn_back.setBackground(new java.awt.Color(0, 102, 102));
        btn_back.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        btn_back.setForeground(new java.awt.Color(255, 255, 255));
        btn_back.setText("BACK");
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        jPanel1.add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 760, 350, -1));

        btn_Register.setBackground(new java.awt.Color(0, 102, 102));
        btn_Register.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        btn_Register.setForeground(new java.awt.Color(255, 255, 255));
        btn_Register.setText("REGISTER");
        btn_Register.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_RegisterActionPerformed(evt);
            }
        });
        jPanel1.add(btn_Register, new org.netbeans.lib.awtextra.AbsoluteConstraints(1010, 760, 350, -1));

        btn_addcourses.setBackground(new java.awt.Color(0, 102, 102));
        btn_addcourses.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        btn_addcourses.setForeground(new java.awt.Color(255, 255, 255));
        btn_addcourses.setText("ADD COURSES");
        btn_addcourses.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_addcoursesActionPerformed(evt);
            }
        });
        jPanel1.add(btn_addcourses, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 720, 160, 30));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 900));

        setBounds(0, 0, 1601, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void combo_semesterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_combo_semesterActionPerformed

    }//GEN-LAST:event_combo_semesterActionPerformed

    private void combo_levelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_combo_levelActionPerformed

    }//GEN-LAST:event_combo_levelActionPerformed

    private void combo_sessionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_combo_sessionActionPerformed

    }//GEN-LAST:event_combo_sessionActionPerformed

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed
        CourseReg back = new CourseReg();
        back.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_backActionPerformed

    private void btn_RegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_RegisterActionPerformed
        try {
            registerCourses();
            // Only refresh if Registration class exists and has the method
            
        } catch (Exception e) {
            logger.severe("Error in registration process: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                "An error occurred while registering courses: " + e.getMessage(),
                "Registration Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_RegisterActionPerformed

    private void btn_addcoursesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_addcoursesActionPerformed
        addCourses();
    }//GEN-LAST:event_btn_addcoursesActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new RegPage().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_Register;
    private javax.swing.JButton btn_addcourses;
    private javax.swing.JButton btn_back;
    private javax.swing.JComboBox<String> combo_level;
    private javax.swing.JComboBox<String> combo_semester;
    private javax.swing.JComboBox<String> combo_session;
    private javax.swing.JPanel coursePanel;
    private javax.swing.JTable courses_table;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField txt_name;
    private javax.swing.JTextField txt_regno;
    // End of variables declaration//GEN-END:variables
}

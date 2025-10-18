import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class CourseReg extends javax.swing.JFrame {
    private ResultSet courses = null; // ResultSet to store fetched courses
    private Connection conn = null; // Database connection object
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app"; // Database URL
    private static final String USER = "root"; // Database username
    private static final String PASS = "Emmadom1234@"; // Database password
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(CourseReg.class.getName());

    public CourseReg() {
        initComponents();
        setTitle("Select Course Registration Criteria");
    }
    
    // Method to validate if the selected level matches the student's current level
    private boolean validateStudentLevel(String selectedLevel) {
        String studentLevel = UserSession.getInstance().getLevel(); // Corrected: Added getInstance()
        
        if (!selectedLevel.equals(studentLevel)) {
            JOptionPane.showMessageDialog(this,
                "You can only register for courses in your current level (" + studentLevel + ").",
                "Invalid Level Selection",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    // Method to validate if registration period is open (you can implement your logic here)
    private boolean validateRegistrationPeriod(String session, String semester) {
        // For now, return true. You can add your registration period validation logic here
        // Example: check if current date is within registration period for the session/semester
        return true;
    }

    // Method to load courses based on selected level, session, and semester
    private boolean loadCourses() {
        String level = combo_level.getSelectedItem().toString(); // Get selected level
        String session = combo_session.getSelectedItem().toString(); // Get selected session
        String semester = combo_semester.getSelectedItem().toString(); // Get selected semester
        
        // Validate if the selected level matches the student's current level
        if (!validateStudentLevel(level)) {
            return false;
        }
        
        // Validate if the registration period is open for the selected session and semester
        if (!validateRegistrationPeriod(session, semester)) {
            return false;
        }
        
        closeResources();
        
        
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            conn = DriverManager.getConnection(DB_URL, USER, PASS); // Establish database connection
            
            // Check if the student has already registered for courses in the selected criteria
            String checkRegistrationQuery = "SELECT COUNT(*) as registration_count " +
                "FROM registrations " +
                "WHERE reg_no = ? AND level = ? AND session = ? AND semester = ?";
            
            try (PreparedStatement checkStmt = conn.prepareStatement(checkRegistrationQuery)) {
                String regno = UserSession.getInstance().getRegistrationNumber();
                checkStmt.setString(1, regno);
                checkStmt.setString(2, level);
                checkStmt.setString(3, session);
                checkStmt.setString(4, semester);
            
                try (ResultSet checkRs = checkStmt.executeQuery()) {
                    if (checkRs.next() && checkRs.getInt("registration_count") > 0) {
                        JOptionPane.showMessageDialog(this, 
                            "You have already registered for courses in this " + 
                            level + ", " + session + ", " + semester + " criteria.",
                            "Registration Exists",
                            JOptionPane.WARNING_MESSAGE);
                        return false;
                    }
                }
            }
            
            // Fetch courses for the selected level, session, and semester
            String sql = "SELECT course_code, course_name, unit_load FROM courses WHERE level = ? AND session = ? AND semester = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            pstmt.setString(1, level);
            pstmt.setString(2, session);
            pstmt.setString(3, semester);
            
            courses = pstmt.executeQuery(); // Execute the query and store the result
            
            // Check if any courses were found
            courses.last(); // Move to last row
            int rowCount = courses.getRow(); // Get row number (count)
            courses.beforeFirst(); // Reset to beginning
            
            if (rowCount == 0) {
                JOptionPane.showMessageDialog(this, "No courses found for the selected criteria.");
                return false;
            }
            
            logger.info("Total courses found: " + rowCount);
            JOptionPane.showMessageDialog(this, rowCount + " courses loaded successfully.");
            return true;
            
        } catch (ClassNotFoundException e) {
            logger.severe("MySQL JDBC Driver not found: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Database driver not found!", "System Error", JOptionPane.ERROR_MESSAGE);
            return false;
        } catch (SQLException e) {
            logger.severe("Database connection error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error fetching courses: " + e.getMessage());
            return false;
        }
        // NOTE: Don't close connection here as we need it for the next page
    }
    
    // Method to close database resources
    private void closeResources() {
        try {
            if (courses != null && !courses.isClosed()) {
                courses.close();
            }
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            logger.warning("Error closing database resources: " + e.getMessage());
        }
    }
    
    // Override dispose to ensure resources are cleaned up
    @Override
    public void dispose() {
        closeResources();
        super.dispose();
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        combo_semester = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        combo_level = new javax.swing.JComboBox<>();
        btn_back = new javax.swing.JButton();
        btn_load = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        combo_session = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Tahoma", 0, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("CONFIRM REGISTRATION PAGE");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 80, 510, 40));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 180));

        jPanel3.setBackground(new java.awt.Color(0, 102, 102));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        combo_semester.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        combo_semester.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "FIRST SEMESTER", "SECOND SEMESTER" }));
        combo_semester.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                combo_semesterActionPerformed(evt);
            }
        });
        jPanel3.add(combo_semester, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 270, 380, -1));

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("SEMESTER");
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 230, 80, -1));

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("LEVEL");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 80, 80, -1));

        combo_level.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        combo_level.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "100 LEVEL", "200 LEVEL", "300 LEVEL", "400 LEVEL" }));
        combo_level.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                combo_levelActionPerformed(evt);
            }
        });
        jPanel3.add(combo_level, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 120, 380, -1));

        btn_back.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        btn_back.setText("BACK");
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        jPanel3.add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 420, 110, -1));

        btn_load.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        btn_load.setText("LOAD COURSES");
        btn_load.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_loadActionPerformed(evt);
            }
        });
        jPanel3.add(btn_load, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 370, 170, 30));

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("SESSION");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 160, 80, -1));

        combo_session.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        combo_session.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "2024/2025", "2023/2024", "2022/2023", "2021/2022", "2020/2021" }));
        combo_session.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                combo_sessionActionPerformed(evt);
            }
        });
        jPanel3.add(combo_session, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 190, 380, -1));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 280, 670, 470));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1580, 900));

        setBounds(0, 0, 1601, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void combo_semesterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_combo_semesterActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_combo_semesterActionPerformed

    private void combo_levelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_combo_levelActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_combo_levelActionPerformed

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed
        CourseRegistration reg = new CourseRegistration();
        reg.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_backActionPerformed

    private void btn_loadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_loadActionPerformed
        String selectedSession = combo_session.getSelectedItem().toString();
        String selectedSemester = combo_semester.getSelectedItem().toString();
        String selectedLevel = combo_level.getSelectedItem().toString();

        // Load courses and open the RegPage if successful
        if (loadCourses()) {
            try {
                RegPage regPage = new RegPage(
                    selectedLevel,
                    selectedSession,
                    selectedSemester
                );
                regPage.setCourses(courses); // Pass the fetched courses to RegPage
                regPage.setVisible(true);
                this.dispose(); // This will call our overridden dispose method
            } catch (Exception e) {
                logger.severe("Error opening registration page: " + e.getMessage());
                JOptionPane.showMessageDialog(this,
                    "Error opening registration page: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                closeResources(); // Clean up resources if RegPage creation fails
            }
        }
    }//GEN-LAST:event_btn_loadActionPerformed

    private void combo_sessionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_combo_sessionActionPerformed

    }//GEN-LAST:event_combo_sessionActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new CourseReg().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_back;
    private javax.swing.JButton btn_load;
    private javax.swing.JComboBox<String> combo_level;
    private javax.swing.JComboBox<String> combo_semester;
    private javax.swing.JComboBox<String> combo_session;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    // End of variables declaration//GEN-END:variables
}

import java.awt.Color;
import javax.swing.JOptionPane;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;


public class AdminDashboard extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdminDashboard.class.getName());

    
    public AdminDashboard() {
        initComponents();
        setTitle("Admin Dashboard");
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        panel_submitted = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        lbl_allocate = new javax.swing.JLabel();
        panel_allocate = new javax.swing.JPanel();
        lbl_add_drop = new javax.swing.JLabel();
        panel_manageusers = new javax.swing.JPanel();
        lbl_manageusers = new javax.swing.JLabel();
        btn_logout = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("ADMINISTRATOR DASHBOARD");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 60, 680, 80));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 200));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        panel_submitted.setBackground(new java.awt.Color(0, 102, 102));
        panel_submitted.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel4.setBackground(new java.awt.Color(0, 102, 102));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        panel_submitted.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 310, 420, 270));

        lbl_allocate.setBackground(new java.awt.Color(255, 255, 255));
        lbl_allocate.setFont(new java.awt.Font("Segoe UI", 0, 34)); // NOI18N
        lbl_allocate.setForeground(new java.awt.Color(255, 255, 255));
        lbl_allocate.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_allocate.setText("<html><div style='text-align: center;'>ALLOCATE LECTURERS <br> TO COURSES</div></html>");
        lbl_allocate.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbl_allocateMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lbl_allocateMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                lbl_allocateMouseExited(evt);
            }
        });
        panel_submitted.add(lbl_allocate, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 26, 370, 220));

        jPanel1.add(panel_submitted, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 140, 420, 270));

        panel_allocate.setBackground(new java.awt.Color(0, 102, 102));
        panel_allocate.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbl_add_drop.setFont(new java.awt.Font("Segoe UI", 0, 35)); // NOI18N
        lbl_add_drop.setForeground(new java.awt.Color(255, 255, 255));
        lbl_add_drop.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_add_drop.setText("ADD / DROP COURSES");
        lbl_add_drop.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbl_add_dropMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lbl_add_dropMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                lbl_add_dropMouseExited(evt);
            }
        });
        panel_allocate.add(lbl_add_drop, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 30, 410, 210));

        jPanel1.add(panel_allocate, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 140, 420, 270));

        panel_manageusers.setBackground(new java.awt.Color(0, 102, 102));
        panel_manageusers.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbl_manageusers.setFont(new java.awt.Font("Segoe UI", 0, 35)); // NOI18N
        lbl_manageusers.setForeground(new java.awt.Color(255, 255, 255));
        lbl_manageusers.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_manageusers.setText("MANAGE USERS ");
        lbl_manageusers.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbl_manageusersMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lbl_manageusersMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                lbl_manageusersMouseExited(evt);
            }
        });
        panel_manageusers.add(lbl_manageusers, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 30, 410, 210));

        jPanel1.add(panel_manageusers, new org.netbeans.lib.awtextra.AbsoluteConstraints(1100, 140, 420, 270));

        btn_logout.setBackground(new java.awt.Color(0, 102, 102));
        btn_logout.setForeground(new java.awt.Color(255, 255, 255));
        btn_logout.setText("LOGOUT");
        btn_logout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_logoutActionPerformed(evt);
            }
        });
        jPanel1.add(btn_logout, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 550, 340, 30));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 200, 1590, 700));

        setBounds(0, 0, 1606, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void lbl_allocateMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_allocateMouseEntered
        Color clr = new Color(0,51,51);
        panel_submitted.setBackground(clr);
    }//GEN-LAST:event_lbl_allocateMouseEntered

    private void lbl_allocateMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_allocateMouseExited
        Color clr = new Color(0,102,102);
        panel_submitted.setBackground(clr);
    }//GEN-LAST:event_lbl_allocateMouseExited

    private void lbl_add_dropMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_add_dropMouseEntered
        Color clr = new Color(0,51,51);
        panel_allocate.setBackground(clr);
    }//GEN-LAST:event_lbl_add_dropMouseEntered

    private void lbl_add_dropMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_add_dropMouseExited
        Color clr = new Color(0,102,102);
        panel_allocate.setBackground(clr);
    }//GEN-LAST:event_lbl_add_dropMouseExited

    private void lbl_manageusersMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_manageusersMouseEntered
        Color clr = new Color(0,51,51);
        panel_manageusers.setBackground(clr);
    }//GEN-LAST:event_lbl_manageusersMouseEntered

    private void lbl_manageusersMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_manageusersMouseExited
        Color clr = new Color(0,102,102);
        panel_manageusers.setBackground(clr);
    }//GEN-LAST:event_lbl_manageusersMouseExited

    private void lbl_add_dropMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_add_dropMouseClicked
        InsertDelete add = new InsertDelete();
        add.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_add_dropMouseClicked

    private void lbl_allocateMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_allocateMouseClicked
        AssignCourses courses = new AssignCourses();
        courses.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_allocateMouseClicked

    private void btn_logoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_logoutActionPerformed
        FirstPage first = new FirstPage();
        first.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_logoutActionPerformed

    private void lbl_manageusersMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_manageusersMouseClicked
        // Create options for the dialog
    Object[] options = {"Students", "Lecturers", "Cancel"};
    
    // Show option dialog
    int choice = JOptionPane.showOptionDialog(
        this,
        "Which users do you want to manage?",
        "Manage Users",
        JOptionPane.YES_NO_CANCEL_OPTION,
        JOptionPane.QUESTION_MESSAGE,
        null,
        options,
        options[0]
    );
    
    // Handle user choice
    if (choice == 0) {
        // Students selected - check if there are pending students first
        if (hasPendingStudents()) {
            ApproveNewStudent approveStudent = new ApproveNewStudent();
            approveStudent.setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "No pending student registrations at the moment.",
                "No Pending Requests",
                JOptionPane.INFORMATION_MESSAGE);
            // Stay on current page - don't dispose
        }
    } else if (choice == 1) {
        // Lecturers selected - check if there are pending lecturers first
        if (hasPendingLecturers()) {
            ApproveNewLecturer approveLecturer = new ApproveNewLecturer();
            approveLecturer.setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "No pending lecturer registrations at the moment.",
                "No Pending Requests",
                JOptionPane.INFORMATION_MESSAGE);
            // Stay on current page - don't dispose
        }
    }
    // If Cancel or dialog closed, do nothing
}

// Helper method to check if there are pending students
private boolean hasPendingStudents() {
    String query = "SELECT COUNT(*) as count FROM pending_students WHERE status = 'PENDING'";
    
    try (Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/assignment_app", "root", "Emmadom1234@");
         PreparedStatement pstmt = conn.prepareStatement(query);
         ResultSet rs = pstmt.executeQuery()) {
        
        if (rs.next()) {
            return rs.getInt("count") > 0;
        }
        
    } catch (SQLException e) {
        Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, 
            "Error checking pending students", e);
        JOptionPane.showMessageDialog(this,
            "Error checking pending students: " + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE);
    }
    
    return false;
}

// Helper method to check if there are pending lecturers
private boolean hasPendingLecturers() {
    String query = "SELECT COUNT(*) as count FROM pending_lecturers WHERE status = 'PENDING'";
    
    try (Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/assignment_app", "root", "Emmadom1234@");
         PreparedStatement pstmt = conn.prepareStatement(query);
         ResultSet rs = pstmt.executeQuery()) {
        
        if (rs.next()) {
            return rs.getInt("count") > 0;
        }
        
    } catch (SQLException e) {
        Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, 
            "Error checking pending lecturers", e);
        JOptionPane.showMessageDialog(this,
            "Error checking pending lecturers: " + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE);
    }
    
    return false;
    }//GEN-LAST:event_lbl_manageusersMouseClicked

    
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new AdminDashboard().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_logout;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JLabel lbl_add_drop;
    private javax.swing.JLabel lbl_allocate;
    private javax.swing.JLabel lbl_manageusers;
    private javax.swing.JPanel panel_allocate;
    private javax.swing.JPanel panel_manageusers;
    private javax.swing.JPanel panel_submitted;
    // End of variables declaration//GEN-END:variables
}

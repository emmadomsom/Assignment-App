import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ViewStudentOffering extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ViewStudentOffering.class.getName());
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String USER = "root";
    private static final String PASS = "Emmadom1234@";
    
    private String lecturerId;

    public ViewStudentOffering() {
        this(LecturerSession.getInstance().getLecturerId());
    }

    
    public ViewStudentOffering(String lecturerId) {
        this.lecturerId = lecturerId;
        initComponents();
        loadLecturerCourses();
        setTitle("View Student Offering Course");
    }
    
    private void loadLecturerCourses() {
        // Extract numeric part if lecturerId is in format "LECTURER001"
        String numericLecturerId = extractLecturerNumber(lecturerId);
        
        String query = """
            SELECT DISTINCT
                c.course_code,
                c.course_name,
                (SELECT COUNT(DISTINCT r.reg_no) 
                 FROM registrations r 
                 WHERE r.course_code = c.course_code) as student_count
            FROM courses c
            INNER JOIN assignments a ON c.course_code = a.course_code
            WHERE a.lecturer_id = ? OR a.lecturer_id = ?
            GROUP BY c.course_code, c.course_name
            ORDER BY c.course_code
            LIMIT 2
        """;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, lecturerId);
            pstmt.setString(2, numericLecturerId);
            
            ResultSet rs = pstmt.executeQuery();
            
            int courseIndex = 0;
            
            while (rs.next() && courseIndex < 2) {
                String courseCode = rs.getString("course_code");
                String courseName = rs.getString("course_name");
                int studentCount = rs.getInt("student_count");
                
                if (courseIndex == 0) {
                    // First course
                    lbl_coursecode1.setText(courseCode);
                    lbl_noofstudent1.setText(String.valueOf(studentCount));
                    lbl_noofstudent1.setFont(new Font("Segoe UI", Font.BOLD, 48));
                    panel_course1.setVisible(true);
                    
                    // Store course name as tooltip
                    panel_course1.setToolTipText(courseName);
                    
                     } else if (courseIndex == 1) {
                    // Second course
                    lbl_coursecode2.setText(courseCode);
                    lbl_noofstudents2.setText(String.valueOf(studentCount));
                    lbl_noofstudents2.setFont(new Font("Segoe UI", Font.BOLD, 48));
                    lbl_noofstudents2.setHorizontalAlignment(SwingConstants.CENTER);
                    panel_course2.setVisible(true);
                    
                    // Store course name as tooltip
                    panel_course2.setToolTipText(courseName);
                }
                
                courseIndex++;
            }
            
             // Hide panels if courses not found
            if (courseIndex == 0) {
                // No courses assigned
                panel_course1.setVisible(false);
                panel_course2.setVisible(false);
                JOptionPane.showMessageDialog(this,
                    "You have not been assigned to any courses yet.",
                    "No Courses",
                    JOptionPane.INFORMATION_MESSAGE);
            } else if (courseIndex == 1) {
                // Only one course assigned
                panel_course2.setVisible(false);
            }
            
            logger.info("Loaded " + courseIndex + " courses for lecturer: " + lecturerId);
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading lecturer courses", e);
            JOptionPane.showMessageDialog(this,
                "Error loading courses: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private String extractLecturerNumber(String fullLecturerId) {
        if (fullLecturerId != null && fullLecturerId.startsWith("LECTURER")) {
            return fullLecturerId.substring(8);
        }
        return fullLecturerId;
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        panel_course1 = new javax.swing.JPanel();
        lbl_noofstudent1 = new javax.swing.JLabel();
        lbl_coursecode1 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        panel_course2 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lbl_coursecode2 = new javax.swing.JLabel();
        lbl_noofstudents2 = new javax.swing.JLabel();
        btn_back = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setForeground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("VIEW STUDENT OFFERING COURSE");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 60, 760, 80));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 180));

        panel_course1.setBackground(new java.awt.Color(0, 102, 102));
        panel_course1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                panel_course1MouseClicked(evt);
            }
        });
        panel_course1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbl_noofstudent1.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        lbl_noofstudent1.setForeground(new java.awt.Color(255, 255, 255));
        lbl_noofstudent1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panel_course1.add(lbl_noofstudent1, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 210, 140, 60));

        lbl_coursecode1.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        lbl_coursecode1.setForeground(new java.awt.Color(255, 255, 255));
        lbl_coursecode1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panel_course1.add(lbl_coursecode1, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 80, 360, 50));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 30)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("COURSE :");
        panel_course1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 20, 140, 40));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 30)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("NUMBER OF STUDENTS :");
        panel_course1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 150, 340, 40));

        jPanel1.add(panel_course1, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 330, 450, 320));

        panel_course2.setBackground(new java.awt.Color(0, 102, 102));
        panel_course2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                panel_course2MouseClicked(evt);
            }
        });
        panel_course2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 30)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("COURSE :");
        panel_course2.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 20, 140, 40));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 30)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("NUMBER OF STUDENTS :");
        panel_course2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 150, 340, 40));

        lbl_coursecode2.setFont(new java.awt.Font("Segoe UI", 0, 30)); // NOI18N
        lbl_coursecode2.setForeground(new java.awt.Color(255, 255, 255));
        lbl_coursecode2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        panel_course2.add(lbl_coursecode2, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 80, 350, 50));

        lbl_noofstudents2.setForeground(new java.awt.Color(255, 255, 255));
        panel_course2.add(lbl_noofstudents2, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 210, 190, 70));

        jPanel1.add(panel_course2, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 330, 450, 320));

        btn_back.setBackground(new java.awt.Color(0, 102, 102));
        btn_back.setForeground(new java.awt.Color(255, 255, 255));
        btn_back.setText("BACK");
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        jPanel1.add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 743, 270, 30));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 900));

        setBounds(0, 0, 1606, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void panel_course1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panel_course1MouseClicked
      String courseCode = lbl_coursecode1.getText();
        String courseName = panel_course1.getToolTipText(); // Get course name from tooltip
        
        if (courseCode != null && !courseCode.isEmpty()) {
            // Open StudentsOfferingCourse window with course details
            StudentsOfferingCourse studentListWindow = new StudentsOfferingCourse(courseCode, courseName);
            studentListWindow.setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "No course information available.",
                "Error",
                JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_panel_course1MouseClicked

    private void panel_course2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panel_course2MouseClicked
        String courseCode = lbl_coursecode2.getText();
        String courseName = panel_course2.getToolTipText(); // Get course name from tooltip
        
        if (courseCode != null && !courseCode.isEmpty()) {
            // Open StudentsOfferingCourse window with course details
            StudentsOfferingCourse studentListWindow = new StudentsOfferingCourse(courseCode, courseName);
            studentListWindow.setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "No course information available.",
                "Error",
                JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_panel_course2MouseClicked

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed
        LecturerDashboard dashboard = new LecturerDashboard();
        dashboard.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_backActionPerformed

    
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new ViewStudentOffering().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_back;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel lbl_coursecode1;
    private javax.swing.JLabel lbl_coursecode2;
    private javax.swing.JLabel lbl_noofstudent1;
    private javax.swing.JLabel lbl_noofstudents2;
    private javax.swing.JPanel panel_course1;
    private javax.swing.JPanel panel_course2;
    // End of variables declaration//GEN-END:variables
}

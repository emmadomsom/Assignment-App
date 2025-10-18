
import java.awt.Color;


public class StudentDashboard extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(StudentDashboard.class.getName());

    
    public StudentDashboard() {
    initComponents();
    setTitle("Student Dashboard");
    String name = UserSession.getInstance().getFullName();
    txt_name.setText(name.toUpperCase());
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        panel_previous = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        lbl_previous = new javax.swing.JLabel();
        panel_pending = new javax.swing.JPanel();
        lbl_pending = new javax.swing.JLabel();
        panel_courses = new javax.swing.JPanel();
        lbl_courses = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txt_name = new javax.swing.JTextField();
        btn_logout = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("STUDENT ASSIGNMENT DASHBOARD");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 60, 820, 80));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 200));

        panel_previous.setBackground(new java.awt.Color(0, 102, 102));
        panel_previous.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel4.setBackground(new java.awt.Color(0, 102, 102));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        panel_previous.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 310, 420, 270));

        lbl_previous.setBackground(new java.awt.Color(255, 255, 255));
        lbl_previous.setFont(new java.awt.Font("Segoe UI", 0, 34)); // NOI18N
        lbl_previous.setForeground(new java.awt.Color(255, 255, 255));
        lbl_previous.setText("PREVIOUS ASSIGNMENT");
        lbl_previous.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbl_previousMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lbl_previousMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                lbl_previousMouseExited(evt);
            }
        });
        panel_previous.add(lbl_previous, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 36, 370, 200));

        jPanel1.add(panel_previous, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 350, 420, 270));

        panel_pending.setBackground(new java.awt.Color(0, 102, 102));
        panel_pending.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbl_pending.setFont(new java.awt.Font("Segoe UI", 0, 35)); // NOI18N
        lbl_pending.setForeground(new java.awt.Color(255, 255, 255));
        lbl_pending.setText("PENDING ASSIGNMENT");
        lbl_pending.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbl_pendingMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lbl_pendingMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                lbl_pendingMouseExited(evt);
            }
        });
        panel_pending.add(lbl_pending, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, 380, 210));

        jPanel1.add(panel_pending, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 350, 420, 270));

        panel_courses.setBackground(new java.awt.Color(0, 102, 102));
        panel_courses.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbl_courses.setFont(new java.awt.Font("Segoe UI", 0, 34)); // NOI18N
        lbl_courses.setForeground(new java.awt.Color(255, 255, 255));
        lbl_courses.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_courses.setText("COURSES OFFERED");
        lbl_courses.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbl_coursesMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lbl_coursesMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                lbl_coursesMouseExited(evt);
            }
        });
        panel_courses.add(lbl_courses, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 380, 230));

        jPanel1.add(panel_courses, new org.netbeans.lib.awtextra.AbsoluteConstraints(1090, 350, 420, 270));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 102, 102));
        jLabel2.setText("WELCOME");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 220, 190, 50));

        txt_name.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        txt_name.setForeground(new java.awt.Color(0, 102, 102));
        txt_name.setBorder(null);
        txt_name.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_nameActionPerformed(evt);
            }
        });
        jPanel1.add(txt_name, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 220, 530, 60));

        btn_logout.setBackground(new java.awt.Color(0, 102, 102));
        btn_logout.setForeground(new java.awt.Color(255, 255, 255));
        btn_logout.setText("LOGOUT");
        btn_logout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_logoutActionPerformed(evt);
            }
        });
        jPanel1.add(btn_logout, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 750, 340, 30));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 900));

        setBounds(0, 0, 1606, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void lbl_previousMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_previousMouseEntered
        Color clr = new Color(0,51,51);
        panel_previous.setBackground(clr);
    }//GEN-LAST:event_lbl_previousMouseEntered

    private void lbl_previousMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_previousMouseExited
        Color clr = new Color(0,102,102);
        panel_previous.setBackground(clr);
    }//GEN-LAST:event_lbl_previousMouseExited

    private void lbl_pendingMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_pendingMouseEntered
        Color clr = new Color(0,51,51);
        panel_pending.setBackground(clr);
    }//GEN-LAST:event_lbl_pendingMouseEntered

    private void lbl_pendingMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_pendingMouseExited
        Color clr = new Color(0,102,102);
        panel_pending.setBackground(clr);
    }//GEN-LAST:event_lbl_pendingMouseExited

    private void lbl_coursesMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_coursesMouseEntered
        Color clr = new Color(0,51,51);
        panel_courses.setBackground(clr);
    }//GEN-LAST:event_lbl_coursesMouseEntered

    private void lbl_coursesMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_coursesMouseExited
        Color clr = new Color(0,102,102);
        panel_courses.setBackground(clr);
    }//GEN-LAST:event_lbl_coursesMouseExited

    private void lbl_coursesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_coursesMouseClicked
        CourseRegistration course = new CourseRegistration();
        course.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_coursesMouseClicked

    private void txt_nameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_nameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_nameActionPerformed

    private void lbl_pendingMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_pendingMouseClicked
        AvailableAssignments available = new AvailableAssignments();
        available.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_pendingMouseClicked

    private void btn_logoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_logoutActionPerformed
        FirstPage first = new FirstPage();
        first.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_logoutActionPerformed

    private void lbl_previousMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_previousMouseClicked
        ViewPreviousAssignments assignment = new ViewPreviousAssignments();
        assignment.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_previousMouseClicked

    
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new StudentDashboard().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_logout;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JLabel lbl_courses;
    private javax.swing.JLabel lbl_pending;
    private javax.swing.JLabel lbl_previous;
    private javax.swing.JPanel panel_courses;
    private javax.swing.JPanel panel_pending;
    private javax.swing.JPanel panel_previous;
    private javax.swing.JTextField txt_name;
    // End of variables declaration//GEN-END:variables
}

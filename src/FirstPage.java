
import java.awt.Color;
import javax.swing.JOptionPane;


public class FirstPage extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FirstPage.class.getName());

    
    public FirstPage() {
        initComponents();
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        panel_admin = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        lbl_admin = new javax.swing.JLabel();
        panel_student = new javax.swing.JPanel();
        lbl_student = new javax.swing.JLabel();
        panel_lecturer = new javax.swing.JPanel();
        lbl_lecturer = new javax.swing.JLabel();
        btn_register = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("COURSE ASSIGNMENT SUBMISSION AND MARKING SYSTEM");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 80, 1000, 60));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 200));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 102, 102));
        jLabel2.setText("LOGIN AS :");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 280, 190, 50));

        panel_admin.setBackground(new java.awt.Color(0, 102, 102));
        panel_admin.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel4.setBackground(new java.awt.Color(0, 102, 102));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        panel_admin.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 310, 420, 270));

        lbl_admin.setBackground(new java.awt.Color(255, 255, 255));
        lbl_admin.setFont(new java.awt.Font("Segoe UI", 0, 40)); // NOI18N
        lbl_admin.setForeground(new java.awt.Color(255, 255, 255));
        lbl_admin.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_admin.setText("ADMINISTRATOR");
        lbl_admin.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbl_adminMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lbl_adminMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                lbl_adminMouseExited(evt);
            }
        });
        panel_admin.add(lbl_admin, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 16, 390, 250));

        jPanel1.add(panel_admin, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 400, 430, 280));

        panel_student.setBackground(new java.awt.Color(0, 102, 102));
        panel_student.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbl_student.setFont(new java.awt.Font("Segoe UI", 0, 40)); // NOI18N
        lbl_student.setForeground(new java.awt.Color(255, 255, 255));
        lbl_student.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_student.setText("STUDENT");
        lbl_student.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbl_studentMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lbl_studentMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                lbl_studentMouseExited(evt);
            }
        });
        panel_student.add(lbl_student, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 30, 360, 230));

        jPanel1.add(panel_student, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 400, 390, 280));

        panel_lecturer.setBackground(new java.awt.Color(0, 102, 102));
        panel_lecturer.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbl_lecturer.setFont(new java.awt.Font("Segoe UI", 0, 40)); // NOI18N
        lbl_lecturer.setForeground(new java.awt.Color(255, 255, 255));
        lbl_lecturer.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_lecturer.setText("LECTURER");
        lbl_lecturer.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbl_lecturerMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lbl_lecturerMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                lbl_lecturerMouseExited(evt);
            }
        });
        panel_lecturer.add(lbl_lecturer, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 20, 380, 250));

        jPanel1.add(panel_lecturer, new org.netbeans.lib.awtextra.AbsoluteConstraints(1130, 400, 390, 280));

        btn_register.setBackground(new java.awt.Color(0, 102, 102));
        btn_register.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_register.setForeground(new java.awt.Color(255, 255, 255));
        btn_register.setText("REGISTER");
        btn_register.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_registerActionPerformed(evt);
            }
        });
        jPanel1.add(btn_register, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 770, 340, 30));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("NEW MEMBER?");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 740, 110, 20));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 900));

        setBounds(0, 0, 1601, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void lbl_adminMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_adminMouseEntered
        Color clr = new Color(0,51,51);
        panel_admin.setBackground(clr);
    }//GEN-LAST:event_lbl_adminMouseEntered

    private void lbl_adminMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_adminMouseExited
        Color clr = new Color(0,102,102);
        panel_admin.setBackground(clr);
    }//GEN-LAST:event_lbl_adminMouseExited

    private void lbl_studentMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_studentMouseClicked
        StudentLogin login = new StudentLogin();
        login.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_studentMouseClicked

    private void lbl_studentMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_studentMouseEntered
        Color clr = new Color(0,51,51);
        panel_student.setBackground(clr);
    }//GEN-LAST:event_lbl_studentMouseEntered

    private void lbl_studentMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_studentMouseExited
        Color clr = new Color(0,102,102);
        panel_student.setBackground(clr);
    }//GEN-LAST:event_lbl_studentMouseExited

    private void lbl_lecturerMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_lecturerMouseEntered
        Color clr = new Color(0,51,51);
        panel_lecturer.setBackground(clr);
    }//GEN-LAST:event_lbl_lecturerMouseEntered

    private void lbl_lecturerMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_lecturerMouseExited
        Color clr = new Color(0,102,102);
        panel_lecturer.setBackground(clr);
    }//GEN-LAST:event_lbl_lecturerMouseExited

    private void lbl_adminMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_adminMouseClicked
        AdminLogin login = new AdminLogin();
        login.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_adminMouseClicked

    private void lbl_lecturerMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_lecturerMouseClicked
        LecturerLogin login = new LecturerLogin();
        login.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_lecturerMouseClicked

    private void btn_registerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_registerActionPerformed
        // Create options for the dialog
    Object[] options = {"Student", "Lecturer", "Cancel"};
    
    // Show option dialog
    int choice = JOptionPane.showOptionDialog(
        this,
        "Which type of account do you want to create?",
        "Account Registration",
        JOptionPane.YES_NO_CANCEL_OPTION,
        JOptionPane.QUESTION_MESSAGE,
        null,
        options,
        options[0]
    );
    
    // Handle user choice
    if (choice == 0) {
        // Student selected
        NewStudent studentReg = new NewStudent();
        studentReg.setVisible(true);
        this.dispose();
    } else if (choice == 1) {
        // Lecturer selected
        NewLecturer lecturerReg = new NewLecturer();
        lecturerReg.setVisible(true);
        this.dispose();
    }
    // If Cancel or dialog closed, do nothing
    }//GEN-LAST:event_btn_registerActionPerformed

    
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new FirstPage().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_register;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JLabel lbl_admin;
    private javax.swing.JLabel lbl_lecturer;
    private javax.swing.JLabel lbl_student;
    private javax.swing.JPanel panel_admin;
    private javax.swing.JPanel panel_lecturer;
    private javax.swing.JPanel panel_student;
    // End of variables declaration//GEN-END:variables
}

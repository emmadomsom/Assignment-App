
import java.awt.Color;


public class CourseRegistration extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(CourseRegistration.class.getName());

    
    public CourseRegistration() {
        initComponents();
        setTitle("Select Course Registration Option");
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
        lbl_register = new javax.swing.JLabel();
        btn_back = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("COURSE REGISTRATION PAGE");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 60, 660, 80));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 200));

        panel_previous.setBackground(new java.awt.Color(0, 102, 102));
        panel_previous.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel4.setBackground(new java.awt.Color(0, 102, 102));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        panel_previous.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 310, 420, 270));

        lbl_previous.setBackground(new java.awt.Color(255, 255, 255));
        lbl_previous.setFont(new java.awt.Font("Segoe UI", 0, 34)); // NOI18N
        lbl_previous.setForeground(new java.awt.Color(255, 255, 255));
        lbl_previous.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_previous.setText("<html>\n  VIEW PREVIOUS <br> REGISTRATION\n</html>\n");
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
        panel_previous.add(lbl_previous, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 36, 430, 240));

        jPanel1.add(panel_previous, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 310, 470, 300));

        panel_pending.setBackground(new java.awt.Color(0, 102, 102));
        panel_pending.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbl_register.setFont(new java.awt.Font("Segoe UI", 0, 35)); // NOI18N
        lbl_register.setForeground(new java.awt.Color(255, 255, 255));
        lbl_register.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_register.setText("REGISTER COURSES");
        lbl_register.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbl_registerMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lbl_registerMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                lbl_registerMouseExited(evt);
            }
        });
        panel_pending.add(lbl_register, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, 430, 250));

        jPanel1.add(panel_pending, new org.netbeans.lib.awtextra.AbsoluteConstraints(930, 310, 470, 300));

        btn_back.setText("BACK");
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        jPanel1.add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 733, 120, 30));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 900));

        setBounds(0, 0, 1601, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void lbl_previousMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_previousMouseEntered
        Color clr = new Color(0,51,51);
        panel_previous.setBackground(clr);
    }//GEN-LAST:event_lbl_previousMouseEntered

    private void lbl_previousMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_previousMouseExited
        Color clr = new Color(0,102,102);
        panel_previous.setBackground(clr);
    }//GEN-LAST:event_lbl_previousMouseExited

    private void lbl_registerMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_registerMouseEntered
        Color clr = new Color(0,51,51);
        panel_pending.setBackground(clr);
    }//GEN-LAST:event_lbl_registerMouseEntered

    private void lbl_registerMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_registerMouseExited
        Color clr = new Color(0,102,102);
        panel_pending.setBackground(clr);
    }//GEN-LAST:event_lbl_registerMouseExited

    private void lbl_registerMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_registerMouseClicked
        CourseReg reg = new CourseReg();
        reg.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_registerMouseClicked

    private void lbl_previousMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_previousMouseClicked
        PreviousReg reg = new PreviousReg();
        reg.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_previousMouseClicked

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed
        StudentDashboard student = new StudentDashboard();
        student.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_backActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new CourseRegistration().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_back;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JLabel lbl_previous;
    private javax.swing.JLabel lbl_register;
    private javax.swing.JPanel panel_pending;
    private javax.swing.JPanel panel_previous;
    // End of variables declaration//GEN-END:variables
}

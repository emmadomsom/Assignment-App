
import java.awt.Color;


public class InsertDelete extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(InsertDelete.class.getName());

    
    public InsertDelete() {
        initComponents();
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        insertPanel = new javax.swing.JPanel();
        lbl_insert = new javax.swing.JLabel();
        deletePanel = new javax.swing.JPanel();
        lbl_delete = new javax.swing.JLabel();
        btn_back = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(0, 102, 102));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 36)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("INSERT/DELETE COURSES");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 70, 430, 50));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1580, 180));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        insertPanel.setBackground(new java.awt.Color(0, 102, 102));
        insertPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbl_insert.setFont(new java.awt.Font("Tahoma", 0, 36)); // NOI18N
        lbl_insert.setForeground(new java.awt.Color(255, 255, 255));
        lbl_insert.setText("INSERT COURSES");
        lbl_insert.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbl_insertMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lbl_insertMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                lbl_insertMouseExited(evt);
            }
        });
        insertPanel.add(lbl_insert, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 40, 330, 170));

        jPanel2.add(insertPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 190, 470, 260));

        deletePanel.setBackground(new java.awt.Color(0, 102, 102));
        deletePanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbl_delete.setFont(new java.awt.Font("Tahoma", 0, 36)); // NOI18N
        lbl_delete.setForeground(new java.awt.Color(255, 255, 255));
        lbl_delete.setText("DELETE COURSES");
        lbl_delete.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbl_deleteMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lbl_deleteMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                lbl_deleteMouseExited(evt);
            }
        });
        deletePanel.add(lbl_delete, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 50, 330, 170));

        jPanel2.add(deletePanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(930, 190, 480, 260));

        btn_back.setBackground(new java.awt.Color(0, 102, 102));
        btn_back.setForeground(new java.awt.Color(255, 255, 255));
        btn_back.setText("BACK");
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        jPanel2.add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 560, 660, 40));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 180, 1580, 720));

        setBounds(0, 0, 1601, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void lbl_insertMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_insertMouseClicked
        InsertCourses insert = new InsertCourses();
        insert.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_insertMouseClicked

    private void lbl_insertMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_insertMouseEntered
        Color clr = new Color(0,51,51);
        insertPanel.setBackground(clr);
    }//GEN-LAST:event_lbl_insertMouseEntered

    private void lbl_insertMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_insertMouseExited
        Color clr = new Color(0,102,102);
        insertPanel.setBackground(clr);
    }//GEN-LAST:event_lbl_insertMouseExited

    private void lbl_deleteMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_deleteMouseClicked
        DeleteCourses delete = new DeleteCourses();
        delete.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_deleteMouseClicked

    private void lbl_deleteMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_deleteMouseEntered
        Color clr = new Color(0,51,51);
        deletePanel.setBackground(clr);
    }//GEN-LAST:event_lbl_deleteMouseEntered

    private void lbl_deleteMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_deleteMouseExited
        Color clr = new Color(0,102,102);
        deletePanel.setBackground(clr);
    }//GEN-LAST:event_lbl_deleteMouseExited

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed
        AdminDashboard admin = new AdminDashboard();
        admin.setVisible(true);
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
        java.awt.EventQueue.invokeLater(() -> new InsertDelete().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_back;
    private javax.swing.JPanel deletePanel;
    private javax.swing.JPanel insertPanel;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel lbl_delete;
    private javax.swing.JLabel lbl_insert;
    // End of variables declaration//GEN-END:variables
}

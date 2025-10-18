
import java.awt.Color;


public class LecturerDashboard extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(LecturerDashboard.class.getName());

    
    public LecturerDashboard() {
        initComponents();
        setTitle("Lecturer's Dashboard");
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        panel_submitted = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        lbl_submitted = new javax.swing.JLabel();
        panel_allocate = new javax.swing.JPanel();
        lbl_allocate = new javax.swing.JLabel();
        panel_previous = new javax.swing.JPanel();
        lbl_previous = new javax.swing.JLabel();
        btn_logout = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("LECTURER ASSIGNMENT DASHBOARD");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 70, 820, 80));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 200));

        panel_submitted.setBackground(new java.awt.Color(0, 102, 102));
        panel_submitted.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel4.setBackground(new java.awt.Color(0, 102, 102));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        panel_submitted.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 310, 420, 270));

        lbl_submitted.setBackground(new java.awt.Color(255, 255, 255));
        lbl_submitted.setFont(new java.awt.Font("Segoe UI", 0, 34)); // NOI18N
        lbl_submitted.setForeground(new java.awt.Color(255, 255, 255));
        lbl_submitted.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_submitted.setText("<html><div style='text-align: center;'>VIEW SUBMITTED <br> ASSIGNMENT</div></html>");
        lbl_submitted.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbl_submittedMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lbl_submittedMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                lbl_submittedMouseExited(evt);
            }
        });
        panel_submitted.add(lbl_submitted, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 26, 370, 220));

        jPanel1.add(panel_submitted, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 350, 420, 270));

        panel_allocate.setBackground(new java.awt.Color(0, 102, 102));
        panel_allocate.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbl_allocate.setFont(new java.awt.Font("Segoe UI", 0, 35)); // NOI18N
        lbl_allocate.setForeground(new java.awt.Color(255, 255, 255));
        lbl_allocate.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_allocate.setText(" ALLOCATE ASSIGNMENT");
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
        panel_allocate.add(lbl_allocate, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 30, 410, 210));

        jPanel1.add(panel_allocate, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 350, 420, 270));

        panel_previous.setBackground(new java.awt.Color(0, 102, 102));
        panel_previous.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbl_previous.setFont(new java.awt.Font("Segoe UI", 0, 34)); // NOI18N
        lbl_previous.setForeground(new java.awt.Color(255, 255, 255));
        lbl_previous.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_previous.setText("<html><div style='text-align: center;'>VIEW STUDENTS <br> OFFERING THE COURSE  <br>/ REPORTS</div></html>");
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
        panel_previous.add(lbl_previous, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 380, 230));

        jPanel1.add(panel_previous, new org.netbeans.lib.awtextra.AbsoluteConstraints(1090, 350, 420, 270));

        btn_logout.setBackground(new java.awt.Color(0, 102, 102));
        btn_logout.setForeground(new java.awt.Color(255, 255, 255));
        btn_logout.setText("LOGOUT");
        btn_logout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_logoutActionPerformed(evt);
            }
        });
        jPanel1.add(btn_logout, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 750, 340, 30));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1590, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 900, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 900, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        setBounds(0, 0, 1606, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void lbl_submittedMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_submittedMouseEntered
        Color clr = new Color(0,51,51);
        panel_submitted.setBackground(clr);
    }//GEN-LAST:event_lbl_submittedMouseEntered

    private void lbl_submittedMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_submittedMouseExited
        Color clr = new Color(0,102,102);
        panel_submitted.setBackground(clr);
    }//GEN-LAST:event_lbl_submittedMouseExited

    private void lbl_allocateMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_allocateMouseEntered
        Color clr = new Color(0,51,51);
        panel_allocate.setBackground(clr);
    }//GEN-LAST:event_lbl_allocateMouseEntered

    private void lbl_allocateMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_allocateMouseExited
        Color clr = new Color(0,102,102);
        panel_allocate.setBackground(clr);
    }//GEN-LAST:event_lbl_allocateMouseExited

    private void lbl_previousMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_previousMouseEntered
        Color clr = new Color(0,51,51);
        panel_previous.setBackground(clr);
    }//GEN-LAST:event_lbl_previousMouseEntered

    private void lbl_previousMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_previousMouseExited
        Color clr = new Color(0,102,102);
        panel_previous.setBackground(clr);
    }//GEN-LAST:event_lbl_previousMouseExited

    private void lbl_allocateMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_allocateMouseClicked
        GiveAssignment give = new GiveAssignment();
        give.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_allocateMouseClicked

    private void lbl_submittedMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_submittedMouseClicked
        ViewSubmittedAssignments assignment = new ViewSubmittedAssignments();
        assignment.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_submittedMouseClicked

    private void btn_logoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_logoutActionPerformed
        FirstPage first = new FirstPage();
        first.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_logoutActionPerformed

    private void lbl_previousMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_previousMouseClicked
        OfferingCourse_Or_Report student = new OfferingCourse_Or_Report();
        student.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_previousMouseClicked

    
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new LecturerDashboard().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_logout;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JLabel lbl_allocate;
    private javax.swing.JLabel lbl_previous;
    private javax.swing.JLabel lbl_submitted;
    private javax.swing.JPanel panel_allocate;
    private javax.swing.JPanel panel_previous;
    private javax.swing.JPanel panel_submitted;
    // End of variables declaration//GEN-END:variables
}

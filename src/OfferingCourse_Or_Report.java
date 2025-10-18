
public class OfferingCourse_Or_Report extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(OfferingCourse_Or_Report.class.getName());

    
    public OfferingCourse_Or_Report() {
        initComponents();
        setTitle("View Students Offering Course or Reports");
    }

   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        lbl_view = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        lbl_viewresults = new javax.swing.JLabel();
        btn_back = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("STUDENTS OFFERING COURSE/ VIEW RESULTS");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 60, 1000, 80));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 200));

        jPanel3.setBackground(new java.awt.Color(0, 102, 102));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbl_view.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        lbl_view.setForeground(new java.awt.Color(255, 255, 255));
        lbl_view.setText("<html><div style='text-align: center;'>VIEW STUDENTS <br> OFFERING THE COURSE </div></html>");
        lbl_view.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbl_viewMouseClicked(evt);
            }
        });
        jPanel3.add(lbl_view, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 20, 430, 300));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 320, 490, 340));

        jPanel4.setBackground(new java.awt.Color(0, 102, 102));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbl_viewresults.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        lbl_viewresults.setForeground(new java.awt.Color(255, 255, 255));
        lbl_viewresults.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_viewresults.setText("VIEW RESULTS");
        lbl_viewresults.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lbl_viewresultsMouseClicked(evt);
            }
        });
        jPanel4.add(lbl_viewresults, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 19, 450, 300));

        jPanel1.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 320, 490, 340));

        btn_back.setBackground(new java.awt.Color(0, 102, 102));
        btn_back.setForeground(new java.awt.Color(255, 255, 255));
        btn_back.setText("BACK");
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        jPanel1.add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 770, 200, 30));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1580, 900));

        setBounds(0, 0, 1601, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void lbl_viewMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_viewMouseClicked
        ViewStudentOffering student = new ViewStudentOffering();
        student.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_viewMouseClicked

    private void lbl_viewresultsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lbl_viewresultsMouseClicked
        ViewResults results = new ViewResults();
        results.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_lbl_viewresultsMouseClicked

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed
        LecturerDashboard dashboard = new LecturerDashboard();
        dashboard.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_backActionPerformed

    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new OfferingCourse_Or_Report().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_back;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JLabel lbl_view;
    private javax.swing.JLabel lbl_viewresults;
    // End of variables declaration//GEN-END:variables
}

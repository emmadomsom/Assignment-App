import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.io.File;

public class ViewPreviousAssignments extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ViewPreviousAssignments.class.getName());
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String USER = "root";
    private static final String PASS = "Emmadom1234@";
    
    private String studentId; // This will be the reg_no
    private DefaultTableModel tableModel;
    
    public ViewPreviousAssignments() {
        this(UserSession.getInstance().getRegNo());
    }
    
    public ViewPreviousAssignments(String studentId) {
        this.studentId = studentId;
        initComponents();
        setupTable();
        loadCourses();
        setTitle("View Previous Assignment");
    }
    
    private void setupTable() {
        String[] columnNames = {
            "Course Code",
            "Course Title",
            "View Previous Submitted Assignments"
        };
        
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2; // Only the action column
            }
        };
        
        tbl_submittedassignments.setModel(tableModel);
        tbl_submittedassignments.setRowHeight(45);
        
        // Set column widths
        tbl_submittedassignments.getColumnModel().getColumn(0).setPreferredWidth(150);
        tbl_submittedassignments.getColumnModel().getColumn(1).setPreferredWidth(600);
        tbl_submittedassignments.getColumnModel().getColumn(2).setPreferredWidth(300);
        
        // Set up button renderer and editor
        tbl_submittedassignments.getColumn("View Previous Submitted Assignments").setCellRenderer(new ButtonRenderer());
        tbl_submittedassignments.getColumn("View Previous Submitted Assignments").setCellEditor(new ButtonEditor(new JCheckBox()));
    }
    
    private void loadCourses() {
        String query = """
            SELECT DISTINCT 
                c.course_code,
                c.course_name,
                COUNT(DISTINCT a.assignment_id) as assignment_count
            FROM registrations r
            INNER JOIN courses c ON r.course_code = c.course_code
            INNER JOIN assignments a ON c.course_code = a.course_code
            INNER JOIN assignment_submissions s ON a.assignment_id = s.assignment_id
            INNER JOIN students st ON s.student_id = st.student_id
            WHERE r.reg_no = ? AND st.reg_no = ?
            GROUP BY c.course_code, c.course_name
            HAVING assignment_count > 0
            ORDER BY c.course_code
            """;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, studentId);
            pstmt.setString(2, studentId);
            
            ResultSet rs = pstmt.executeQuery();
            
            tableModel.setRowCount(0);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("course_code"),
                    rs.getString("course_name"),
                    "View Assignments"
                };
                tableModel.addRow(row);
            }
            
            logger.info("Loaded " + tableModel.getRowCount() + " courses with submissions");
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading courses", e);
            JOptionPane.showMessageDialog(this,
                "Error loading courses: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Button Renderer
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "View Assignments" : value.toString());
            setBackground(new Color(0, 102, 102));
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            return this;
        }
    }
    
    // Button Editor
    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean clicked;
        private int row;
        
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBackground(new Color(0, 102, 102));
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Segoe UI", Font.BOLD, 13));
            
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    fireEditingStopped();
                }
            });
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.row = row;
            label = (value == null) ? "View Assignments" : value.toString();
            button.setText(label);
            clicked = true;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            if (clicked) {
                String courseCode = (String) tableModel.getValueAt(row, 0);
                String courseTitle = (String) tableModel.getValueAt(row, 1);
                openAssignmentDetailsDialog(courseCode, courseTitle);
            }
            clicked = false;
            return label;
        }
        
        private void openAssignmentDetailsDialog(String courseCode, String courseTitle) {
            ViewPreviousAssignmentDialog dialog = new ViewPreviousAssignmentDialog(
                ViewPreviousAssignments.this, 
                courseCode, 
                courseTitle, 
                studentId
            );
            dialog.setVisible(true);
        }
        
        @Override
        public boolean stopCellEditing() {
            clicked = false;
            return super.stopCellEditing();
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbl_submittedassignments = new javax.swing.JTable();
        btn_back = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("VIEW PREVIOUS ASSIGNMENTS");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 50, 680, 70));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 150));

        tbl_submittedassignments.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tbl_submittedassignments);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 270, 1350, 240));

        btn_back.setBackground(new java.awt.Color(0, 102, 102));
        btn_back.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_back.setForeground(new java.awt.Color(255, 255, 255));
        btn_back.setText("BACK");
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        jPanel1.add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 650, 400, 40));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 900));

        setBounds(0, 0, 1601, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed
        StudentDashboard dashboard = new StudentDashboard();
        dashboard.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_backActionPerformed

    
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new ViewPreviousAssignments().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_back;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tbl_submittedassignments;
    // End of variables declaration//GEN-END:variables
}

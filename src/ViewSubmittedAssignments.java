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

public class ViewSubmittedAssignments extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ViewSubmittedAssignments.class.getName());
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String USER = "root";
    private static final String PASS = "Emmadom1234@";
    
    private String lecturerId;
    private DefaultTableModel tableModel;
    
    public ViewSubmittedAssignments() {
        this(LecturerSession.getInstance().getLecturerId());
    }
    
    public ViewSubmittedAssignments(String lecturerId) {
        this.lecturerId = lecturerId;
        initComponents();
        setupTable();
        loadAssignments();
        setTitle("View Submitted Assignments");
    }
    
    private void setupTable() {
        String[] columnNames = {
            "Status",
            "Course Code",
            "Assignment Title", 
            "Deadline",
            "Submissions",
            "Total Students",
            "Actions"
        };
        
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Only Actions column
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 6) return JButton.class;
                return String.class;
            }
        };
        
        tbl_assignments.setModel(tableModel);
        tbl_assignments.setRowHeight(40);
        
        // Enable tooltips for the table
        ToolTipManager.sharedInstance().setInitialDelay(100);
        ToolTipManager.sharedInstance().setDismissDelay(10000);
        
        // Set column widths
        tbl_assignments.getColumnModel().getColumn(0).setPreferredWidth(60);
        tbl_assignments.getColumnModel().getColumn(1).setPreferredWidth(100);
        tbl_assignments.getColumnModel().getColumn(2).setPreferredWidth(280);
        tbl_assignments.getColumnModel().getColumn(3).setPreferredWidth(130);
        tbl_assignments.getColumnModel().getColumn(4).setPreferredWidth(90);
        tbl_assignments.getColumnModel().getColumn(5).setPreferredWidth(100);
        tbl_assignments.getColumnModel().getColumn(6).setPreferredWidth(120);
        
        // Set up custom renderer for Status column
        tbl_assignments.getColumn("Status").setCellRenderer(new StatusRenderer());
        
        // Set up button renderer and editor
        tbl_assignments.getColumn("Actions").setCellRenderer(new ButtonRenderer());
        tbl_assignments.getColumn("Actions").setCellEditor(new ButtonEditor(new JCheckBox()));
    }
    
    private void loadAssignments() {
        String numericLecturerId = extractLecturerNumber(lecturerId);
        
        String query = """
            SELECT 
                a.assignment_id,
                a.course_code,
                a.assignment_title,
                a.deadline,
                a.marks_published,
                c.course_name,
                (SELECT COUNT(*) 
                 FROM assignment_submissions sub 
                 WHERE sub.assignment_id = a.assignment_id) as submission_count,
                (SELECT COUNT(DISTINCT r.reg_no) 
                 FROM registrations r 
                 WHERE r.course_code = a.course_code) as total_students,
                (SELECT COUNT(*) 
                 FROM assignment_submissions sub 
                 WHERE sub.assignment_id = a.assignment_id 
                 AND sub.marks_obtained IS NOT NULL) as graded_count
            FROM assignments a
            LEFT JOIN courses c ON a.course_code = c.course_code
            WHERE a.lecturer_id = ? OR a.lecturer_id = ?
            ORDER BY a.deadline DESC
            """;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, lecturerId);
            pstmt.setString(2, numericLecturerId);
            
            ResultSet rs = pstmt.executeQuery();
            
            tableModel.setRowCount(0);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            while (rs.next()) {
                boolean marksPublished = rs.getBoolean("marks_published");
                int submissionCount = rs.getInt("submission_count");
                int gradedCount = rs.getInt("graded_count");
                
                // Determine status
                String status;
                if (marksPublished) {
                    status = "PUBLISHED";
                } else if (submissionCount > 0 && gradedCount == submissionCount) {
                    status = "GRADED";
                } else if (submissionCount > 0 && gradedCount > 0) {
                    status = "PARTIAL";
                } else if (submissionCount > 0) {
                    status = "PENDING";
                } else {
                    status = "NO_SUBMISSIONS";
                }
                
                Object[] row = {
                    status,
                    rs.getString("course_code"),
                    rs.getString("assignment_title"),
                    rs.getTimestamp("deadline").toLocalDateTime().format(formatter),
                    rs.getInt("submission_count"),
                    rs.getInt("total_students"),
                    "View Submissions"
                };
                tableModel.addRow(row);
            }
            
            logger.info("Loaded " + tableModel.getRowCount() + " assignments");
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading assignments", e);
            JOptionPane.showMessageDialog(this,
                "Error loading assignments: " + e.getMessage(),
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
    
    // Status Renderer - Shows colored checkmarks based on status
    class StatusRenderer extends JLabel implements TableCellRenderer {
        public StatusRenderer() {
            setOpaque(true);
            setHorizontalAlignment(CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 24));
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            String status = (String) value;
            
            if (isSelected) {
                setBackground(table.getSelectionBackground());
            } else {
                setBackground(Color.WHITE);
            }
            
            switch (status) {
                case "PUBLISHED":
                    setText("✓");
                    setForeground(new Color(0, 153, 0)); // Green checkmark
                    setToolTipText("<html><b style='color: green;'>✓ COMPLETED</b><br/>Marks have been published to students</html>");
                    break;
                case "GRADED":
                    setText("✓");
                    setForeground(new Color(255, 140, 0)); // Orange checkmark
                    setToolTipText("<html><b style='color: orange;'>✓ NOT YET PUBLISHED</b><br/>All submissions graded, awaiting publication</html>");
                    break;
                case "PARTIAL":
                    setText("✓");
                    setForeground(new Color(255, 200, 0)); // Yellow checkmark
                    setToolTipText("<html><b style='color: orange;'>✓ PARTIALLY GRADED</b><br/>Some submissions still need grading</html>");
                    break;
                case "PENDING":
                    setText("✗");
                    setForeground(new Color(200, 0, 0)); // Red X
                    setToolTipText("<html><b style='color: red;'>✗ PENDING</b><br/>Submissions received but not yet graded</html>");
                    break;
                case "NO_SUBMISSIONS":
                    setText("");
                    setForeground(Color.GRAY);
                    setToolTipText("<html><b style='color: gray;'>NO SUBMISSIONS</b><br/>No student has submitted this assignment yet</html>");
                    break;
                default:
                    setText("");
                    setForeground(Color.BLACK);
                    setToolTipText(null);
            }
            
            return this;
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
            setText((value == null) ? "View" : value.toString());
            setBackground(new Color(0, 102, 102));
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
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
            button.setFont(new Font("Segoe UI", Font.BOLD, 12));
            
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
            label = (value == null) ? "View" : value.toString();
            button.setText(label);
            clicked = true;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            if (clicked) {
                // Adjusted column indices due to new Status column
                String courseCode = (String) tableModel.getValueAt(row, 1);
                String assignmentTitle = (String) tableModel.getValueAt(row, 2);
                 
                int assignmentId = getAssignmentId(courseCode, assignmentTitle);
                
                if (assignmentId > 0) {
                    SubmittedAssignment submittedWindow = new SubmittedAssignment(assignmentId, courseCode, assignmentTitle);
                    submittedWindow.setVisible(true);
                    ViewSubmittedAssignments.this.dispose();
                } else {
                    JOptionPane.showMessageDialog(ViewSubmittedAssignments.this,
                        "Error loading assignment details",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
            
            clicked = false;
            return label;
        }
        
        private int getAssignmentId(String courseCode, String assignmentTitle) {
            String query = "SELECT assignment_id FROM assignments WHERE course_code = ? AND assignment_title = ?";
            
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setString(1, courseCode);
                pstmt.setString(2, assignmentTitle);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    return rs.getInt("assignment_id");
                }
                
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error getting assignment ID", e);
            }
            
            return -1;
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
        tbl_assignments = new javax.swing.JTable();
        btn_back = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("VIEW SUBMITTED ASSIGNMENTS");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 60, 720, 80));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 180));

        tbl_assignments.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tbl_assignments);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 260, 1290, 470));

        btn_back.setBackground(new java.awt.Color(0, 102, 102));
        btn_back.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_back.setForeground(new java.awt.Color(255, 255, 255));
        btn_back.setText("BACK");
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        jPanel1.add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 770, 510, 40));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 900));

        setBounds(0, 0, 1601, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed
        LecturerDashboard dashboard = new LecturerDashboard();
        dashboard.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_backActionPerformed

    
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new ViewSubmittedAssignments().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_back;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tbl_assignments;
    // End of variables declaration//GEN-END:variables
}

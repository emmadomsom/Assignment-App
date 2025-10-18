import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.swing.filechooser.FileNameExtensionFilter;

public class AvailableAssignments extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AvailableAssignments.class.getName());

    // Database connection parameters
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String USER = "root";
    private static final String PASS = "Emmadom1234@";
    
    private String currentStudentId;
    private DefaultTableModel tableModel;
    
   // Default constructor
    public AvailableAssignments() {
        this(UserSession.getInstance().getRegNo()); // Get reg_no from UserSession instance
    }
    
    // Constructor with student ID parameter
    public AvailableAssignments(String studentId) {
        this.currentStudentId = studentId;
        System.out.println("DEBUG: AvailableAssignments created with studentId: '" + studentId + "'");
        initComponents();
        setupAssignmentTable();
        loadAssignments();
        setTitle("View Available Assignments");
    }
    
    private void setupAssignmentTable() {
        // Create table model with assignment columns
        String[] columnNames = {
            "Course Code", 
            "Assignment Title", 
            "Lecturer Name", 
            "Deadline", 
            "Marks", 
            "Status",
            "Actions"
        };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 6) return JButton.class; // Actions column
                return String.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Only Actions column is editable
            }
        };
        
        // Configure the existing table from initComponents
        tbl_assignment.setModel(tableModel);
        tbl_assignment.setRowHeight(40);
        
        // Set column widths
        tbl_assignment.getColumnModel().getColumn(0).setPreferredWidth(100); // Course Code
        tbl_assignment.getColumnModel().getColumn(1).setPreferredWidth(200); // Assignment Title
        tbl_assignment.getColumnModel().getColumn(2).setPreferredWidth(150); // Lecturer Name
        tbl_assignment.getColumnModel().getColumn(3).setPreferredWidth(150); // Deadline
        tbl_assignment.getColumnModel().getColumn(4).setPreferredWidth(80);  // Marks
        tbl_assignment.getColumnModel().getColumn(5).setPreferredWidth(100); // Status
        tbl_assignment.getColumnModel().getColumn(6).setPreferredWidth(120); // Actions
        
        // Set up button renderer and editor for Actions column
        tbl_assignment.getColumn("Actions").setCellRenderer(new AssignmentButtonRenderer());
        tbl_assignment.getColumn("Actions").setCellEditor(new AssignmentButtonEditor());
    }
    
    private void loadAssignments() {
    System.out.println("DEBUG: currentStudentId = '" + currentStudentId + "'");
    System.out.println("DEBUG: currentStudentId length = " + currentStudentId.length());
    
    try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
        
        // DEBUG: Print what we're searching for
        System.out.println("DEBUG: Searching for student: " + currentStudentId);
        
        // Query to get assignments for courses the student registered for
        String query = """
            SELECT 
                a.assignment_id,
                a.course_code,
                a.assignment_title,
                a.deadline,
                a.total_marks,
                a.resubmission_allowed,
                COALESCE(l.full_name, 'Unknown Lecturer') as lecturer_name,
                COALESCE(sub.submission_status, 'Not Submitted') as status
            FROM assignments a
            LEFT JOIN lecturer_login l ON a.lecturer_id = l.lecturer_id
            LEFT JOIN assignment_submissions sub ON a.assignment_id = sub.assignment_id 
                AND sub.student_id = (SELECT student_id FROM students WHERE reg_no = ?)
            WHERE a.course_code IN (
                SELECT course_code FROM registrations WHERE reg_no = ?
            )
            ORDER BY a.deadline ASC
            """;
        
        PreparedStatement pstmt = conn.prepareStatement(query);
        pstmt.setString(1, currentStudentId);
        pstmt.setString(2, currentStudentId);
        
        // DEBUG: Print the actual query
        System.out.println("DEBUG: Executing query: " + pstmt.toString());
        
        ResultSet rs = pstmt.executeQuery();
        
        // Clear existing rows
        tableModel.setRowCount(0);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        int count = 0;
        while (rs.next()) {
            count++;
            Timestamp deadline = rs.getTimestamp("deadline");
            String formattedDeadline = deadline.toLocalDateTime().format(formatter);
            
            // DEBUG: Print each assignment found
            System.out.println("DEBUG: Found assignment - " + rs.getString("course_code") + ": " + rs.getString("assignment_title"));
            
            Object[] row = {
                rs.getString("course_code"),
                rs.getString("assignment_title"),
                rs.getString("lecturer_name"),
                formattedDeadline,
                rs.getInt("total_marks"),
                rs.getString("status"),
                "View" // Button text
            };
            
            tableModel.addRow(row);
        }
        
        System.out.println("DEBUG: Total assignments found: " + count);
        logger.info("Loaded " + tableModel.getRowCount() + " assignments for student: " + currentStudentId);
        
        if (count == 0) {
            System.out.println("DEBUG: No assignments found. Check if:");
            System.out.println("  1. Student has registrations in 'registrations' table");
            System.out.println("  2. Assignments exist for those course codes");
            System.out.println("  3. reg_no matches exactly (check for spaces/case)");
        }
        
    } catch (SQLException e) {
        logger.severe("Error loading assignments: " + e.getMessage());
        e.printStackTrace(); // Print full stack trace
        JOptionPane.showMessageDialog(this, 
            "Error loading assignments: " + e.getMessage(), 
            "Database Error", 
            JOptionPane.ERROR_MESSAGE);
    }
}
    
    // Button Renderer for assignment actions
    class AssignmentButtonRenderer extends JButton implements TableCellRenderer {
        public AssignmentButtonRenderer() {
            setOpaque(true);
            setBackground(new Color(0, 102, 102));
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText(value == null ? "View" : value.toString());
            return this;
        }
    }
    
    // Button Editor for assignment actions
    class AssignmentButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        private int currentRow;
        
        public AssignmentButtonEditor() {
            super(new JCheckBox());
            button = new JButton();
            button.setOpaque(true);
            button.setBackground(new Color(0, 102, 102));
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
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
            label = value == null ? "View" : value.toString();
            button.setText(label);
            isPushed = true;
            currentRow = row;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                viewAssignmentDetails(currentRow);
            }
            isPushed = false;
            return label;
        }
        
        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
    
    private void viewAssignmentDetails(int row) {
        String courseCode = tableModel.getValueAt(row, 0).toString();
        String assignmentTitle = tableModel.getValueAt(row, 1).toString();
        
        // Get assignment ID for this row
        int assignmentId = getAssignmentId(courseCode, assignmentTitle);
        
        if (assignmentId != -1) {
            AssignmentDetailDialog dialog = new AssignmentDetailDialog(this, assignmentId, currentStudentId);
            dialog.setVisible(true);
            
            // Refresh the table after dialog closes
            loadAssignments();
        } else {
            JOptionPane.showMessageDialog(this,
                "Could not retrieve assignment details.",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private int getAssignmentId(String courseCode, String assignmentTitle) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            String query = "SELECT assignment_id FROM assignments WHERE course_code = ? AND assignment_title = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, courseCode);
            pstmt.setString(2, assignmentTitle);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("assignment_id");
            }
        } catch (SQLException e) {
            logger.warning("Error getting assignment ID: " + e.getMessage());
        }
        return -1;
    }
    
    // Method to refresh the assignments table (can be called from outside)
    public void refreshAssignments() {
        loadAssignments();
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbl_assignment = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("AVAILABLE ASSIGNMENTS");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 50, 580, 80));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 170));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tbl_assignment.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tbl_assignment);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 50, 1150, -1));

        jButton1.setBackground(new java.awt.Color(0, 102, 102));
        jButton1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("BACK");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 510, 390, 40));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 170, 1580, 730));

        setBounds(0, 0, 1601, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        StudentDashboard dash = new StudentDashboard();
        dash.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton1ActionPerformed

    
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new AvailableAssignments().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tbl_assignment;
    // End of variables declaration//GEN-END:variables
}

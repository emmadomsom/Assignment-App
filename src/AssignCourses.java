
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class AssignCourses extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AssignCourses.class.getName());
    // Database connection
    private Connection conn = null;
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String USER = "root";
    private static final String PASS = "Emmadom1234@";
    
    // Table components
    private DefaultTableModel tableModel;
    private JTable lecturerTable;
    
    // Track course assignments (lecturerId -> List of assigned courses)
    private Map<String, List<String>> courseAssignments;
    
    
    public AssignCourses() {
    // Initialize the courseAssignments Map FIRST
    courseAssignments = new HashMap<>();
    
    initComponents();
    setupTable();
    loadLecturers();  // Now this can safely use courseAssignments
    setTitle("Admin Allocate Courses to Lecturers");
    
    logger.info("AssignCourses initialized successfully");
    }
    private void setupTable() {
        // Setup table model with columns
        String[] columnNames = {"Lecturer ID", "Lecturer Name", "Department", "Assigned Courses", "Actions"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 4) return JButton.class; // Actions column for buttons
                return String.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4; // Only Actions column is editable (for button clicks)
            }
        };
        
        // Create and configure table
        lecturerTable = new JTable(tableModel);
        lecturerTable.setRowHeight(40); // Taller rows to accommodate buttons
        
        // Set column widths
        lecturerTable.getColumnModel().getColumn(0).setPreferredWidth(100); // Lecturer ID
        lecturerTable.getColumnModel().getColumn(1).setPreferredWidth(200); // Lecturer Name
        lecturerTable.getColumnModel().getColumn(2).setPreferredWidth(150); // Department
        lecturerTable.getColumnModel().getColumn(3).setPreferredWidth(300); // Assigned Courses
        lecturerTable.getColumnModel().getColumn(4).setPreferredWidth(120); // Actions
        
        // Custom button renderer and editor for Actions column
        lecturerTable.getColumn("Actions").setCellRenderer(new ButtonRenderer());
        lecturerTable.getColumn("Actions").setCellEditor(new ButtonEditor());
        
        // Add table to scroll pane (assuming you have one in your form)
        // If you don't have a scroll pane, you'll need to add this to your form
        if (jScrollPane1 != null) {
            jScrollPane1.setViewportView(lecturerTable);
        }
        
        logger.info("Table setup completed");
    }
    
    private void loadLecturers() {
        try {
            conn = DriverManager.getConnection(DB_URL, USER, PASS);
            
            // Query to get all lecturers
            String query = "SELECT lecturer_id, full_name, department FROM lecturer_login ORDER BY full_name";
            PreparedStatement pstmt = conn.prepareStatement(query);
            ResultSet rs = pstmt.executeQuery();
            
            // Clear existing rows
            tableModel.setRowCount(0);
            
            // Add lecturers to table
            while (rs.next()) {
                String lecturerId = rs.getString("lecturer_id");
                String fullName = rs.getString("full_name");
                String department = rs.getString("department");
                
                // Get already assigned courses for this lecturer
                String assignedCourses = getAssignedCourses(lecturerId);
                
                // Store in courseAssignments map
                if (!courseAssignments.containsKey(lecturerId)) {
                    courseAssignments.put(lecturerId, new ArrayList<>());
                }
                
                Object[] row = {
                    lecturerId,
                    fullName,
                    department,
                    assignedCourses,
                    "Assign Courses" // Button text
                };
                
                tableModel.addRow(row);
            }
            
            rs.close();
            pstmt.close();
            conn.close();
            
            logger.info("Loaded " + tableModel.getRowCount() + " lecturers");
            
        } catch (SQLException e) {
            logger.severe("Error loading lecturers: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Error loading lecturers: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private String getAssignedCourses(String lecturerId) {
    StringBuilder courses = new StringBuilder();
    
    // Initialize courseAssignments if it's null (safety check)
    if (courseAssignments == null) {
        courseAssignments = new HashMap<>();
    }
    
    try {
        conn = DriverManager.getConnection(DB_URL, USER, PASS);
        
        String query = "SELECT course_code FROM table_assign WHERE lecturer_id = ?";
        PreparedStatement pstmt = conn.prepareStatement(query);
        pstmt.setString(1, lecturerId);
        ResultSet rs = pstmt.executeQuery();
        
        List<String> courseList = new ArrayList<>();
        while (rs.next()) {
            courseList.add(rs.getString("course_code"));
        }
        
        // Update our local map
        courseAssignments.put(lecturerId, courseList);
        
        // Format for display
        if (!courseList.isEmpty()) {
            courses.append(String.join(", ", courseList));
        } else {
            courses.append("No courses assigned");
        }
        
        rs.close();
        pstmt.close();
        conn.close();
        
    } catch (SQLException e) {
        logger.warning("Error getting assigned courses for lecturer " + lecturerId + ": " + e.getMessage());
        courses.append("Error loading courses");
    }
    
    return courses.toString();
}
    private int getLecturerCountForCourse(String courseCode) {
        int count = 0;
        try {
            conn = DriverManager.getConnection(DB_URL, USER, PASS);
            
            String query = "SELECT COUNT(DISTINCT lecturer_id) as lecturer_count FROM table_assign WHERE course_code = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, courseCode);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                count = rs.getInt("lecturer_count");
            }
            
            rs.close();
            pstmt.close();
            conn.close();
            
        } catch (SQLException e) {
            logger.warning("Error counting lecturers for course " + courseCode + ": " + e.getMessage());
        }
        
        return count;
    }
    
    public boolean isValidCourseAssignment(String lecturerId, String courseCode) {
        // Check if lecturer already has 2 courses
        List<String> lecturerCourses = courseAssignments.getOrDefault(lecturerId, new ArrayList<>());
        if (lecturerCourses.size() >= 2) {
            return false;
        }
        
        // Check if course already has 2 lecturers
        int lecturerCount = getLecturerCountForCourse(courseCode);
        if (lecturerCount >= 2) {
            return false;
        }
        
        // Check if lecturer is already assigned to this course
        if (lecturerCourses.contains(courseCode)) {
            return false;
        }
        
        return true;
    }
    
    private void assignCoursesToLecturer(int row) {
        String lecturerId = tableModel.getValueAt(row, 0).toString();
        String lecturerName = tableModel.getValueAt(row, 1).toString();
        
        logger.info("Assigning courses to lecturer: " + lecturerName + " (ID: " + lecturerId + ")");
        
        // Get current assignments count
        List<String> currentCourses = courseAssignments.getOrDefault(lecturerId, new ArrayList<>());
        
        if (currentCourses.size() >= 2) {
            JOptionPane.showMessageDialog(this, 
                lecturerName + " already has the maximum of 2 courses assigned.\n" +
                "Current assignments: " + String.join(", ", currentCourses), 
                "Maximum Courses Reached", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Open course selection dialog
        CourseSelectionDialog dialog = new CourseSelectionDialog(this, lecturerId, lecturerName, currentCourses);
        dialog.setVisible(true);
        
        // Refresh the table after dialog closes
        refreshLecturerRow(row);
    }
    
    private void refreshLecturerRow(int row) {
        String lecturerId = tableModel.getValueAt(row, 0).toString();
        String assignedCourses = getAssignedCourses(lecturerId);
        tableModel.setValueAt(assignedCourses, row, 3);
    }
    
    // Button Renderer class
    class ButtonRenderer extends javax.swing.JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "Assign Courses" : value.toString());
            return this;
        }
    }
    
    // Button Editor class
    class ButtonEditor extends javax.swing.DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        private int currentRow;
        
        public ButtonEditor() {
            super(new javax.swing.JCheckBox());
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    fireEditingStopped();
                }
            });
        }
        
        public java.awt.Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = (value == null) ? "Assign Courses" : value.toString();
            button.setText(label);
            isPushed = true;
            currentRow = row;
            return button;
        }
        
        public Object getCellEditorValue() {
            if (isPushed) {
                assignCoursesToLecturer(currentRow);
            }
            isPushed = false;
            return label;
        }
        
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
        
        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }
    }
    
    // Method to refresh the entire table
    public void refreshTable() {
        loadLecturers();
    }
    
    // Method to remove course assignment
    public void removeCourseAssignment(String lecturerId, String courseCode) {
        try {
            conn = DriverManager.getConnection(DB_URL, USER, PASS);
            
            String deleteQuery = "DELETE FROM table_assign WHERE lecturer_id = ? AND course_code = ?";
            PreparedStatement pstmt = conn.prepareStatement(deleteQuery);
            pstmt.setString(1, lecturerId);
            pstmt.setString(2, courseCode);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.info("Course " + courseCode + " removed from lecturer " + lecturerId);
                
                // Update local map
                List<String> courses = courseAssignments.get(lecturerId);
                if (courses != null) {
                    courses.remove(courseCode);
                }
                
                refreshTable();
                
                JOptionPane.showMessageDialog(this, 
                    "Course " + courseCode + " has been removed from the lecturer.", 
                    "Course Removed", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
            pstmt.close();
            conn.close();
            
        } catch (SQLException e) {
            logger.severe("Error removing course assignment: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Error removing course: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Override dispose to clean up resources
    @Override
    public void dispose() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            logger.warning("Error closing connection: " + e.getMessage());
        }
        super.dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        table_assign = new javax.swing.JTable();
        btn_back = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("ALLOCATE COURSES ");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 50, 460, 80));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 170));

        table_assign.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(table_assign);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 250, 1190, -1));

        btn_back.setBackground(new java.awt.Color(0, 102, 102));
        btn_back.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btn_back.setForeground(new java.awt.Color(255, 255, 255));
        btn_back.setText("BACK");
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        getContentPane().add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 723, 510, 40));

        setBounds(0, 0, 1601, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed
       AdminDashboard dashboard = new AdminDashboard();
       dashboard.setVisible(true);
       this.dispose();
    }//GEN-LAST:event_btn_backActionPerformed

    
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new AssignCourses().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_back;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable table_assign;
    // End of variables declaration//GEN-END:variables
}

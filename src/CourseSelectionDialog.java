import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class CourseSelectionDialog extends JDialog {
    
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String USER = "root";
    private static final String PASS = "Emmadom1234@";
    
    private String lecturerId;
    private String lecturerName;
    private List<String> currentAssignments;
    private AssignCourses parentFrame;
    
    private DefaultTableModel tableModel;
    private JTable coursesTable;
    private JButton assignButton;
    private JButton cancelButton;
    private JLabel infoLabel;
    private JComboBox<String> semesterComboBox;
    
    // Flag to prevent recursive calls during selection enforcement
    private boolean isEnforcingLimit = false;
    
    public CourseSelectionDialog(AssignCourses parent, String lecturerId, String lecturerName, List<String> currentAssignments) {
        super(parent, "Assign Courses to " + lecturerName, true);
        
        this.parentFrame = parent;
        this.lecturerId = lecturerId;
        this.lecturerName = lecturerName;
        this.currentAssignments = new ArrayList<>(currentAssignments);
        
        initComponents();
        setupDialog();
        loadAvailableCourses();
        setTitle("Allocate Courses");
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Info panel at top
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoLabel = new JLabel("Select courses for " + lecturerName + " (Max 2 total, Currently assigned: " + currentAssignments.size() + ")");
        infoLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        infoPanel.add(infoLabel);
        add(infoPanel, BorderLayout.NORTH);
        
        // Center panel with table
        JPanel centerPanel = new JPanel(new BorderLayout());
        
        // Setup table model
        String[] columnNames = {"Select", "Course Code", "Course Name", "Unit Load", "Level", "Semester", "Lecturers Assigned"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0) return Boolean.class; // Checkbox column
                return String.class;
            }
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; // Only checkbox column is editable
            }
        };
        
        coursesTable = new JTable(tableModel);
        coursesTable.setRowHeight(25);
        
        // Set column widths
        coursesTable.getColumnModel().getColumn(0).setMaxWidth(60); // Select
        coursesTable.getColumnModel().getColumn(1).setPreferredWidth(100); // Course Code
        coursesTable.getColumnModel().getColumn(2).setPreferredWidth(250); // Course Name
        coursesTable.getColumnModel().getColumn(3).setMaxWidth(80); // Unit Load
        coursesTable.getColumnModel().getColumn(4).setMaxWidth(80); // Level
        coursesTable.getColumnModel().getColumn(5).setMaxWidth(100); // Semester
        coursesTable.getColumnModel().getColumn(6).setMaxWidth(120); // Lecturers Assigned
        
        // Add selection limit listener with proper event handling
        tableModel.addTableModelListener(new TableModelListener() {
            @Override
            public void tableChanged(TableModelEvent e) {
                if (e.getType() == TableModelEvent.UPDATE && e.getColumn() == 0) {
                    // Only react to checkbox changes
                    SwingUtilities.invokeLater(() -> enforceSelectionLimit());
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(coursesTable);
        scrollPane.setPreferredSize(new Dimension(750, 400));
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);
        
        // Bottom panel with semester selection and buttons
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        // Semester selection panel
        JPanel semesterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        semesterPanel.add(new JLabel("Semester:"));
        semesterComboBox = new JComboBox<>(new String[]{"first", "second", "summer"});
        semesterComboBox.setPreferredSize(new Dimension(150, 30));
        semesterPanel.add(semesterComboBox);
        bottomPanel.add(semesterPanel, BorderLayout.NORTH);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        assignButton = new JButton("Assign Selected Courses");
        assignButton.addActionListener(this::assignSelectedCourses);
        assignButton.setEnabled(false);
        
        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(assignButton);
        buttonPanel.add(cancelButton);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void setupDialog() {
        setSize(800, 600);
        setLocationRelativeTo(getParent());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
    
    private void loadAvailableCourses() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DriverManager.getConnection(DB_URL, USER, PASS);
            
            // Query to get courses that have fewer than 2 lecturers assigned AND are not already assigned to this lecturer
            String query = "SELECT c.course_code, c.course_name, c.unit_load, c.level, c.semester, " +
                          "COALESCE(assignment_count.lecturer_count, 0) as current_assignments " +
                          "FROM courses c " +
                          "LEFT JOIN (" +
                          "    SELECT course_code, COUNT(DISTINCT lecturer_id) as lecturer_count " +
                          "    FROM table_assign " +
                          "    GROUP BY course_code" +
                          ") assignment_count ON c.course_code = assignment_count.course_code " +
                          "WHERE COALESCE(assignment_count.lecturer_count, 0) < 2 " +
                          "AND c.course_code NOT IN (" +
                          "    SELECT course_code FROM table_assign WHERE lecturer_id = ?" +
                          ") " +
                          "ORDER BY c.course_code";
            
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, lecturerId);
            
            rs = pstmt.executeQuery();
            
            // Clear existing rows
            tableModel.setRowCount(0);
            
            // Add courses to table
            while (rs.next()) {
                Object[] row = {
                    Boolean.FALSE, // Checkbox - default unchecked
                    rs.getString("course_code"),
                    rs.getString("course_name"),
                    rs.getInt("unit_load"),
                    rs.getString("level"),
                    rs.getString("semester"),
                    rs.getInt("current_assignments") + "/2" // Show current assignments out of 2
                };
                tableModel.addRow(row);
            }
            
            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, 
                    "No courses are available for assignment.\n" +
                    "All courses either have 2 lecturers assigned already or are already assigned to " + lecturerName + ".", 
                    "No Available Courses", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error loading courses: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        } finally {
            // Properly close resources
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void enforceSelectionLimit() {
        if (isEnforcingLimit) {
            return; // Prevent recursive calls
        }
        
        int selectedCount = 0;
        int maxAllowed = 2 - currentAssignments.size(); // Maximum new assignments allowed
        
        // Count selected courses
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Boolean selected = (Boolean) tableModel.getValueAt(i, 0);
            if (selected != null && selected) {
                selectedCount++;
            }
        }
        
        // If selection exceeds limit, uncheck the last selected
        if (selectedCount > maxAllowed) {
            isEnforcingLimit = true; // Set flag to prevent recursion
            
            // Find and uncheck the last selected item
            for (int i = tableModel.getRowCount() - 1; i >= 0; i--) {
                Boolean selected = (Boolean) tableModel.getValueAt(i, 0);
                if (selected != null && selected) {
                    tableModel.setValueAt(Boolean.FALSE, i, 0);
                    selectedCount--;
                    if (selectedCount <= maxAllowed) break;
                }
            }
            
            isEnforcingLimit = false; // Reset flag
            
            JOptionPane.showMessageDialog(this, 
                "You can only select " + maxAllowed + " more course(s) for this lecturer.\n" +
                "Current assignments: " + currentAssignments.size() + "/2", 
                "Selection Limit", 
                JOptionPane.WARNING_MESSAGE);
        }
        
        // Enable/disable assign button
        assignButton.setEnabled(selectedCount > 0 && selectedCount <= maxAllowed);
        
        // Update info label
        infoLabel.setText("Select courses for " + lecturerName + " (Selected: " + selectedCount + 
                         ", Current: " + currentAssignments.size() + ", Max: 2)");
    }
    
    private void assignSelectedCourses(ActionEvent e) {
        List<String> selectedCourses = new ArrayList<>();
        
        // Get selected courses
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Boolean selected = (Boolean) tableModel.getValueAt(i, 0);
            if (selected != null && selected) {
                String courseCode = tableModel.getValueAt(i, 1).toString();
                selectedCourses.add(courseCode);
            }
        }
        
        if (selectedCourses.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select at least one course.");
            return;
        }
        
        String selectedSemester = (String) semesterComboBox.getSelectedItem();
        if (selectedSemester == null) {
            JOptionPane.showMessageDialog(this, "Please select a semester.");
            return;
        }
        
        // Validate each course assignment before proceeding
        for (String courseCode : selectedCourses) {
            if (!parentFrame.isValidCourseAssignment(lecturerId, courseCode)) {
                JOptionPane.showMessageDialog(this, 
                    "Course " + courseCode + " cannot be assigned. It may already have 2 lecturers or the lecturer may have reached the maximum.", 
                    "Assignment Not Allowed", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        
        // Confirm assignment
        int choice = JOptionPane.showConfirmDialog(this,
            "Assign the following courses to " + lecturerName + " for " + selectedSemester + " semester?\n" +
            String.join(", ", selectedCourses),
            "Confirm Assignment",
            JOptionPane.YES_NO_OPTION);
        
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        
        // Perform database assignment
        boolean success = assignCoursesToDatabase(selectedCourses, selectedSemester);
        
        if (success) {
            JOptionPane.showMessageDialog(this, 
                "Courses assigned successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            
            // Refresh parent table
            if (parentFrame != null) {
                parentFrame.refreshTable();
            }
            
            // Close dialog
            dispose();
        }
    }
    
    private boolean assignCoursesToDatabase(List<String> selectedCourses, String semester) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DriverManager.getConnection(DB_URL, USER, PASS);
            conn.setAutoCommit(false); // Start transaction
            
            String insertQuery = "INSERT INTO table_assign (lecturer_id, course_code, semester) VALUES (?, ?, ?)";
            pstmt = conn.prepareStatement(insertQuery);
            
            for (String courseCode : selectedCourses) {
                // Double-check validation before inserting
                if (!parentFrame.isValidCourseAssignment(lecturerId, courseCode)) {
                    conn.rollback();
                    JOptionPane.showMessageDialog(this, 
                        "Course " + courseCode + " cannot be assigned. Assignment cancelled.", 
                        "Assignment Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                
                pstmt.setString(1, lecturerId);
                pstmt.setString(2, courseCode);
                pstmt.setString(3, semester);
                pstmt.addBatch();
            }
            
            pstmt.executeBatch();
            conn.commit(); // Commit transaction
            
            return true;
            
        } catch (SQLException ex) {
            ex.printStackTrace();
            try {
                if (conn != null) {
                    conn.rollback(); // Rollback on error
                }
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            
            JOptionPane.showMessageDialog(this, 
                "Error assigning courses: " + ex.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
            
        } finally {
            // Properly close resources
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) {
                    conn.setAutoCommit(true); // Reset auto-commit
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
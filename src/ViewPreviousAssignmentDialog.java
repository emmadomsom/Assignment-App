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

// Dialog to show assignment details for a specific course
public class ViewPreviousAssignmentDialog extends JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ViewPreviousAssignmentDialog.class.getName());
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String USER = "root";
    private static final String PASS = "Emmadom1234@";
    
    private String courseCode;
    private String courseTitle;
    private String studentId;
    private DefaultTableModel tableModel;
    private JTable tblAssignments;
    
    public ViewPreviousAssignmentDialog(Frame parent, String courseCode, String courseTitle, String studentId) {
        super(parent, courseCode + " - Submitted Assignments", true);
        this.courseCode = courseCode;
        this.courseTitle = courseTitle;
        this.studentId = studentId;
        
        initComponents();
        loadAssignments();
        
        setSize(1200, 600);
        setLocationRelativeTo(parent);
        setTitle("View Previous Assignments Dialog");
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        
        // Header Panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(new Color(0, 102, 102));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = new JLabel(courseCode + " - " + courseTitle);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Table Panel
        String[] columnNames = {
            "Assignment Title",
            "Lecturer Name",
            "Date Submitted",
            "Marks",
            "Remarks",
            "Download"
        };
        
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // Only Download button
            }
        };
        
        tblAssignments = new JTable(tableModel);
        tblAssignments.setRowHeight(40);
        tblAssignments.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblAssignments.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        // Set column widths
        tblAssignments.getColumnModel().getColumn(0).setPreferredWidth(250);
        tblAssignments.getColumnModel().getColumn(1).setPreferredWidth(180);
        tblAssignments.getColumnModel().getColumn(2).setPreferredWidth(150);
        tblAssignments.getColumnModel().getColumn(3).setPreferredWidth(100);
        tblAssignments.getColumnModel().getColumn(4).setPreferredWidth(300);
        tblAssignments.getColumnModel().getColumn(5).setPreferredWidth(120);
        
        // Set up button renderer and editor for Download column
        tblAssignments.getColumn("Download").setCellRenderer(new DownloadButtonRenderer());
        tblAssignments.getColumn("Download").setCellEditor(new DownloadButtonEditor(new JCheckBox()));
        
        // Custom renderer for Remarks column to show tooltip
        tblAssignments.getColumn("Remarks").setCellRenderer(new RemarksRenderer());
        
        JScrollPane scrollPane = new JScrollPane(tblAssignments);
        add(scrollPane, BorderLayout.CENTER);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton btnClose = new JButton("Close");
        btnClose.setBackground(new Color(153, 0, 0));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnClose.setPreferredSize(new Dimension(150, 35));
        btnClose.addActionListener(e -> dispose());
        
        buttonPanel.add(btnClose);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadAssignments() {
        String query = """
            SELECT 
                a.assignment_id,
                a.assignment_title,
                a.total_marks,
                a.marks_published,
                s.submission_date,
                s.marks_obtained,
                s.remarks,
                s.file_path,
                s.file_name,
                l.full_name as lecturer_name
            FROM assignment_submissions s
            INNER JOIN assignments a ON s.assignment_id = a.assignment_id
            INNER JOIN students st ON s.student_id = st.student_id
            LEFT JOIN lecturer_login l ON a.lecturer_id = l.lecturer_id
            WHERE a.course_code = ? AND st.reg_no = ?
            ORDER BY s.submission_date DESC
            """;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, courseCode);
            pstmt.setString(2, studentId);
            
            ResultSet rs = pstmt.executeQuery();
            
            tableModel.setRowCount(0);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            while (rs.next()) {
                Timestamp submissionDate = rs.getTimestamp("submission_date");
                boolean marksPublished = rs.getBoolean("marks_published");
                Integer marksObtained = rs.getObject("marks_obtained", Integer.class);
                int totalMarks = rs.getInt("total_marks");
                String remarks = rs.getString("remarks");
                String lecturerName = rs.getString("lecturer_name");
                String fileName = rs.getString("file_name");
                
                // Format marks display
                String marksDisplay;
                if (marksPublished && marksObtained != null) {
                    marksDisplay = marksObtained + " / " + totalMarks;
                } else if (marksPublished) {
                    marksDisplay = "Not graded";
                } else {
                    marksDisplay = "Not published";
                }
                
                // Format remarks display
                String remarksDisplay;
                if (marksPublished && remarks != null && !remarks.trim().isEmpty()) {
                    remarksDisplay = remarks.length() > 50 ? remarks.substring(0, 47) + "..." : remarks;
                } else if (marksPublished) {
                    remarksDisplay = "No remarks";
                } else {
                    remarksDisplay = "Not published";
                }
                
                Object[] row = {
                    rs.getString("assignment_title"),
                    lecturerName != null ? lecturerName : "N/A",
                    submissionDate != null ? submissionDate.toLocalDateTime().format(formatter) : "N/A",
                    marksDisplay,
                    remarksDisplay,
                    fileName != null ? "Download" : "No File"
                };
                tableModel.addRow(row);
            }
            
            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                    "No submitted assignments found for this course.",
                    "No Data",
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading assignments", e);
            JOptionPane.showMessageDialog(this,
                "Error loading assignments: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Remarks Renderer with tooltip
    class RemarksRenderer extends JLabel implements TableCellRenderer {
        public RemarksRenderer() {
            setOpaque(true);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            String remarks = (String) value;
            setText(remarks);
            
            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else {
                setBackground(Color.WHITE);
                setForeground(Color.BLACK);
            }
            
            // Get full remarks from database for tooltip
            String fullRemarks = getFullRemarks(row);
            if (fullRemarks != null && !fullRemarks.isEmpty() && 
                !fullRemarks.equals("No remarks") && !fullRemarks.equals("Not published")) {
                setToolTipText("<html><div style='width: 300px;'>" + fullRemarks.replaceAll("\n", "<br/>") + "</div></html>");
            } else {
                setToolTipText(null);
            }
            
            return this;
        }
        
        private String getFullRemarks(int row) {
            String assignmentTitle = (String) tableModel.getValueAt(row, 0);
            
            String query = """
                SELECT s.remarks, a.marks_published
                FROM assignment_submissions s
                INNER JOIN assignments a ON s.assignment_id = a.assignment_id
                INNER JOIN students st ON s.student_id = st.student_id
                WHERE a.assignment_title = ? AND a.course_code = ? AND st.reg_no = ?
                """;
            
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setString(1, assignmentTitle);
                pstmt.setString(2, courseCode);
                pstmt.setString(3, studentId);
                
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    boolean marksPublished = rs.getBoolean("marks_published");
                    String remarks = rs.getString("remarks");
                    
                    if (marksPublished && remarks != null && !remarks.trim().isEmpty()) {
                        return remarks;
                    }
                }
                
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error getting full remarks", e);
            }
            
            return null;
        }
    }
    
    // Download Button Renderer
    class DownloadButtonRenderer extends JButton implements TableCellRenderer {
        public DownloadButtonRenderer() {
            setOpaque(true);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "Download" : value.toString());
            
            if ("No File".equals(value)) {
                setBackground(Color.GRAY);
                setEnabled(false);
            } else {
                setBackground(new Color(0, 102, 153));
                setEnabled(true);
            }
            
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            return this;
        }
    }
    
    // Download Button Editor
    class DownloadButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean clicked;
        private int row;
        
        public DownloadButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBackground(new Color(0, 102, 153));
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
            label = (value == null) ? "Download" : value.toString();
            button.setText(label);
            clicked = true;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            if (clicked && !"No File".equals(label)) {
                String assignmentTitle = (String) tableModel.getValueAt(row, 0);
                downloadFile(assignmentTitle);
            }
            clicked = false;
            return label;
        }
        
        private void downloadFile(String assignmentTitle) {
            String query = """
                SELECT s.file_path, s.file_name
                FROM assignment_submissions s
                INNER JOIN assignments a ON s.assignment_id = a.assignment_id
                INNER JOIN students st ON s.student_id = st.student_id
                WHERE a.assignment_title = ? AND a.course_code = ? AND st.reg_no = ?
                """;
            
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setString(1, assignmentTitle);
                pstmt.setString(2, courseCode);
                pstmt.setString(3, studentId);
                
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    String filePath = rs.getString("file_path");
                    String fileName = rs.getString("file_name");
                    
                    if (filePath != null && !filePath.isEmpty()) {
                        File file = new File(filePath);
                        
                        if (file.exists()) {
                            JFileChooser fileChooser = new JFileChooser();
                            fileChooser.setSelectedFile(new File(fileName));
                            
                            int result = fileChooser.showSaveDialog(ViewPreviousAssignmentDialog.this);
                            if (result == JFileChooser.APPROVE_OPTION) {
                                File saveLocation = fileChooser.getSelectedFile();
                                java.nio.file.Files.copy(file.toPath(), saveLocation.toPath(), 
                                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                                JOptionPane.showMessageDialog(ViewPreviousAssignmentDialog.this,
                                    "File downloaded successfully!",
                                    "Download Complete",
                                    JOptionPane.INFORMATION_MESSAGE);
                            }
                        } else {
                            JOptionPane.showMessageDialog(ViewPreviousAssignmentDialog.this,
                                "File not found on server.",
                                "File Not Found",
                                JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
                
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Error downloading file", e);
                JOptionPane.showMessageDialog(ViewPreviousAssignmentDialog.this,
                    "Error downloading file: " + e.getMessage(),
                    "Download Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
        
        @Override
        public boolean stopCellEditing() {
            clicked = false;
            return super.stopCellEditing();
        }
    }
}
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
import java.io.IOException;

public class SubmittedAssignment extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(SubmittedAssignment.class.getName());
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String USER = "root";
    private static final String PASS = "Emmadom1234@";
    
    private int assignmentId;
    private String courseCode;
    private String assignmentTitle;
    private DefaultTableModel tableModel;

    public SubmittedAssignment(int assignmentId, String courseCode, String assignmentTitle) {
        this.assignmentId = assignmentId;
        this.courseCode = courseCode;
        this.assignmentTitle = assignmentTitle;
        initComponents();
        setupTable();
        loadSubmissions();
        updatePublishButtonState();
        setTitle("View Submitted Assignment");
    }
    
    private void setupTable() {
        String[] columnNames = {
            "Student Name",
            "Reg No",
            "Submission Date/Time",
            "View",
            "Mark",
            "Remarks"
        };
        
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3 || column == 4 || column == 5;
            }
        };
        
        tbl_studentassignment.setModel(tableModel);
        tbl_studentassignment.setRowHeight(40);
        
        tbl_studentassignment.getColumnModel().getColumn(0).setPreferredWidth(200);
        tbl_studentassignment.getColumnModel().getColumn(1).setPreferredWidth(120);
        tbl_studentassignment.getColumnModel().getColumn(2).setPreferredWidth(150);
        tbl_studentassignment.getColumnModel().getColumn(3).setPreferredWidth(100);
        tbl_studentassignment.getColumnModel().getColumn(4).setPreferredWidth(80);
        tbl_studentassignment.getColumnModel().getColumn(5).setPreferredWidth(100);
        
        tbl_studentassignment.getColumn("View").setCellRenderer(new ButtonRenderer());
        tbl_studentassignment.getColumn("View").setCellEditor(new ViewButtonEditor(new JCheckBox()));
        
        tbl_studentassignment.getColumn("Mark").setCellRenderer(new ButtonRenderer());
        tbl_studentassignment.getColumn("Mark").setCellEditor(new MarkButtonEditor(new JCheckBox()));
        
        tbl_studentassignment.getColumn("Remarks").setCellRenderer(new ButtonRenderer());
        tbl_studentassignment.getColumn("Remarks").setCellEditor(new RemarksButtonEditor(new JCheckBox()));
    }
    
    private void loadSubmissions() {
        String query = """
            SELECT 
                s.student_id,
                st.full_name,
                st.reg_no,
                s.submission_date,
                s.file_path,
                s.marks_obtained,
                s.remarks
            FROM assignment_submissions s
            INNER JOIN students st ON s.student_id = st.student_id
            WHERE s.assignment_id = ?
            ORDER BY s.submission_date DESC
            """;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, assignmentId);
            ResultSet rs = pstmt.executeQuery();
            
            tableModel.setRowCount(0);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            while (rs.next()) {
                Timestamp submissionDate = rs.getTimestamp("submission_date");
                Integer marks = rs.getObject("marks_obtained", Integer.class);
                String filePath = rs.getString("file_path");
                String remarks = rs.getString("remarks");
                
                Object[] row = {
                    rs.getString("full_name"),
                    rs.getString("reg_no"),
                    submissionDate != null ? submissionDate.toLocalDateTime().format(formatter) : "N/A",
                    filePath != null ? "View File" : "No File",
                    marks != null ? marks.toString() : "Grade",
                    remarks != null && !remarks.isEmpty() ? "View/Edit" : "Add Remark"
                };
                tableModel.addRow(row);
            }
            
            logger.info("Loaded " + tableModel.getRowCount() + " submissions");
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading submissions", e);
            JOptionPane.showMessageDialog(this,
                "Error loading submissions: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // NEW METHOD: Check if all submissions are graded
    private boolean areAllSubmissionsGraded() {
        String query = """
            SELECT COUNT(*) as total_submissions,
                   COUNT(marks_obtained) as graded_submissions
            FROM assignment_submissions
            WHERE assignment_id = ?
            """;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, assignmentId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int totalSubmissions = rs.getInt("total_submissions");
                int gradedSubmissions = rs.getInt("graded_submissions");
                
                logger.info("Total submissions: " + totalSubmissions + ", Graded: " + gradedSubmissions);
                return totalSubmissions > 0 && totalSubmissions == gradedSubmissions;
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error checking graded submissions", e);
        }
        
        return false;
    }
    
    // NEW METHOD: Get count of ungraded submissions
    private int getUngradedCount() {
        String query = """
            SELECT COUNT(*) as ungraded
            FROM assignment_submissions
            WHERE assignment_id = ? AND marks_obtained IS NULL
            """;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, assignmentId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("ungraded");
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting ungraded count", e);
        }
        
        return 0;
    }
    
    // NEW METHOD: Update publish button state
    private void updatePublishButtonState() {
        boolean allGraded = areAllSubmissionsGraded();
        btn_publish.setEnabled(allGraded);
        
        if (!allGraded) {
            int ungradedCount = getUngradedCount();
            btn_publish.setToolTipText("You must grade all submissions before publishing. " + 
                                       ungradedCount + " submission(s) remaining.");
        } else {
            btn_publish.setToolTipText("All submissions have been graded. Click to publish marks.");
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
            setText((value == null) ? "" : value.toString());
            
            if (column == 3) {
                setBackground(new Color(0, 102, 153));
            } else if (column == 4) {
                setBackground(new Color(0, 153, 0));
            } else if (column == 5) {
                setBackground(new Color(153, 102, 0));
            }
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            return this;
        }
    }
    
    class RemarksButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean clicked;
        private int row;
        
        public RemarksButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBackground(new Color(153, 102, 0));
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
            label = (value == null) ? "Add Remark" : value.toString();
            button.setText(label);
            clicked = true;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            if (clicked) {
                String regNo = (String) tableModel.getValueAt(row, 1);
                String studentName = (String) tableModel.getValueAt(row, 0);
                openRemarksDialog(regNo, studentName, row);
            }
            clicked = false;
            return label;
        }
        
        private void openRemarksDialog(String regNo, String studentName, int row) {
            String existingRemarks = getExistingRemarks(regNo);
            
            JTextArea textArea = new JTextArea(existingRemarks != null ? existingRemarks : "", 8, 40);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            
            JPanel panel = new JPanel(new BorderLayout(5, 5));
            JLabel infoLabel = new JLabel("Remarks for " + studentName + " (Reg: " + regNo + "):");
            infoLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            panel.add(infoLabel, BorderLayout.NORTH);
            panel.add(scrollPane, BorderLayout.CENTER);
            
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton excellentBtn = new JButton("Excellent Work");
            JButton goodBtn = new JButton("Good Effort");
            JButton needsImprovementBtn = new JButton("Needs Improvement");
            JButton clearBtn = new JButton("Clear");
            
            excellentBtn.addActionListener(e -> textArea.setText("Excellent work! Keep it up."));
            goodBtn.addActionListener(e -> textArea.setText("Good effort. Well done!"));
            needsImprovementBtn.addActionListener(e -> textArea.setText("Needs improvement. Please review the following areas:\n\n"));
            clearBtn.addActionListener(e -> textArea.setText(""));
            
            buttonPanel.add(new JLabel("Quick Remarks: "));
            buttonPanel.add(excellentBtn);
            buttonPanel.add(goodBtn);
            buttonPanel.add(needsImprovementBtn);
            buttonPanel.add(clearBtn);
            
            panel.add(buttonPanel, BorderLayout.SOUTH);
            
            int result = JOptionPane.showConfirmDialog(
                SubmittedAssignment.this,
                panel,
                "Add/Edit Remarks",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );
            
            if (result == JOptionPane.OK_OPTION) {
                String remarks = textArea.getText().trim();
                
                if (!remarks.isEmpty()) {
                    saveRemarks(regNo, remarks);
                    tableModel.setValueAt("View/Edit", row, 5);
                    
                    JOptionPane.showMessageDialog(SubmittedAssignment.this,
                        "Remarks saved successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                } else if (existingRemarks != null && !existingRemarks.isEmpty()) {
                    deleteRemarks(regNo);
                    tableModel.setValueAt("Add Remark", row, 5);
                    
                    JOptionPane.showMessageDialog(SubmittedAssignment.this,
                        "Remarks deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
        }
        
        private String getExistingRemarks(String regNo) {
            String query = "SELECT s.remarks FROM assignment_submissions s " +
                          "INNER JOIN students st ON s.student_id = st.student_id " +
                          "WHERE s.assignment_id = ? AND st.reg_no = ?";
            
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setInt(1, assignmentId);
                pstmt.setString(2, regNo);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    return rs.getString("remarks");
                }
                
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error getting remarks", e);
            }
            
            return null;
        }
        
        private void saveRemarks(String regNo, String remarks) {
            String query = "UPDATE assignment_submissions s " +
                          "INNER JOIN students st ON s.student_id = st.student_id " +
                          "SET s.remarks = ? " +
                          "WHERE s.assignment_id = ? AND st.reg_no = ?";
            
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setString(1, remarks);
                pstmt.setInt(2, assignmentId);
                pstmt.setString(3, regNo);
                
                pstmt.executeUpdate();
                
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error saving remarks", e);
                throw new RuntimeException("Failed to save remarks");
            }
        }
        
        private void deleteRemarks(String regNo) {
            String query = "UPDATE assignment_submissions s " +
                          "INNER JOIN students st ON s.student_id = st.student_id " +
                          "SET s.remarks = NULL " +
                          "WHERE s.assignment_id = ? AND st.reg_no = ?";
            
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setInt(1, assignmentId);
                pstmt.setString(2, regNo);
                
                pstmt.executeUpdate();
                
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error deleting remarks", e);
            }
        }
        
        @Override
        public boolean stopCellEditing() {
            clicked = false;
            return super.stopCellEditing();
        }
    }
    
    // View Button Editor
    class ViewButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean clicked;
        private int row;
        
        public ViewButtonEditor(JCheckBox checkBox) {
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
            label = (value == null) ? "View" : value.toString();
            button.setText(label);
            clicked = true;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            if (clicked) {
                String regNo = (String) tableModel.getValueAt(row, 1);
                openSubmissionFile(regNo);
            }
            clicked = false;
            return label;
        }
        
        private void openSubmissionFile(String regNo) {
            String query = "SELECT file_path FROM assignment_submissions s " +
                          "INNER JOIN students st ON s.student_id = st.student_id " +
                          "WHERE s.assignment_id = ? AND st.reg_no = ?";
            
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setInt(1, assignmentId);
                pstmt.setString(2, regNo);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    String filePath = rs.getString("file_path");
                    if (filePath != null && !filePath.isEmpty()) {
                        File file = new File(filePath);
                        if (file.exists()) {
                            Desktop.getDesktop().open(file);
                        } else {
                            JOptionPane.showMessageDialog(SubmittedAssignment.this,
                                "File not found: " + filePath,
                                "File Not Found",
                                JOptionPane.ERROR_MESSAGE);
                        }
                    } else {
                        JOptionPane.showMessageDialog(SubmittedAssignment.this,
                            "No file submitted",
                            "No File",
                            JOptionPane.WARNING_MESSAGE);
                    }
                }
                
            } catch (SQLException | IOException e) {
                logger.log(Level.SEVERE, "Error opening file", e);
                JOptionPane.showMessageDialog(SubmittedAssignment.this,
                    "Error opening file: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
        
        @Override
        public boolean stopCellEditing() {
            clicked = false;
            return super.stopCellEditing();
        }
    }
    
    // Mark Button Editor
    class MarkButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean clicked;
        private int row;
        
        public MarkButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBackground(new Color(0, 153, 0));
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
            label = (value == null) ? "Grade" : value.toString();
            button.setText(label);
            clicked = true;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            if (clicked) {
                String regNo = (String) tableModel.getValueAt(row, 1);
                String studentName = (String) tableModel.getValueAt(row, 0);
                openGradingDialog(regNo, studentName, row);
            }
            clicked = false;
            return label;
        }
        
        private void openGradingDialog(String regNo, String studentName, int row) {
            int totalMarks = getTotalMarks();
            
            String input = JOptionPane.showInputDialog(SubmittedAssignment.this,
                "Enter marks for " + studentName + " (Reg: " + regNo + ")\n" +
                "Total Marks: " + totalMarks,
                "Grade Assignment",
                JOptionPane.QUESTION_MESSAGE);
            
            if (input != null && !input.trim().isEmpty()) {
                try {
                    int marks = Integer.parseInt(input.trim());
                    
                    if (marks < 0 || marks > totalMarks) {
                        JOptionPane.showMessageDialog(SubmittedAssignment.this,
                            "Marks must be between 0 and " + totalMarks,
                            "Invalid Input",
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    saveMarks(regNo, marks);
                    tableModel.setValueAt(String.valueOf(marks), row, 4);
                    
                    // ADDED: Update publish button state after grading
                    updatePublishButtonState();
                    
                    JOptionPane.showMessageDialog(SubmittedAssignment.this,
                        "Marks saved successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(SubmittedAssignment.this,
                        "Please enter a valid number",
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        }
        
        private int getTotalMarks() {
            String query = "SELECT total_marks FROM assignments WHERE assignment_id = ?";
            
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setInt(1, assignmentId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    return rs.getInt("total_marks");
                }
                
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error getting total marks", e);
            }
            
            return 100;
        }
        
        private void saveMarks(String regNo, int marks) {
            String query = "UPDATE assignment_submissions s " +
                          "INNER JOIN students st ON s.student_id = st.student_id " +
                          "SET s.marks_obtained = ? " +
                          "WHERE s.assignment_id = ? AND st.reg_no = ?";
            
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setInt(1, marks);
                pstmt.setInt(2, assignmentId);
                pstmt.setString(3, regNo);
                
                pstmt.executeUpdate();
                
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error saving marks", e);
                throw new RuntimeException("Failed to save marks");
            }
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
        jScrollPane1 = new javax.swing.JScrollPane();
        tbl_studentassignment = new javax.swing.JTable();
        btn_back = new javax.swing.JButton();
        btn_publish = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tbl_studentassignment.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tbl_studentassignment);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 150, 1320, -1));

        btn_back.setBackground(new java.awt.Color(0, 102, 102));
        btn_back.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_back.setForeground(new java.awt.Color(255, 255, 255));
        btn_back.setText("BACK");
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        jPanel1.add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 700, 340, 40));

        btn_publish.setBackground(new java.awt.Color(0, 102, 102));
        btn_publish.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_publish.setForeground(new java.awt.Color(255, 255, 255));
        btn_publish.setText("PUBLISH MARKS");
        btn_publish.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_publishActionPerformed(evt);
            }
        });
        jPanel1.add(btn_publish, new org.netbeans.lib.awtextra.AbsoluteConstraints(1100, 700, 350, 40));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 900));

        setBounds(0, 0, 1601, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed
        ViewSubmittedAssignments assignment = new ViewSubmittedAssignments();
        assignment.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_backActionPerformed

    private void btn_publishActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_publishActionPerformed
        if (!areAllSubmissionsGraded()) {
            int ungradedCount = getUngradedCount();
            
            JOptionPane.showMessageDialog(this,
                "Cannot publish marks!\n\n" +
                "You must grade all submissions before publishing.\n" +
                ungradedCount + " submission(s) still need to be graded.\n\n" +
                "Please grade all submissions and try again.",
                "Incomplete Grading",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to publish marks?\n" +
            "Students will be able to view their scores and feedback.\n\n" +
            "All " + tableModel.getRowCount() + " submission(s) have been graded.",
            "Confirm Publish",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            String query = "UPDATE assignments SET marks_published = TRUE WHERE assignment_id = ?";
            
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setInt(1, assignmentId);
                pstmt.executeUpdate();
                
                JOptionPane.showMessageDialog(this,
                    "Marks published successfully!\n" +
                    "Students can now view their scores and feedback.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                ViewSubmittedAssignments assignment = new ViewSubmittedAssignments();
                assignment.setVisible(true);
                this.dispose();
                
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error publishing marks", e);
                JOptionPane.showMessageDialog(this,
                    "Error publishing marks: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btn_publishActionPerformed

   
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_back;
    private javax.swing.JButton btn_publish;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tbl_studentassignment;
    // End of variables declaration//GEN-END:variables
}

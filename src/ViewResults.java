import javax.swing.*;
import java.awt.*;
import java.awt.print.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ItemEvent;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ViewResults extends javax.swing.JFrame {
    
    private static final Logger logger = Logger.getLogger(ViewResults.class.getName());
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String USER = "root";
    private static final String PASS = "Emmadom1234@";
    
    private String lecturerId;
    private DefaultTableModel tableModel;
    
    public ViewResults() {
        this(LecturerSession.getInstance().getLecturerId());
    }
    
    public ViewResults(String lecturerId) {
        this.lecturerId = lecturerId;
        initComponents();
        setupComponents();
        loadLecturerName();
        loadCourseCodes();
        setTitle("View Student Results");
    }
    
    private void setupComponents() {
        // Make text fields non-editable
        txt_lecturer.setEditable(false);
        txt_title.setEditable(false);
        txt_unit.setEditable(false);
        
        // Add listener to combo box
        combo_code.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selectedCode = (String) combo_code.getSelectedItem();
                if (selectedCode != null && !selectedCode.isEmpty()) {
                    loadCourseDetails(selectedCode);
                    loadResults(selectedCode);
                }
            }
        });
    }
    
    private void loadLecturerName() {
        String query = "SELECT full_name FROM lecturer_login WHERE lecturer_id = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, lecturerId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                txt_lecturer.setText(rs.getString("full_name"));
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading lecturer name", e);
            JOptionPane.showMessageDialog(this,
                "Error loading lecturer information: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadCourseCodes() {
        String query = """
            SELECT DISTINCT course_code 
            FROM assignments 
            WHERE lecturer_id = ?
            ORDER BY course_code
            """;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, lecturerId);
            ResultSet rs = pstmt.executeQuery();
            
            combo_code.removeAllItems();
            combo_code.addItem(""); // Add empty item
            
            while (rs.next()) {
                combo_code.addItem(rs.getString("course_code"));
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading course codes", e);
            JOptionPane.showMessageDialog(this,
                "Error loading courses: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadCourseDetails(String courseCode) {
        String query = "SELECT course_name, unit_load FROM courses WHERE course_code = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, courseCode);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                txt_title.setText(rs.getString("course_name"));
                txt_unit.setText(String.valueOf(rs.getInt("unit_load")));
                lbl_course.setText("RESULT SHEET FOR " + courseCode);
            } else {
                txt_title.setText("");
                txt_unit.setText("");
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading course details", e);
            JOptionPane.showMessageDialog(this,
                "Error loading course details: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadResults(String courseCode) {
        // First, get all assignment titles for this course where marks are published
        List<String> assignmentTitles = new ArrayList<>();
        Map<Integer, String> assignmentIdToTitle = new HashMap<>();
        
        String assignmentQuery = """
            SELECT assignment_id, assignment_title 
            FROM assignments 
            WHERE course_code = ? AND lecturer_id = ? AND marks_published = TRUE
            ORDER BY assignment_id
            """;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(assignmentQuery)) {
            
            pstmt.setString(1, courseCode);
            pstmt.setString(2, lecturerId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                int assignmentId = rs.getInt("assignment_id");
                String title = rs.getString("assignment_title");
                assignmentTitles.add(title);
                assignmentIdToTitle.put(assignmentId, title);
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading assignments", e);
            return;
        }
        
        if (assignmentTitles.isEmpty()) {
            // No published results for this course
            tableModel = new DefaultTableModel(
                new String[]{"S/N", "Full Name", "Reg No"}, 0
            );
            table_results.setModel(tableModel);
            JOptionPane.showMessageDialog(this,
                "No published results available for this course.",
                "No Results",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Create column headers
        List<String> columnNames = new ArrayList<>();
        columnNames.add("S/N");
        columnNames.add("Full Name");
        columnNames.add("Reg No");
        columnNames.addAll(assignmentTitles);
        
        tableModel = new DefaultTableModel(columnNames.toArray(new String[0]), 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        
        // Get all students registered for this course
        String studentQuery = """
            SELECT DISTINCT s.student_id, s.full_name, s.reg_no
            FROM students s
            INNER JOIN registrations r ON s.reg_no = r.reg_no
            WHERE r.course_code = ?
            ORDER BY s.full_name
            """;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(studentQuery)) {
            
            pstmt.setString(1, courseCode);
            ResultSet rs = pstmt.executeQuery();
            
            int serialNumber = 1;
            
            while (rs.next()) {
                int studentId = rs.getInt("student_id");
                String fullName = rs.getString("full_name");
                String regNo = rs.getString("reg_no");
                
                // Create row data
                List<Object> rowData = new ArrayList<>();
                rowData.add(serialNumber++);
                rowData.add(fullName);
                rowData.add(regNo);
                
                // Get marks for each assignment
                for (String assignmentTitle : assignmentTitles) {
                    int assignmentId = getAssignmentId(assignmentIdToTitle, assignmentTitle);
                    String marks = getStudentMarks(conn, assignmentId, studentId);
                    rowData.add(marks);
                }
                
                tableModel.addRow(rowData.toArray());
            }
            
            table_results.setModel(tableModel);
            
            // Center align all cells
            javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer();
            centerRenderer.setHorizontalAlignment(javax.swing.JLabel.CENTER);
            
            // Apply center alignment to all columns
            for (int i = 0; i < tableModel.getColumnCount(); i++) {
                table_results.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
            
            // Adjust column widths
            table_results.getColumnModel().getColumn(0).setPreferredWidth(50);  // S/N
            table_results.getColumnModel().getColumn(1).setPreferredWidth(200); // Full Name
            table_results.getColumnModel().getColumn(2).setPreferredWidth(120); // Reg No
            
            // Set width for assignment columns
            for (int i = 3; i < tableModel.getColumnCount(); i++) {
                table_results.getColumnModel().getColumn(i).setPreferredWidth(100);
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading results", e);
            JOptionPane.showMessageDialog(this,
                "Error loading results: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private int getAssignmentId(Map<Integer, String> map, String title) {
        for (Map.Entry<Integer, String> entry : map.entrySet()) {
            if (entry.getValue().equals(title)) {
                return entry.getKey();
            }
        }
        return -1;
    }
    
    private String getStudentMarks(Connection conn, int assignmentId, int studentId) {
        String query = """
            SELECT s.marks_obtained, a.total_marks
            FROM assignment_submissions s
            INNER JOIN assignments a ON s.assignment_id = a.assignment_id
            WHERE s.assignment_id = ? AND s.student_id = ?
            """;
        
        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, assignmentId);
            pstmt.setInt(2, studentId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Integer marksObtained = rs.getObject("marks_obtained", Integer.class);
                int totalMarks = rs.getInt("total_marks");
                
                if (marksObtained != null) {
                    return marksObtained + "/" + totalMarks;
                } else {
                    return "Not Graded";
                }
            } else {
                return "Not Submitted";
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting student marks", e);
            return "Error";
        }
    }
    
    private void printReport(){
        if (tableModel == null || tableModel.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this,
            "No data to print. Please select a course first.",
            "No Data",
            JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    PrinterJob printerJob = PrinterJob.getPrinterJob();
    printerJob.setPrintable(new Printable() {
        @Override
        public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
            if (pageIndex > 0) {
                return NO_SUCH_PAGE;
            }
            
            Graphics2D g2d = (Graphics2D) graphics;
            g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            
            // Set up fonts
            Font headerFont = new Font("Segoe UI", Font.BOLD, 16);
            Font labelFont = new Font("Segoe UI", Font.PLAIN, 11);
            Font dataFont = new Font("Segoe UI", Font.PLAIN, 10);
            Font tableHeaderFont = new Font("Segoe UI", Font.BOLD, 9);
            Font tableDataFont = new Font("Segoe UI", Font.PLAIN, 8);
            
            int y = 20;
            int leftMargin = 20;
            int pageWidth = (int) pageFormat.getImageableWidth();
            
            // Print course header
            g2d.setFont(headerFont);
            String courseHeader = lbl_course.getText();
            FontMetrics fm = g2d.getFontMetrics();
            int headerWidth = fm.stringWidth(courseHeader);
            g2d.drawString(courseHeader, (pageWidth - headerWidth) / 2, y);
            y += 30;
            
            // Print a line
            g2d.drawLine(leftMargin, y, pageWidth - leftMargin, y);
            y += 20;
            
            // Print course details
            g2d.setFont(labelFont);
            String lecturerText = "Name of Lecturer: " + txt_lecturer.getText();
            String courseCodeText = "Course Code: " + combo_code.getSelectedItem();
            String courseTitleText = "Course Title: " + txt_title.getText();
            String unitLoadText = "Unit Load: " + txt_unit.getText();
            
            g2d.drawString(lecturerText, leftMargin, y);
            y += 20;
            g2d.drawString(courseCodeText, leftMargin, y);
            g2d.drawString(courseTitleText, leftMargin + 200, y);
            y += 20;
            g2d.drawString(unitLoadText, leftMargin, y);
            y += 25;
            
            // Print another line
            g2d.drawLine(leftMargin, y, pageWidth - leftMargin, y);
            y += 15;
            
            // Calculate column widths
            int columnCount = tableModel.getColumnCount();
            int[] columnWidths = new int[columnCount];
            int availableWidth = pageWidth - (2 * leftMargin);
            
            // Set specific widths for first three columns
            columnWidths[0] = 40;  // S/N
            columnWidths[1] = 150; // Full Name
            columnWidths[2] = 100; // Reg No
            
            // Distribute remaining width among assignment columns
            int remainingWidth = availableWidth - columnWidths[0] - columnWidths[1] - columnWidths[2];
            int assignmentColumns = columnCount - 3;
            int assignmentColumnWidth = assignmentColumns > 0 ? remainingWidth / assignmentColumns : 0;
            
            for (int i = 3; i < columnCount; i++) {
                columnWidths[i] = assignmentColumnWidth;
            }
            
            // Print table headers
            g2d.setFont(tableHeaderFont);
            g2d.setColor(Color.BLACK);
            
            int x = leftMargin;
            int headerY = y;
            
            // Draw header background
            g2d.setColor(new Color(0, 102, 102));
            g2d.fillRect(x, headerY - 12, availableWidth, 15);
            
            // Draw header text
            g2d.setColor(Color.WHITE);
            for (int col = 0; col < columnCount; col++) {
                String headerValue = tableModel.getColumnName(col);
                // Truncate long header names
                if (headerValue.length() > 15) {
                    headerValue = headerValue.substring(0, 12) + "...";
                }
                g2d.drawString(headerValue, x + 5, headerY);
                x += columnWidths[col];
            }
            
            y = headerY + 10;
            g2d.setColor(Color.BLACK);
            
            // Print table data
            g2d.setFont(tableDataFont);
            
            for (int row = 0; row < tableModel.getRowCount(); row++) {
                // Check if we need a new page
                if (y > pageFormat.getImageableHeight() - 50) {
                    // Draw bottom border
                    g2d.drawLine(leftMargin, y, pageWidth - leftMargin, y);
                    return PAGE_EXISTS; // For simplicity, only print first page
                }
                
                x = leftMargin;
                
                // Alternate row colors
                if (row % 2 == 0) {
                    g2d.setColor(new Color(240, 240, 240));
                    g2d.fillRect(leftMargin, y - 10, availableWidth, 12);
                    g2d.setColor(Color.BLACK);
                }
                
                for (int col = 0; col < columnCount; col++) {
                    Object value = tableModel.getValueAt(row, col);
                    String cellValue = value != null ? value.toString() : "";
                    
                    // Truncate long values
                    if (cellValue.length() > 20) {
                        cellValue = cellValue.substring(0, 17) + "...";
                    }
                    
                    g2d.drawString(cellValue, x + 5, y);
                    
                    // Draw vertical line
                    g2d.drawLine(x, y - 10, x, y + 2);
                    
                    x += columnWidths[col];
                }
                
                // Draw last vertical line
                g2d.drawLine(x, y - 10, x, y + 2);
                
                // Draw horizontal line
                g2d.drawLine(leftMargin, y + 2, pageWidth - leftMargin, y + 2);
                
                y += 12;
            }
            
            // Draw table border
            g2d.drawRect(leftMargin, headerY - 12, availableWidth, y - headerY + 2);
            
            // Print footer
            y += 30;
            g2d.setFont(new Font("Segoe UI", Font.ITALIC, 8));
            String footer = "Printed on: " + new java.util.Date();
            g2d.drawString(footer, leftMargin, y);
            
            return PAGE_EXISTS;
        }
    });
    
    // Show print dialog
    if (printerJob.printDialog()) {
        try {
            printerJob.print();
            JOptionPane.showMessageDialog(this,
                "Print job sent successfully!",
                "Print Success",
                JOptionPane.INFORMATION_MESSAGE);
        } catch (PrinterException e) {
            logger.log(Level.SEVERE, "Error printing", e);
            JOptionPane.showMessageDialog(this,
                "Error printing: " + e.getMessage(),
                "Print Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        lbl_course = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txt_unit = new javax.swing.JTextField();
        txt_lecturer = new javax.swing.JTextField();
        txt_title = new javax.swing.JTextField();
        combo_code = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        table_results = new javax.swing.JTable();
        btn_print = new javax.swing.JButton();
        btn_back = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbl_course.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lbl_course.setForeground(new java.awt.Color(255, 255, 255));
        lbl_course.setText("RESULT SHEET FOR ");
        jPanel2.add(lbl_course, new org.netbeans.lib.awtextra.AbsoluteConstraints(629, 4, 320, 40));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 190, 1580, 50));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("UNIT LOAD :");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(1200, 80, 100, 30));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("NAME OF LECTURER :");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 80, 140, 30));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("COURSE CODE :");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 80, 140, 30));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setText("COURSE TITLE :");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 80, 140, 30));

        txt_unit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_unitActionPerformed(evt);
            }
        });
        jPanel1.add(txt_unit, new org.netbeans.lib.awtextra.AbsoluteConstraints(1290, 80, 100, 30));

        txt_lecturer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_lecturerActionPerformed(evt);
            }
        });
        jPanel1.add(txt_lecturer, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 80, 230, 30));

        txt_title.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_titleActionPerformed(evt);
            }
        });
        jPanel1.add(txt_title, new org.netbeans.lib.awtextra.AbsoluteConstraints(920, 80, 230, 30));

        jPanel1.add(combo_code, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 80, 150, 30));

        table_results.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(table_results);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 310, 1370, 370));

        btn_print.setBackground(new java.awt.Color(0, 102, 102));
        btn_print.setForeground(new java.awt.Color(255, 255, 255));
        btn_print.setText("PRINT");
        btn_print.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_printActionPerformed(evt);
            }
        });
        jPanel1.add(btn_print, new org.netbeans.lib.awtextra.AbsoluteConstraints(1150, 740, 380, 40));

        btn_back.setBackground(new java.awt.Color(0, 102, 102));
        btn_back.setForeground(new java.awt.Color(255, 255, 255));
        btn_back.setText("BACK");
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        jPanel1.add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 750, 380, 40));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1580, 900));

        setBounds(0, 0, 1601, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void txt_unitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_unitActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_unitActionPerformed

    private void txt_lecturerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_lecturerActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_lecturerActionPerformed

    private void txt_titleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_titleActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_titleActionPerformed

    private void btn_printActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_printActionPerformed
        printReport();
    }//GEN-LAST:event_btn_printActionPerformed

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed
       OfferingCourse_Or_Report report = new OfferingCourse_Or_Report();
       report.setVisible(true);
       this.dispose();
    }//GEN-LAST:event_btn_backActionPerformed

    
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new ViewResults().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_back;
    private javax.swing.JButton btn_print;
    private javax.swing.JComboBox<String> combo_code;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lbl_course;
    private javax.swing.JTable table_results;
    private javax.swing.JTextField txt_lecturer;
    private javax.swing.JTextField txt_title;
    private javax.swing.JTextField txt_unit;
    // End of variables declaration//GEN-END:variables
}

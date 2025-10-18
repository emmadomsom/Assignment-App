import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.awt.print.*;

public class StudentsOfferingCourse extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(StudentsOfferingCourse.class.getName());
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String USER = "root";
    private static final String PASS = "Emmadom1234@";

    
    private String courseCode;
    private String courseName;
    private DefaultTableModel tableModel;
    
    public StudentsOfferingCourse() {
        initComponents();
    }
    
    public StudentsOfferingCourse(String courseCode, String courseName) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        initComponents();
        setupTable();
        loadCourseDetails();
        loadStudents();
        updateTitle();
    }
    
    private void updateTitle() {
        // Update the header label to show the course code
        jLabel1.setText("STUDENTS OFFERING " + courseCode);
    }
    
    private void setupTable() {
        String[] columnNames = {
            "S/N",
            "Registration Number",
            "Full Name"
        };
        
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        
        table_students.setModel(tableModel);
        table_students.setRowHeight(35);
        table_students.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table_students.getTableHeader().setBackground(new Color(0, 102, 102));
        table_students.getTableHeader().setForeground(Color.WHITE);
        table_students.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Center align all columns
        javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        
        // Set column widths and center alignment
        table_students.getColumnModel().getColumn(0).setPreferredWidth(100);   // S/N
        table_students.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        
        table_students.getColumnModel().getColumn(1).setPreferredWidth(300);   // Reg No
        table_students.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        
        table_students.getColumnModel().getColumn(2).setPreferredWidth(500);   // Full Name
        table_students.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
    }
    
    private void loadCourseDetails() {
        String query = """
            SELECT 
                course_code,
                course_name,
                semester,
                session,
                level
            FROM courses
            WHERE course_code = ?
        """;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, courseCode);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                // Populate text fields with course details
                txt_coursecode.setText(rs.getString("course_code"));
                txt_title.setText(rs.getString("course_name"));
                txt_semester.setText(rs.getString("semester"));
                txt_session.setText(rs.getString("session"));
                txt_levek.setText(rs.getString("level"));
            // Make text fields non-editable
                txt_coursecode.setEditable(false);
                txt_title.setEditable(false);
                txt_semester.setEditable(false);
                txt_session.setEditable(false);
                txt_levek.setEditable(false);
                
                // Style text fields
                Font textFieldFont = new Font("Segoe UI", Font.BOLD, 12);
                txt_coursecode.setFont(textFieldFont);
                txt_title.setFont(textFieldFont);
                txt_semester.setFont(textFieldFont);
                txt_session.setFont(textFieldFont);
                txt_levek.setFont(textFieldFont);
                
                // Set background color for read-only fields
                Color readOnlyColor = new Color(240, 240, 240);
                txt_coursecode.setBackground(readOnlyColor);
                txt_title.setBackground(readOnlyColor);
                txt_semester.setBackground(readOnlyColor);
                txt_session.setBackground(readOnlyColor);
                txt_levek.setBackground(readOnlyColor);
                
                logger.info("Loaded course details for: " + courseCode);
                } else {
                JOptionPane.showMessageDialog(this,
                    "Course details not found for: " + courseCode,
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading course details", e);
            JOptionPane.showMessageDialog(this,
                "Error loading course details: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadStudents() {
        String query = """
            SELECT 
                s.reg_no,
                s.full_name
            FROM students s
            INNER JOIN registrations r ON s.reg_no = r.reg_no
            WHERE r.course_code = ?
            ORDER BY s.full_name ASC
        """;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, courseCode);
            ResultSet rs = pstmt.executeQuery();
            
            tableModel.setRowCount(0);
            int serialNumber = 1;
            
            while (rs.next()) {
                Object[] row = {
                    serialNumber++,
                    rs.getString("reg_no"),
                    rs.getString("full_name")
                };
                tableModel.addRow(row);
            }
            logger.info("Loaded " + (serialNumber - 1) + " students for course: " + courseCode);
            
            // Show summary message if no students
            if (serialNumber == 1) {
                JOptionPane.showMessageDialog(this,
                    "No students have registered for " + courseCode + " yet.",
                    "No Students",
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading students for course: " + courseCode, e);
            JOptionPane.showMessageDialog(this,
                "Error loading students: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void printReport() {
    PrinterJob printerJob = PrinterJob.getPrinterJob();
    printerJob.setJobName("Students Offering " + courseCode + " Report");
    
    printerJob.setPrintable(new Printable() {
        @Override
        public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
            if (pageIndex > 0) {
                return NO_SUCH_PAGE;
            }
            
            Graphics2D g2d = (Graphics2D) graphics;
            g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            
            // Scale to fit page
            double scaleX = pageFormat.getImageableWidth() / jPanel1.getWidth();
            double scaleY = pageFormat.getImageableHeight() / jPanel1.getHeight();
            double scale = Math.min(scaleX, scaleY);
            g2d.scale(scale, scale);
            
            // Print the entire jPanel1 (which contains all components)
            jPanel1.printAll(graphics);
            
            return PAGE_EXISTS;
        }
    });
    
    // Show print dialog
    boolean doPrint = printerJob.printDialog();
    if (doPrint) {
        try {
            printerJob.print();
            JOptionPane.showMessageDialog(this,
                "Document sent to printer successfully!",
                "Print Success",
                JOptionPane.INFORMATION_MESSAGE);
        } catch (PrinterException e) {
            logger.log(Level.SEVERE, "Error printing document", e);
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
        main_panel = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        table_students = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        txt_levek = new javax.swing.JTextField();
        txt_coursecode = new javax.swing.JTextField();
        txt_title = new javax.swing.JTextField();
        txt_semester = new javax.swing.JTextField();
        txt_session = new javax.swing.JTextField();
        btn_back = new javax.swing.JButton();
        btn_print = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        main_panel.setBackground(new java.awt.Color(0, 102, 102));
        main_panel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("STUDENT OFFERING COURSE");
        main_panel.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 30, 680, 80));

        jPanel1.add(main_panel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 150));

        table_students.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(table_students);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 290, 1300, 460));

        jLabel2.setText("LEVEL :");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(1340, 190, 90, 30));

        jLabel3.setText("COURSE CODE :");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 190, 90, 30));

        jLabel4.setText("COURSE TITLE :");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 190, 90, 30));

        jLabel5.setText("SEMESTER :");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 190, 90, 30));

        jLabel6.setText("SESSION :");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(1110, 190, 90, 30));

        txt_levek.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_levekActionPerformed(evt);
            }
        });
        jPanel1.add(txt_levek, new org.netbeans.lib.awtextra.AbsoluteConstraints(1410, 190, 130, 30));
        jPanel1.add(txt_coursecode, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 192, 150, 30));

        txt_title.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_titleActionPerformed(evt);
            }
        });
        jPanel1.add(txt_title, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 190, 310, 30));

        txt_semester.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_semesterActionPerformed(evt);
            }
        });
        jPanel1.add(txt_semester, new org.netbeans.lib.awtextra.AbsoluteConstraints(910, 190, 130, 30));

        txt_session.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_sessionActionPerformed(evt);
            }
        });
        jPanel1.add(txt_session, new org.netbeans.lib.awtextra.AbsoluteConstraints(1180, 190, 130, 30));

        btn_back.setBackground(new java.awt.Color(0, 102, 102));
        btn_back.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_back.setForeground(new java.awt.Color(255, 255, 255));
        btn_back.setText("BACK");
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        jPanel1.add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 780, 380, 30));

        btn_print.setBackground(new java.awt.Color(0, 102, 102));
        btn_print.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_print.setForeground(new java.awt.Color(255, 255, 255));
        btn_print.setText("PRINT");
        btn_print.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_printActionPerformed(evt);
            }
        });
        jPanel1.add(btn_print, new org.netbeans.lib.awtextra.AbsoluteConstraints(1160, 770, 380, 30));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 900));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txt_levekActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_levekActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_levekActionPerformed

    private void txt_titleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_titleActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_titleActionPerformed

    private void txt_semesterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_semesterActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_semesterActionPerformed

    private void txt_sessionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_sessionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_sessionActionPerformed

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed
        ViewStudentOffering student = new ViewStudentOffering();
        student.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_backActionPerformed

    private void btn_printActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_printActionPerformed
        printReport();
    }//GEN-LAST:event_btn_printActionPerformed

    
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new StudentsOfferingCourse().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_back;
    private javax.swing.JButton btn_print;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel main_panel;
    private javax.swing.JTable table_students;
    private javax.swing.JTextField txt_coursecode;
    private javax.swing.JTextField txt_levek;
    private javax.swing.JTextField txt_semester;
    private javax.swing.JTextField txt_session;
    private javax.swing.JTextField txt_title;
    // End of variables declaration//GEN-END:variables
}

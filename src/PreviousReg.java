
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PreviousReg extends javax.swing.JFrame {
    
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(PreviousReg.class.getName());
    private DefaultTableModel tableModel;
    
    // Database connection parameters
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String USER = "root";
    private static final String PASS = "Emmadom1234@";

    
    public PreviousReg() {
        initComponents();
        setupTable();
        loadRegistrationHistory();
        setLocationRelativeTo(null);
        setTitle("Previous Registrations");
    }
    
    private void setupTable() {
        // Create table model with custom columns
        String[] columnNames = {"Semester", "Session", "Date Registered", "View Courses", "Print"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Only button columns are "editable" (clickable)
                return column == 3 || column == 4;
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 3 || column == 4) {
                    return JButton.class;
                }
                return String.class;
            }
        };
        
        table_registration.setModel(tableModel);
        
        // Set column widths
        table_registration.getColumnModel().getColumn(0).setPreferredWidth(150); // Semester
        table_registration.getColumnModel().getColumn(1).setPreferredWidth(120); // Session
        table_registration.getColumnModel().getColumn(2).setPreferredWidth(180); // Date
        table_registration.getColumnModel().getColumn(3).setPreferredWidth(120); // View Courses
        table_registration.getColumnModel().getColumn(4).setPreferredWidth(100); // Print
        
        // Custom renderer and editor for buttons
        table_registration.getColumn("View Courses").setCellRenderer(new ButtonRenderer());
        table_registration.getColumn("View Courses").setCellEditor(new ButtonEditor("View Courses"));
        
        table_registration.getColumn("Print").setCellRenderer(new ButtonRenderer());
        table_registration.getColumn("Print").setCellEditor(new ButtonEditor("Print"));
        
        table_registration.setRowHeight(40);
    }
    
    private void loadRegistrationHistory() {
        if (UserSession.getInstance().getRegistrationNumber() == null) {
            JOptionPane.showMessageDialog(this, "No user session found. Please login first.");
            return;
        }
        
        String regNo = UserSession.getInstance().getRegistrationNumber();
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
                
                // Query to get distinct registration periods for the student
                String sql = "SELECT DISTINCT semester, session, MIN(registration_date) as first_registration " +
                           "FROM registrations WHERE reg_no = ? " +
                           "GROUP BY semester, session " +
                           "ORDER BY first_registration DESC";
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, regNo);
                    
                    try (ResultSet rs = pstmt.executeQuery()) {
                        // Clear existing rows
                        tableModel.setRowCount(0);
                        
                        while (rs.next()) {
                            String semester = rs.getString("semester");
                            String session = rs.getString("session");
                            Timestamp registrationDate = rs.getTimestamp("first_registration");
                            
                            String formattedDate = "";
                            if (registrationDate != null) {
                                formattedDate = registrationDate.toLocalDateTime()
                                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                            }
                            
                            JButton viewButton = new JButton("View Courses");
                            viewButton.setBackground(new Color(0, 102, 102));
                            viewButton.setForeground(Color.WHITE);
                            
                            JButton printButton = new JButton("Print");
                            printButton.setBackground(new Color(0, 102, 102));
                            printButton.setForeground(Color.WHITE);
                            
                            Object[] row = {
                                semester,
                                session,
                                formattedDate,
                                viewButton,
                                printButton
                            };
                            
                            tableModel.addRow(row);
                        }
                        
                        if (tableModel.getRowCount() == 0) {
                            JOptionPane.showMessageDialog(this, 
                                "No previous registrations found for " + 
                                UserSession.getInstance().getFullName());
                        }
                    }
                }
            }
            } catch (ClassNotFoundException e) {
            logger.severe("MySQL JDBC Driver not found: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Database driver not found!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            logger.severe("Database error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading registration history: " + e.getMessage());
        }
    }
    private void viewCourses(String semester, String session) {
        if (UserSession.getInstance().getRegistrationNumber() == null) {
            JOptionPane.showMessageDialog(this, "No user session found.");
            return;
        }
        
        String regNo = UserSession.getInstance().getRegistrationNumber();
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
                
                String sql = "SELECT course_code, course_name, unit_load, registration_date " +
                           "FROM registrations WHERE reg_no = ? AND semester = ? AND session = ? " +
                           "ORDER BY course_code";
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, regNo);
                    pstmt.setString(2, semester);
                    pstmt.setString(3, session);
                    
                    try (ResultSet rs = pstmt.executeQuery()) {
                        
                        // Create a dialog to show courses
                        JDialog courseDialog = new JDialog(this, "Registered Courses - " + semester + " " + session, true);
                        courseDialog.setLayout(new BorderLayout());
                        courseDialog.setSize(600, 400);
                        courseDialog.setLocationRelativeTo(this);
                        
                        // Create table for courses
                        String[] courseColumns = {"Course Code", "Course Name", "Unit Load", "Date Registered"};
                        DefaultTableModel courseModel = new DefaultTableModel(courseColumns, 0);
                        JTable courseTable = new JTable(courseModel);
                        
                        int totalUnits = 0;
                        while (rs.next()) {
                            String courseCode = rs.getString("course_code");
                            String courseName = rs.getString("course_name");
                            int unitLoad = rs.getInt("unit_load");
                            Timestamp regDate = rs.getTimestamp("registration_date");
                            
                            String formattedDate = "";
                            if (regDate != null) {
                                formattedDate = regDate.toLocalDateTime()
                                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                            }
                            
                            courseModel.addRow(new Object[]{courseCode, courseName, unitLoad, formattedDate});
                            totalUnits += unitLoad;
                        }
                        
                        // Add total units label
                        JLabel totalLabel = new JLabel("Total Units: " + totalUnits);
                        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
                        totalLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                        
                        courseDialog.add(new JScrollPane(courseTable), BorderLayout.CENTER);
                        courseDialog.add(totalLabel, BorderLayout.SOUTH);
                        
                        courseDialog.setVisible(true);
                    }
                }
            }
            
        } catch (ClassNotFoundException e) {
            logger.severe("MySQL JDBC Driver not found: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Database driver not found!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            logger.severe("Database error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading courses: " + e.getMessage());
        }
    }
    
    private void printRegistration(String semester, String session) {
        // Simple print functionality - you can enhance this
        JOptionPane.showMessageDialog(this, 
            "Print functionality for " + semester + " " + session + " will be implemented here.\n" +
            "You can integrate with Java Print API or generate PDF reports.",
            "Print Registration", 
            JOptionPane.INFORMATION_MESSAGE);
        
        // TODO: Implement actual printing functionality
        // This could involve:
        // 1. Generating a PDF report using libraries like iText
        // 2. Using Java's PrinterJob class
        // 3. Creating a formatted HTML report
    }
    
    // Button Renderer class
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            if (value instanceof JButton) {
                JButton button = (JButton) value;
                setText(button.getText());
                setBackground(button.getBackground());
                setForeground(button.getForeground());
            }
            return this;
        }
    }
    // Button Editor class
    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String buttonText;
        private int currentRow;
        
        public ButtonEditor(String text) {
            super(new JCheckBox());
            buttonText = text;
            button = new JButton(text);
            button.setOpaque(true);
            button.setBackground(new Color(0, 102, 102));
            button.setForeground(Color.WHITE);
            
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String semester = tableModel.getValueAt(currentRow, 0).toString();
                    String session = tableModel.getValueAt(currentRow, 1).toString();
                    
                    if (buttonText.equals("View Courses")) {
                        viewCourses(semester, session);
                    } else if (buttonText.equals("Print")) {
                        printRegistration(semester, session);
                    }
                    
                    fireEditingStopped();
                }
            });
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            currentRow = row;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            return button;
        }
    }
    

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        table_registration = new javax.swing.JTable();
        btn_back = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("PREVIOUS REGISTRATIONS");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 60, 600, 80));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 200));

        table_registration.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(table_registration);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 270, 1230, -1));

        btn_back.setBackground(new java.awt.Color(0, 102, 102));
        btn_back.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btn_back.setForeground(new java.awt.Color(255, 255, 255));
        btn_back.setText("BACK");
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        jPanel1.add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 740, 480, 40));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1580, 900));

        setBounds(0, 0, 1601, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed
        CourseRegistration dashboard = new CourseRegistration();
        dashboard.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_backActionPerformed

    
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new PreviousReg().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_back;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable table_registration;
    // End of variables declaration//GEN-END:variables
}

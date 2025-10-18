import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ApproveNewStudent extends javax.swing.JFrame {
    
    private static final Logger logger = Logger.getLogger(ApproveNewStudent.class.getName());
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String USER = "root";
    private static final String PASS = "Emmadom1234@";
    
    private DefaultTableModel tableModel;
    
    public ApproveNewStudent() {
        initComponents();
        setupTable();
        loadPendingStudents();
        setTitle("Admin Approve New Student");
    }
    
    private void setupTable() {
        // Create table model with columns
        String[] columnNames = {"ID", "Full Name", "Reg No", "Department", 
                               "Email", "Level", "Session", "Date", "Actions"};
        
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Only Actions column is editable (for buttons)
                return column == 8;
            }
        };
        
        table_approve.setModel(tableModel);
        
        // Set column widths
        table_approve.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        table_approve.getColumnModel().getColumn(1).setPreferredWidth(200); // Full Name
        table_approve.getColumnModel().getColumn(2).setPreferredWidth(120); // Reg No
        table_approve.getColumnModel().getColumn(3).setPreferredWidth(150); // Department
        table_approve.getColumnModel().getColumn(4).setPreferredWidth(180); // Email
        table_approve.getColumnModel().getColumn(5).setPreferredWidth(80);  // Level
        table_approve.getColumnModel().getColumn(6).setPreferredWidth(100); // Session
        table_approve.getColumnModel().getColumn(7).setPreferredWidth(120); // Date
        table_approve.getColumnModel().getColumn(8).setPreferredWidth(180); // Actions
        
        // Set row height for better visibility
        table_approve.setRowHeight(35);
        
         // Add mouse listener for row clicks to view details
        table_approve.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table_approve.rowAtPoint(evt.getPoint());
                int col = table_approve.columnAtPoint(evt.getPoint());
                
                if (row >= 0) {
                    if (col == 8) {
                        // Actions column clicked
                        showActionsDialog(row);
                    } else {
                        // Any other column clicked - show details
                        showStudentDetails(row);
                    }
                }
            }
        });
    }
    
    private void loadPendingStudents() {
    // Clear existing rows
    tableModel.setRowCount(0);
    
    String query = """
        SELECT id, full_name, reg_no, department, email, level, session, registration_date
        FROM pending_students
        WHERE status = 'PENDING'
        ORDER BY registration_date DESC
        """;
    
    try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
         PreparedStatement pstmt = conn.prepareStatement(query);
         ResultSet rs = pstmt.executeQuery()) {
        
        while (rs.next()) {
            Object[] rowData = {
                rs.getInt("id"),
                rs.getString("full_name"),
                rs.getString("reg_no"),
                rs.getString("department"),
                rs.getString("email"),
                rs.getString("level"),
                rs.getString("session"),
                rs.getTimestamp("registration_date"),
                "View Actions"
            };
            tableModel.addRow(rowData);
        }
        
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                "No pending student registrations at the moment.",
                "No Pending Requests",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Close this window and don't proceed
            this.dispose();
        }
        
    } catch (SQLException e) {
        logger.log(Level.SEVERE, "Error loading pending students", e);
        JOptionPane.showMessageDialog(this,
            "Error loading pending students: " + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE);
        
        // Close this window on error
        this.dispose();
    }
}
    
    private void showStudentDetails(int row) {
        int studentId = (int) tableModel.getValueAt(row, 0);
        
        String query = """
            SELECT * FROM pending_students WHERE id = ?
            """;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                // Create detailed view dialog
                JDialog detailsDialog = new JDialog(this, "Student Details", true);
                detailsDialog.setLayout(new BorderLayout());
                detailsDialog.setSize(600, 500);
                detailsDialog.setLocationRelativeTo(this);
                
                // Create panel for details
                JPanel detailsPanel = new JPanel();
                detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
                detailsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                detailsPanel.setBackground(Color.WHITE);
                
                // Add student information
                addDetailRow(detailsPanel, "Full Name:", rs.getString("full_name"));
                addDetailRow(detailsPanel, "Registration Number:", rs.getString("reg_no"));
                addDetailRow(detailsPanel, "Department:", rs.getString("department"));
                addDetailRow(detailsPanel, "Email:", rs.getString("email"));
                addDetailRow(detailsPanel, "Level:", rs.getString("level"));
                addDetailRow(detailsPanel, "Session:", rs.getString("session"));
                addDetailRow(detailsPanel, "Registration Date:", rs.getTimestamp("registration_date").toString());
                
                // Add profile picture if available
                String picturePath = rs.getString("profile_picture");
                if (picturePath != null && !picturePath.isEmpty()) {
                    try {
                        ImageIcon imageIcon = new ImageIcon(picturePath);
                        Image image = imageIcon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                        JLabel pictureLabel = new JLabel(new ImageIcon(image));
                        pictureLabel.setBorder(BorderFactory.createTitledBorder("Profile Picture"));
                        pictureLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                        detailsPanel.add(Box.createVerticalStrut(10));
                        detailsPanel.add(pictureLabel);
                    } catch (Exception e) {
                        logger.log(Level.WARNING, "Error loading profile picture", e);
                    }
                }
                
                // Add buttons panel
                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
                buttonPanel.setBackground(Color.WHITE);
                
                JButton approveBtn = new JButton("APPROVE");
                approveBtn.setBackground(new Color(0, 153, 0));
                approveBtn.setForeground(Color.WHITE);
                approveBtn.setPreferredSize(new Dimension(120, 35));
                approveBtn.addActionListener(e -> {
                    detailsDialog.dispose();
                    approveStudent(studentId, row);
                });
                
                JButton rejectBtn = new JButton("REJECT");
                rejectBtn.setBackground(new Color(204, 0, 0));
                rejectBtn.setForeground(Color.WHITE);
                rejectBtn.setPreferredSize(new Dimension(120, 35));
                rejectBtn.addActionListener(e -> {
                    detailsDialog.dispose();
                    rejectStudent(studentId, row);
                });
                
                JButton closeBtn = new JButton("CLOSE");
                closeBtn.setBackground(new Color(102, 102, 102));
                closeBtn.setForeground(Color.WHITE);
                closeBtn.setPreferredSize(new Dimension(120, 35));
                closeBtn.addActionListener(e -> detailsDialog.dispose());
                
                buttonPanel.add(approveBtn);
                buttonPanel.add(rejectBtn);
                buttonPanel.add(closeBtn);
                
                detailsPanel.add(Box.createVerticalStrut(20));
                detailsPanel.add(buttonPanel);
                
                JScrollPane scrollPane = new JScrollPane(detailsPanel);
                detailsDialog.add(scrollPane, BorderLayout.CENTER);
                detailsDialog.setVisible(true);
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading student details", e);
            JOptionPane.showMessageDialog(this,
                "Error loading student details: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void addDetailRow(JPanel panel, String label, String value) {
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rowPanel.setBackground(Color.WHITE);
        
        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblLabel.setPreferredSize(new Dimension(180, 25));
        
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        rowPanel.add(lblLabel);
        rowPanel.add(lblValue);
        panel.add(rowPanel);
    }
    
    private void showActionsDialog(int row) {
        showStudentDetails(row);
    }
    
    private void approveStudent(int pendingId, int tableRow) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to APPROVE this student?\n" +
            "The student will be added to the system.",
            "Confirm Approval",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(DB_URL, USER, PASS);
            conn.setAutoCommit(false);
            
            // Get student data from pending_students
            String selectQuery = "SELECT full_name, reg_no, level, password FROM pending_students WHERE id = ?";
            String fullName, regNo, level, password;
            
            try (PreparedStatement pstmt = conn.prepareStatement(selectQuery)) {
                pstmt.setInt(1, pendingId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    fullName = rs.getString("full_name");
                    regNo = rs.getString("reg_no");
                    level = rs.getString("level");
                    password = rs.getString("password");
                } else {
                    throw new SQLException("Pending student not found");
                }
            }
            
            // Insert into students table
            String insertQuery = "INSERT INTO students (full_name, reg_no, level, password) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                pstmt.setString(1, fullName);
                pstmt.setString(2, regNo);
                pstmt.setString(3, level);
                pstmt.setString(4, password);
                pstmt.executeUpdate();
            }
            
            // Update status in pending_students
            String updateQuery = "UPDATE pending_students SET status = 'APPROVED', review_date = NOW() WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
                pstmt.setInt(1, pendingId);
                pstmt.executeUpdate();
            }
            
            conn.commit();
            
            JOptionPane.showMessageDialog(this,
                "Student approved successfully!\n" +
                "Name: " + fullName + "\n" +
                "Registration Number: " + regNo,
                "Approval Successful",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Remove from table
            tableModel.removeRow(tableRow);
            
            } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.log(Level.SEVERE, "Error rolling back transaction", ex);
                }
            }
            logger.log(Level.SEVERE, "Error approving student", e);
            JOptionPane.showMessageDialog(this,
                "Error approving student: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    logger.log(Level.SEVERE, "Error closing connection", e);
                }
            }
        }
    }
    
    private void rejectStudent(int pendingId, int tableRow) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to REJECT this student?\n" +
            "The student will be blacklisted for 3 days.",
            "Confirm Rejection",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(DB_URL, USER, PASS);
            conn.setAutoCommit(false);
            
            // Get student data from pending_students
            String selectQuery = "SELECT * FROM pending_students WHERE id = ?";
            String fullName, regNo, email, department, level, session;
            
            try (PreparedStatement pstmt = conn.prepareStatement(selectQuery)) {
                pstmt.setInt(1, pendingId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    fullName = rs.getString("full_name");
                    regNo = rs.getString("reg_no");
                    email = rs.getString("email");
                    department = rs.getString("department");
                    level = rs.getString("level");
                    session = rs.getString("session");
                } else {
                    throw new SQLException("Pending student not found");
                }
            }
            
            // Insert into blacklist table (create if doesn't exist)
            String insertBlacklistQuery = """
                INSERT INTO blacklist 
                (full_name, reg_no, email, department, level, session, blacklist_date, expiry_date, reason)
                VALUES (?, ?, ?, ?, ?, ?, NOW(), DATE_ADD(NOW(), INTERVAL 3 DAY), 'Registration Rejected')
                """;
            try (PreparedStatement pstmt = conn.prepareStatement(insertBlacklistQuery)) {
                pstmt.setString(1, fullName);
                pstmt.setString(2, regNo);
                pstmt.setString(3, email);
                pstmt.setString(4, department);
                pstmt.setString(5, level);
                pstmt.setString(6, session);
                pstmt.executeUpdate();
            }
            
            // Update status in pending_students
            String updateQuery = "UPDATE pending_students SET status = 'REJECTED', review_date = NOW() WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
                pstmt.setInt(1, pendingId);
                pstmt.executeUpdate();
            }
            
            conn.commit();
            
            JOptionPane.showMessageDialog(this,
                "Student registration rejected!\n\n" +
                "Name: " + fullName + "\n" +
                "Registration Number: " + regNo + "\n\n" +
                "The student has been blacklisted for 3 days.",
                "Rejection Successful",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Remove from table
            tableModel.removeRow(tableRow);
            
            } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.log(Level.SEVERE, "Error rolling back transaction", ex);
                }
            }
            logger.log(Level.SEVERE, "Error rejecting student", e);
            JOptionPane.showMessageDialog(this,
                "Error rejecting student: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    logger.log(Level.SEVERE, "Error closing connection", e);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        table_approve = new javax.swing.JTable();
        btn_back = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("APPROVE NEW STUDENTS");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 60, 580, 80));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 170));

        table_approve.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(table_approve);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 280, 1290, 380));

        btn_back.setBackground(new java.awt.Color(0, 102, 102));
        btn_back.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_back.setForeground(new java.awt.Color(255, 255, 255));
        btn_back.setText("BACK");
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        jPanel1.add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 730, 390, 40));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 900));

        setBounds(0, 0, 1601, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed
        AdminDashboard dashboard = new AdminDashboard();
        dashboard.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_backActionPerformed

    
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new ApproveNewStudent().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_back;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable table_approve;
    // End of variables declaration//GEN-END:variables
}

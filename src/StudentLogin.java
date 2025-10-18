import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.sql.*;

public class StudentLogin extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(StudentLogin.class.getName());

    // Database connection parameters - adjust these according to your database setup
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "Emmadom1234@";
    
    public StudentLogin() {
        initComponents();
        setupEventListeners();
        setLocationRelativeTo(null); // Center the window
        setResizable(false);
        setTitle("Student Login System");
        
    }
    
    private void setupEventListeners() {
        // Add key listener for Enter key press on password field
        txt_password.addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
            
            @Override
            public void keyReleased(KeyEvent e) {}
        });
        
        // Add key listener for Enter key press on username field
        txt_username.addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    txt_password.requestFocus();
                }
            }
            
            @Override
            public void keyReleased(KeyEvent e) {}
        });
    }
    
    // Updated performLogin method to work with UserData and UserSession
    private void performLogin() {
    String username = txt_username.getText().trim();
    String password = new String(txt_password.getPassword());
    
    // Validate input
    if (username.isEmpty() || password.isEmpty()) {
        showMessage("Please fill in all fields!", "Input Error", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    // Authenticate user and get user data
    UserData userData = authenticateUser(username, password);
    if (userData != null) {
        // Store user data in session including level
        UserSession.getInstance().setUserData(
            userData.getRegistrationNumber(), 
            userData.getFullName(),
            userData.getLevel()
        );
        
        showMessage("Login successful! Welcome, " + userData.getFullName(), "Success", JOptionPane.INFORMATION_MESSAGE);
        
        // Open StudentDashboard and close login window
        StudentDashboard dashboard = new StudentDashboard();
        dashboard.setVisible(true);
        this.dispose();
        
    } else {
        showMessage("Invalid username or password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
        clearFields();
        txt_username.requestFocus();
    }
}

// Updated authenticateUser method to return UserData with level
private UserData authenticateUser(String username, String password) {
    try {
        // Load MySQL JDBC driver (optional in modern JDBC versions)
        Class.forName("com.mysql.cj.jdbc.Driver");
        
        // Establish connection
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
            
            // Removed student_id from SELECT since it's not needed
            String sql = "SELECT reg_no, full_name, level FROM students WHERE reg_no = ? AND password = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, username);
                pstmt.setString(2, password); // Plain text password comparison
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        // Return UserData object with all user information
                        return new UserData(
                            rs.getString("reg_no"),         // Registration number
                            rs.getString("full_name"),      // Full name
                            rs.getString("level")           // Level
                        );
                    }
                }
            }
        }
        
    } catch (ClassNotFoundException e) {
        logger.severe("MySQL JDBC Driver not found: " + e.getMessage());
        showMessage("Database driver not found!", "System Error", JOptionPane.ERROR_MESSAGE);
    } catch (SQLException e) {
        logger.severe("Database connection error: " + e.getMessage());
        showMessage("Database connection failed: " + e.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
    }
    
    return null; // Return null if authentication failed
}

private void clearFields() {
    txt_username.setText("");
    txt_password.setText("");
}

// Added the missing showMessage method
private void showMessage(String message, String title, int messageType) {
    JOptionPane.showMessageDialog(this, message, title, messageType);
}

// UserData class to hold user information including level
class UserData {
    private String registrationNumber;
    private String fullName;
    private String level;
    
    // FIXED: Removed the extra 'username' parameter from constructor
    public UserData(String registrationNumber, String fullName, String level) {
        this.registrationNumber = registrationNumber;
        this.fullName = fullName;
        this.level = level;
    }
    
    public String getRegistrationNumber() { return registrationNumber; }
    public String getFullName() { return fullName; }
    public String getLevel() { return level; }
}

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txt_username = new javax.swing.JTextField();
        txt_password = new javax.swing.JPasswordField();
        btn_login = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        checkbox_showpassword = new javax.swing.JCheckBox();
        btn_back = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(0, 102, 102));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setText("PASSWORD :");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 170, 80, -1));

        jLabel2.setText("USERNAME : ");
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 120, 120, -1));
        jPanel2.add(txt_username, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 112, 300, 40));
        jPanel2.add(txt_password, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 160, 300, 40));

        btn_login.setBackground(new java.awt.Color(0, 102, 102));
        btn_login.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_login.setForeground(new java.awt.Color(255, 255, 255));
        btn_login.setText("LOGIN");
        btn_login.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_loginActionPerformed(evt);
            }
        });
        jPanel2.add(btn_login, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 260, 170, 40));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 102, 102));
        jLabel3.setText("STUDENT LOGIN");
        jPanel2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 30, 150, -1));

        checkbox_showpassword.setText("SHOW PASSWORD");
        checkbox_showpassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                checkbox_showpasswordActionPerformed(evt);
            }
        });
        jPanel2.add(checkbox_showpassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 200, -1, -1));

        btn_back.setBackground(new java.awt.Color(0, 102, 102));
        btn_back.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_back.setForeground(new java.awt.Color(255, 255, 255));
        btn_back.setText("BACK");
        btn_back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_backActionPerformed(evt);
            }
        });
        jPanel2.add(btn_back, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 320, 120, -1));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 190, 590, 370));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 700));

        setBounds(0, 0, 916, 709);
    }// </editor-fold>//GEN-END:initComponents

    private void btn_loginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_loginActionPerformed
        performLogin();
    }//GEN-LAST:event_btn_loginActionPerformed

    private void checkbox_showpasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_checkbox_showpasswordActionPerformed
        if (checkbox_showpassword.isSelected()) {
        txt_password.setEchoChar((char) 0); // Show password as plain text
    } else {
        txt_password.setEchoChar('*'); // Mask password
        }   
    }//GEN-LAST:event_checkbox_showpasswordActionPerformed

    private void btn_backActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_backActionPerformed

        FirstPage dashboard = new FirstPage();
        dashboard.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btn_backActionPerformed

    
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new StudentLogin().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_back;
    private javax.swing.JButton btn_login;
    private javax.swing.JCheckBox checkbox_showpassword;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPasswordField txt_password;
    private javax.swing.JTextField txt_username;
    // End of variables declaration//GEN-END:variables
}

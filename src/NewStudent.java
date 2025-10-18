import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

public class NewStudent extends javax.swing.JFrame {
    
    private static final Logger logger = Logger.getLogger(NewStudent.class.getName());
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String USER = "root";
    private static final String PASS = "Emmadom1234@";
    
    private File selectedImageFile;
    private String uploadedImagePath;
    
    public NewStudent() {
        initComponents();
        setupComponents();
    }
    
    private void setupComponents() {
        // Hide password panel initially
        panel_password.setVisible(false);
        
        // Set up show password checkboxes
        jCheckBox3.addActionListener(e -> {
            if (jCheckBox3.isSelected()) {
                txt_password.setEchoChar((char) 0);
            } else {
                txt_password.setEchoChar('•');
            }
        });
        
        jCheckBox2.addActionListener(e -> {
            if (jCheckBox2.isSelected()) {
                txt_confirmpassword.setEchoChar((char) 0);
            } else {
                txt_confirmpassword.setEchoChar('•');
            }
        });
        
        // Set up upload button
        btn_upload.addActionListener(e -> uploadProfilePicture());
        
        // Set up next button
        btn_next.addActionListener(e -> showPasswordPanel());
        
        // Set up create account button
        btn_account.addActionListener(e -> createStudentAccount());
        
        // Add placeholder styling to lbl_picture
        lbl_picture.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        lbl_picture.setHorizontalAlignment(SwingConstants.CENTER);
        lbl_picture.setVerticalAlignment(SwingConstants.CENTER);
        lbl_picture.setText("NO IMAGE");
        lbl_picture.setOpaque(true);
        lbl_picture.setBackground(new Color(240, 240, 240));
    }
    
    private void uploadProfilePicture() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Profile Picture");
        
        // Set file filter for images only
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
            "Image Files (JPG, JPEG, PNG, GIF, BMP)", "jpg", "jpeg", "png", "gif", "bmp");
        fileChooser.setFileFilter(filter);
        
        int result = fileChooser.showOpenDialog(this);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            File tempFile = fileChooser.getSelectedFile();
            
            // Check file size (2MB = 2 * 1024 * 1024 bytes)
            long fileSizeInBytes = tempFile.length();
            long maxSizeInBytes = 2 * 1024 * 1024; // 2MB
            
            if (fileSizeInBytes > maxSizeInBytes) {
                JOptionPane.showMessageDialog(this,
                    "File size is too large!\n\n" +
                    "Selected file size: " + String.format("%.2f", fileSizeInBytes / (1024.0 * 1024.0)) + " MB\n" +
                    "Maximum allowed size: 2 MB\n\n" +
                    "Please select a smaller image.",
                    "File Too Large",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            selectedImageFile = tempFile;
            
            try {
                // Display the image in lbl_picture
                ImageIcon imageIcon = new ImageIcon(selectedImageFile.getAbsolutePath());
                
                // Scale the image to fit the label
                Image image = imageIcon.getImage();
                Image scaledImage = image.getScaledInstance(
                    lbl_picture.getWidth(), 
                    lbl_picture.getHeight(), 
                    Image.SCALE_SMOOTH);
                
                lbl_picture.setIcon(new ImageIcon(scaledImage));
                lbl_picture.setText("");
                
                JOptionPane.showMessageDialog(this,
                    "Profile picture uploaded successfully!\n" +
                    "File size: " + String.format("%.2f", fileSizeInBytes / (1024.0 * 1024.0)) + " MB",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Error loading image", e);
                JOptionPane.showMessageDialog(this,
                    "Error loading image: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showPasswordPanel() {
        // Validate basic information first
        if (!validateBasicInfo()) {
            return;
        }
        
        // Check if profile picture is uploaded
        if (selectedImageFile == null) {
            JOptionPane.showMessageDialog(this,
                "Please upload a profile picture before proceeding.",
                "Profile Picture Required",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Show password panel
        panel_password.setVisible(true);
        
        // Scroll to password panel if needed
        SwingUtilities.invokeLater(() -> {
            panel_password.scrollRectToVisible(panel_password.getBounds());
        });
        
        JOptionPane.showMessageDialog(this,
            "Please create a password for your account.",
            "Next Step",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private boolean validateBasicInfo() {
        // Validate full name
        String fullName = txt_name.getText().trim();
        if (fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter your full name.",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            txt_name.requestFocus();
            return false;
        }
        
        // Validate department
        String department = txt_department.getText().trim();
        if (department.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter your department.",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            txt_department.requestFocus();
            return false;
        }
        
        // Validate registration number
        String regNumber = txt_regnumber.getText().trim();
        if (regNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter your registration number.",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            txt_regnumber.requestFocus();
            return false;
        }
        
        // Check if reg number already exists
        if (isRegNumberExists(regNumber)) {
            JOptionPane.showMessageDialog(this,
                "This registration number is already registered.",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            txt_regnumber.requestFocus();
            return false;
        }
        
        // Validate email
        String email = txt_email.getText().trim();
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter your email address.",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            txt_email.requestFocus();
            return false;
        }
        
        // Validate email format
        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid email address.",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            txt_email.requestFocus();
            return false;
        }
        
        // Check if email already exists in pending_students
        if (isEmailExists(email)) {
            JOptionPane.showMessageDialog(this,
                "This email address is already registered.",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            txt_email.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private boolean validatePassword() {
        char[] password = txt_password.getPassword();
        char[] confirmPassword = txt_confirmpassword.getPassword();
        
        // Check if password is empty
        if (password.length == 0) {
            JOptionPane.showMessageDialog(this,
                "Please enter a password.",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            txt_password.requestFocus();
            return false;
        }
        
        // Check password length
        if (password.length < 6) {
            JOptionPane.showMessageDialog(this,
                "Password must be at least 6 characters long.",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            txt_password.requestFocus();
            return false;
        }
        
        // Check if passwords match
        if (!Arrays.equals(password, confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                "Passwords do not match. Please try again.",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            txt_confirmpassword.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email).matches();
    }
    
    private boolean isRegNumberExists(String regNumber) {
        // Check in both pending_students and students tables
        String query1 = "SELECT COUNT(*) FROM pending_students WHERE reg_no = ?";
        String query2 = "SELECT COUNT(*) FROM students WHERE reg_no = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            
            // Check pending_students
            try (PreparedStatement pstmt = conn.prepareStatement(query1)) {
                pstmt.setString(1, regNumber);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    return true;
                }
            } catch (SQLException e) {
                // Table might not exist yet, continue to check students table
                logger.log(Level.WARNING, "Error checking pending_students table", e);
            }
            
            // Check students
            try (PreparedStatement pstmt = conn.prepareStatement(query2)) {
                pstmt.setString(1, regNumber);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    return true;
                }
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error checking registration number", e);
        }
        
        return false;
    }
    
    private boolean isEmailExists(String email) {
        // Only check pending_students table (students table doesn't have email column)
        String query = "SELECT COUNT(*) FROM pending_students WHERE email = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) > 0) {
                return true;
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error checking email", e);
        }
        
        return false;
    }
    
    private String saveProfilePicture(String regNumber) {
        if (selectedImageFile == null) {
            return null;
        }
        
        try {
            // Create uploads directory if it doesn't exist
            File uploadsDir = new File("uploads/students");
            if (!uploadsDir.exists()) {
                uploadsDir.mkdirs();
            }
            
            // Get file extension
            String fileName = selectedImageFile.getName();
            String extension = fileName.substring(fileName.lastIndexOf("."));
            
            // Create new file name using reg number
            String newFileName = regNumber + extension;
            File destFile = new File(uploadsDir, newFileName);
            
            // Copy file
            Files.copy(selectedImageFile.toPath(), destFile.toPath(), 
                      StandardCopyOption.REPLACE_EXISTING);
            
            return destFile.getAbsolutePath();
            
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error saving profile picture", e);
            return null;
        }
    }
    
    private void createStudentAccount() {
        // Validate password
        if (!validatePassword()) {
            return;
        }
        
        // Confirm account creation
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to submit your registration?\n" +
            "Your account will be sent to the admin for review.",
            "Confirm Registration",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        // Get form data
        String fullName = txt_name.getText().trim();
        String department = txt_department.getText().trim();
        String session = (String) combo_session.getSelectedItem();
        String regNumber = txt_regnumber.getText().trim();
        String email = txt_email.getText().trim();
        String level = (String) combo_level.getSelectedItem();
        String password = new String(txt_password.getPassword());
        
        // Save profile picture
        uploadedImagePath = saveProfilePicture(regNumber);
        
        // Insert into pending_students table for admin review
        String insertQuery = """
            INSERT INTO pending_students 
            (full_name, department, session, reg_no, email, level, password, 
             profile_picture, status, registration_date)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'PENDING', NOW())
            """;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
            
            pstmt.setString(1, fullName);
            pstmt.setString(2, department);
            pstmt.setString(3, session);
            pstmt.setString(4, regNumber);
            pstmt.setString(5, email);
            pstmt.setString(6, level);
            pstmt.setString(7, password); // In production, hash this password!
            pstmt.setString(8, uploadedImagePath);
            
            int rowsInserted = pstmt.executeUpdate();
            
            if (rowsInserted > 0) {
                JOptionPane.showMessageDialog(this,
                    "✓ REGISTRATION REQUEST SUBMITTED SUCCESSFULLY!\n\n" +
                    "Your registration request has been sent to the admin for approval.\n\n" +
                    "Please wait for the admin to review and approve your account.",
                    "Request Sent to Admin",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Close the window
                clearForm();
                
            } else {
                JOptionPane.showMessageDialog(this,
                    "Failed to submit registration. Please try again.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error creating student account", e);
            JOptionPane.showMessageDialog(this,
                "Database error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearForm() {
        FirstPage firstPage = new FirstPage();
        firstPage.setVisible(true);
        this.dispose();    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        lbl_picture = new javax.swing.JLabel();
        panel_password = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        txt_confirmpassword = new javax.swing.JPasswordField();
        jCheckBox2 = new javax.swing.JCheckBox();
        jLabel9 = new javax.swing.JLabel();
        txt_password = new javax.swing.JPasswordField();
        jCheckBox3 = new javax.swing.JCheckBox();
        btn_account = new javax.swing.JButton();
        txt_email = new javax.swing.JTextField();
        txt_name = new javax.swing.JTextField();
        txt_department = new javax.swing.JTextField();
        txt_regnumber = new javax.swing.JTextField();
        btn_upload = new javax.swing.JButton();
        combo_level = new javax.swing.JComboBox<>();
        combo_session = new javax.swing.JComboBox<>();
        btn_next = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("STUDENT REGISTRATION PAGE");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 60, 520, 60));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1590, 160));

        jLabel2.setText("SESSION :");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 320, 60, 30));

        jLabel3.setText("FULL NAME :");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 190, 80, 30));

        jLabel4.setText("DEPARTMENT :");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 250, 80, 30));

        jLabel5.setText("REG NUMBER :");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 190, -1, 30));

        jLabel6.setText("EMAIL :");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 250, 50, 30));

        jLabel7.setText("LEVEL : ");
        jPanel1.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 320, 50, 30));

        lbl_picture.setBackground(new java.awt.Color(204, 204, 204));
        lbl_picture.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jPanel1.add(lbl_picture, new org.netbeans.lib.awtextra.AbsoluteConstraints(890, 180, 250, 170));

        panel_password.setBackground(new java.awt.Color(0, 102, 102));
        panel_password.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("CONFIRM PASSWORD :");
        panel_password.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 200, 160, 30));
        panel_password.add(txt_confirmpassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 240, 420, 30));

        jCheckBox2.setBackground(new java.awt.Color(0, 102, 102));
        jCheckBox2.setForeground(new java.awt.Color(255, 255, 255));
        jCheckBox2.setText("SHOW PASSWORD");
        panel_password.add(jCheckBox2, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 280, -1, -1));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("PASSWORD :");
        panel_password.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 60, 100, 30));

        txt_password.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_passwordActionPerformed(evt);
            }
        });
        panel_password.add(txt_password, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 110, 420, 30));

        jCheckBox3.setBackground(new java.awt.Color(0, 102, 102));
        jCheckBox3.setForeground(new java.awt.Color(255, 255, 255));
        jCheckBox3.setText("SHOW PASSWORD");
        panel_password.add(jCheckBox3, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 150, -1, -1));

        btn_account.setText("CREATE ACCOUNT");
        panel_password.add(btn_account, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 343, 230, 30));

        jPanel1.add(panel_password, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 400, 710, 410));

        txt_email.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jPanel1.add(txt_email, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 250, 210, 40));

        txt_name.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jPanel1.add(txt_name, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 190, 300, 40));

        txt_department.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jPanel1.add(txt_department, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 250, 290, 40));

        txt_regnumber.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jPanel1.add(txt_regnumber, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 190, 180, 40));

        btn_upload.setText("UPLOAD A PROFILE PICTURE");
        jPanel1.add(btn_upload, new org.netbeans.lib.awtextra.AbsoluteConstraints(920, 360, 200, 30));

        combo_level.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        combo_level.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "100 LEVEL", "200 LEVEL", "300 LEVEL", "400 LEVEL" }));
        jPanel1.add(combo_level, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 320, 210, 40));

        combo_session.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        combo_session.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "2024/2025", "2023/2024", "2022/2023", "2021/2022", "2020/2021" }));
        jPanel1.add(combo_session, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 310, 290, 40));

        btn_next.setText("NEXT");
        btn_next.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_nextActionPerformed(evt);
            }
        });
        jPanel1.add(btn_next, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 370, 150, -1));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1150, 900));

        setBounds(0, 0, 1166, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void txt_passwordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_passwordActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_passwordActionPerformed

    private void btn_nextActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_nextActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btn_nextActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(() -> new NewStudent().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_account;
    private javax.swing.JButton btn_next;
    private javax.swing.JButton btn_upload;
    private javax.swing.JComboBox<String> combo_level;
    private javax.swing.JComboBox<String> combo_session;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JCheckBox jCheckBox3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel lbl_picture;
    private javax.swing.JPanel panel_password;
    private javax.swing.JPasswordField txt_confirmpassword;
    private javax.swing.JTextField txt_department;
    private javax.swing.JTextField txt_email;
    private javax.swing.JTextField txt_name;
    private javax.swing.JPasswordField txt_password;
    private javax.swing.JTextField txt_regnumber;
    // End of variables declaration//GEN-END:variables
}

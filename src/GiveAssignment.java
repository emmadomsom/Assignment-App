import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.sql.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.Paths;


public class GiveAssignment extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(GiveAssignment.class.getName());
    private List<String> lecturerCourses; // Courses allocated to the lecturer
    private List<File> selectedFiles; // Selected attachment files
    private String lecturerId;
    
    // Default constructor for backward compatibility
    public GiveAssignment() {
        this("LECTURER001"); // Default lecturer ID
    }

    
    public GiveAssignment(String lecturerId) {
        this.lecturerId = lecturerId;
        this.selectedFiles = new ArrayList<>();
        initComponents();
        loadLecturerCourses();
        setupDateSpinner();
        addFileChooserComponents(); // Add file chooser after initComponents
        setTitle("Give Assignment to Students");
    }
    
    // Load courses allocated to the specific lecturer
    private void loadLecturerCourses() {
        System.out.println("DEBUG: Loading courses for lecturer ID: " + lecturerId);
        lecturerCourses = getLecturerCoursesFromDatabase(lecturerId);
        System.out.println("DEBUG: Found " + lecturerCourses.size() + " courses");
        
        combo_courses.removeAllItems();
        for (String course : lecturerCourses) {
            combo_courses.addItem(course);
            System.out.println("DEBUG: Added course: " + course);
        }
    }

private List<String> getLecturerCoursesFromDatabase(String lecturerId) {
    List<String> courses = new ArrayList<>();
    
    String url = "jdbc:mysql://localhost:3306/assignment_app";
    String username = "root";
    String password = "Emmadom1234@";
    
    // Try both formats: full ID and numeric part
    String numericId = extractLecturerNumber(lecturerId);
    
    String query = "SELECT c.course_code, c.course_name, ta.semester " +
                      "FROM courses c " +
                      "INNER JOIN table_assign ta ON c.course_code = ta.course_code " +
                      "WHERE ta.lecturer_id = ? OR ta.lecturer_id = ? " +
                      "ORDER BY ta.semester, c.course_code";
    
    System.out.println("DEBUG: Searching for lecturer IDs: '" + lecturerId + "' or '" + numericId + "'");
    
    try (java.sql.Connection conn = java.sql.DriverManager.getConnection(url, username, password);
             java.sql.PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, lecturerId);      // Try full format: LECTURER001
            pstmt.setString(2, numericId);       // Try numeric format: 001
            
            try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String courseCode = rs.getString("course_code");
                    String courseName = rs.getString("course_name");
                    String semester = rs.getString("semester");
                    
                    courses.add(courseCode + " - " + courseName + " (" + 
                               capitalize(semester) + " Semester)");
                }
            }
        
        if (courses.isEmpty()) {
            logger.warning("No courses assigned to lecturer: " + lecturerId + " (also tried: " + numericId + ")");
            JOptionPane.showMessageDialog(this, 
                "No courses have been assigned to you. Please contact the administrator.", 
                "No Courses Available", 
                JOptionPane.WARNING_MESSAGE);
        }
        
    } catch (java.sql.SQLException e) {
        logger.log(Level.SEVERE, "Error fetching lecturer assigned courses from database", e);
        JOptionPane.showMessageDialog(this, 
            "Error loading assigned courses. Please try again later.", 
            "Database Error", 
            JOptionPane.ERROR_MESSAGE);
    }
    
    return courses;
}

// Helper method to extract numeric part
private String extractLecturerNumber(String fullLecturerId) {
    if (fullLecturerId != null && fullLecturerId.startsWith("LECTURER")) {
        return fullLecturerId.substring(8); // Remove "LECTURER" prefix
    }
    return fullLecturerId;
}


// Helper method to capitalize the first letter of semester
private String capitalize(String str) {
    if (str == null || str.isEmpty()) {
        return str;
    }
    return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
}
    
    // Setup the date/time spinner for deadline
    private void setupDateSpinner() {
        SpinnerDateModel dateModel = new SpinnerDateModel();
        spinner_deadline.setModel(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spinner_deadline, "dd/MM/yyyy HH:mm");
        spinner_deadline.setEditor(dateEditor);
        
        // Set minimum date to current time
        Date currentDate = new Date();
        dateModel.setValue(currentDate);
    }
    
    // Add file chooser components programmatically
        private void addFileChooserComponents() {
           // Create browse button
            btn_browse = new JButton("Browse Files");
            btn_browse.setBackground(new java.awt.Color(0, 102, 102));
            btn_browse.setFont(new java.awt.Font("Segoe UI", 0, 12));
            btn_browse.setForeground(new java.awt.Color(255, 255, 255));
            btn_browse.setToolTipText("Select files to attach to the assignment");
            btn_browse.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    btn_browseActionPerformed(evt);
                }
            });

        
         // Create label to show selected files
            lbl_selected_files = new JLabel("No files selected");
            lbl_selected_files.setFont(new java.awt.Font("Segoe UI", 0, 11));
            lbl_selected_files.setVerticalAlignment(SwingConstants.TOP);
            
            // Add components to panel
            jPanel2.add(btn_browse, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 385, 120, 30));
            jPanel2.add(lbl_selected_files, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 385, 380, 50));
        }
    
    private void btn_browseActionPerformed(java.awt.event.ActionEvent evt) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setMultiSelectionEnabled(true);
        
        // Set file filters
        FileNameExtensionFilter allFilter = new FileNameExtensionFilter(
            "All Supported Files", "pdf", "doc", "docx", "txt", "jpg", "jpeg", "png", "gif", "zip", "rar");
        FileNameExtensionFilter pdfFilter = new FileNameExtensionFilter("PDF Files", "pdf");
        FileNameExtensionFilter docFilter = new FileNameExtensionFilter("Word Documents", "doc", "docx");
        FileNameExtensionFilter imageFilter = new FileNameExtensionFilter("Image Files", "jpg", "jpeg", "png", "gif");
        FileNameExtensionFilter archiveFilter = new FileNameExtensionFilter("Archive Files", "zip", "rar");
        
        fileChooser.addChoosableFileFilter(allFilter);
        fileChooser.addChoosableFileFilter(pdfFilter);
        fileChooser.addChoosableFileFilter(docFilter);
        fileChooser.addChoosableFileFilter(imageFilter);
        fileChooser.addChoosableFileFilter(archiveFilter);
        fileChooser.setFileFilter(allFilter);
        
        int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File[] files = fileChooser.getSelectedFiles();
                selectedFiles.clear();
                
                StringBuilder fileNames = new StringBuilder("<html>");
                long totalSize = 0;
                
                for (File file : files) {
                    selectedFiles.add(file);
                    fileNames.append("• ").append(file.getName()).append("<br>");
                    totalSize += file.length();
                }
                
                // Check file size limit (e.g., 50MB total)
                long maxSize = 50 * 1024 * 1024; // 50MB
                if (totalSize > maxSize) {
                    JOptionPane.showMessageDialog(this, 
                        "Total file size exceeds 50MB limit. Please select smaller files.", 
                        "File Size Warning", 
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }
            
            fileNames.append("</html>");
                lbl_selected_files.setText(files.length + " file(s) selected: " + fileNames.toString());
            }
        }
    
    private boolean validateBasicFields() {
        if (combo_courses.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a course", "Validation Error", JOptionPane.WARNING_MESSAGE);
            combo_courses.requestFocus();
            return false;
        }
        
        if (txt_title.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter an assignment title", "Validation Error", JOptionPane.WARNING_MESSAGE);
                txt_title.requestFocus();
                return false;
            }
            
            return true;
        }
    
    private boolean validateAllFields() {
            if (!validateBasicFields()) return false;
            
            if (txt_description.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter assignment description", "Validation Error", JOptionPane.WARNING_MESSAGE);
                txt_description.requestFocus();
                return false;
            }
        
        if (txt_marks.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter marks allocation", "Validation Error", JOptionPane.WARNING_MESSAGE);
            txt_marks.requestFocus();
            return false;
        }
        
        try {
            int marks = Integer.parseInt(txt_marks.getText().trim());
            if (marks <= 0) {
                JOptionPane.showMessageDialog(this, "Marks must be a positive number", "Validation Error", JOptionPane.WARNING_MESSAGE);
                txt_marks.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for marks", "Validation Error", JOptionPane.WARNING_MESSAGE);
            txt_marks.requestFocus();
            return false;
        }
        
        // Validate deadline is in the future
            Date deadline = (Date) spinner_deadline.getValue();
            Date now = new Date();
            if (deadline.before(now)) {
                JOptionPane.showMessageDialog(this, "Deadline must be in the future", "Validation Error", JOptionPane.WARNING_MESSAGE);
                spinner_deadline.requestFocus();
                return false;
            }
            
            return true;
        }
    
    private AssignmentData createAssignmentData() {
            AssignmentData assignment = new AssignmentData();
            assignment.setCourse((String) combo_courses.getSelectedItem());
            assignment.setTitle(txt_title.getText().trim());
            assignment.setDescription(txt_description.getText().trim());
            assignment.setMarks(Integer.parseInt(txt_marks.getText().trim()));
            assignment.setDeadline((Date) spinner_deadline.getValue());
            assignment.setAllowResubmission(checkbox_allow.isSelected());
            assignment.setAttachments(selectedFiles);
            assignment.setLecturerId(lecturerId);
            assignment.setCreatedDate(new Date());
            // Set the submission mode based on combo_mode selection
            assignment.setSubmissionMode((String) combo_mode.getSelectedItem());
            return assignment;
        }
    
    private boolean saveAssignment(AssignmentData assignment) {
    String url = "jdbc:mysql://localhost:3306/assignment_app";
    String username = "root";
    String password = "Emmadom1234@";
    
    String insertQuery = "INSERT INTO assignments (course_code, lecturer_id, assignment_title, description, " +
            "total_marks, deadline, resubmission_allowed, submission_mode, allow_late_submission, status, created_date) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    try (Connection conn = DriverManager.getConnection(url, username, password);
         PreparedStatement pstmt = conn.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS)) {
        
        String courseSelection = assignment.getCourse();
        String courseCode = courseSelection.split(" - ")[0];
        String numericLecturerId = extractLecturerNumber(assignment.getLecturerId());
        
        pstmt.setString(1, courseCode);
        pstmt.setString(2, numericLecturerId);
        pstmt.setString(3, assignment.getTitle());
        pstmt.setString(4, assignment.getDescription());
        pstmt.setInt(5, assignment.getMarks());
        pstmt.setTimestamp(6, new Timestamp(assignment.getDeadline().getTime()));
        pstmt.setBoolean(7, assignment.isAllowResubmission());
        pstmt.setString(8, assignment.getSubmissionMode());
        pstmt.setBoolean(9, checkbox_latesubmission.isSelected()); // Add this line
        pstmt.setString(10, assignment.getStatus());
        pstmt.setTimestamp(11, new Timestamp(assignment.getCreatedDate().getTime()));
        
        int affectedRows = pstmt.executeUpdate();
        if (affectedRows > 0) {
            ResultSet generatedKeys = pstmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                int assignmentId = generatedKeys.getInt(1);
                
                if (!selectedFiles.isEmpty()) {
                    saveAttachments(assignmentId, selectedFiles);
                }
                
                logger.info("Assignment saved successfully with ID: " + assignmentId);
                return true;
            }
        }
        
    } catch (SQLException e) {
        logger.log(Level.SEVERE, "Error saving assignment to database", e);
        JOptionPane.showMessageDialog(this, 
            "Database error occurred while saving assignment: " + e.getMessage(), 
            "Database Error", 
            JOptionPane.ERROR_MESSAGE);
    }
    
    return false;
}
    private void saveAttachments(int assignmentId, List<File> attachments) {
            String url = "jdbc:mysql://localhost:3306/assignment_app";
            String username = "root";
            String password = "Emmadom1234@";
            
            String insertQuery = "INSERT INTO assignment_attachments (assignment_id, file_name, file_path, file_size) VALUES (?, ?, ?, ?)";
            
            try (Connection conn = DriverManager.getConnection(url, username, password);
                 PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                
                // Create attachments directory if it doesn't exist
                String attachmentsDir = "attachments/assignments/" + assignmentId + "/";
                File dir = new File(attachmentsDir);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                for (File file : attachments) {
                    try {
                        // Copy file to attachments directory
                        String newFilePath = attachmentsDir + file.getName();
                        Files.copy(file.toPath(), Paths.get(newFilePath), StandardCopyOption.REPLACE_EXISTING);
                        
                        // Save file info to database
                        pstmt.setInt(1, assignmentId);
                        pstmt.setString(2, file.getName());
                        pstmt.setString(3, newFilePath);
                        pstmt.setLong(4, file.length());
                        
                        pstmt.addBatch();
                        
                    } catch (Exception e) {
                        logger.log(Level.WARNING, "Failed to save attachment: " + file.getName(), e);
                    }
                }
                
                pstmt.executeBatch();
                logger.info("Attachments saved successfully for assignment ID: " + assignmentId);
                
            } catch (SQLException e) {
                logger.log(Level.WARNING, "Error saving attachments to database", e);
            }
        }
  
    private void clearForm() {
            if (combo_courses.getItemCount() > 0) {
                combo_courses.setSelectedIndex(0);
            }
            txt_title.setText("");
            txt_description.setText("");
            txt_marks.setText("");
            checkbox_allow.setSelected(false);
            combo_mode.setSelectedIndex(0); // Reset to PDF
            selectedFiles.clear();
            lbl_selected_files.setText("No files selected");
            setupDateSpinner(); // Reset deadline to current time
        }
    
 
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        combo_courses = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        txt_title = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txt_description = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        lbl_attachment = new javax.swing.JLabel();
        spinner_deadline = new javax.swing.JSpinner();
        jLabel6 = new javax.swing.JLabel();
        txt_marks = new javax.swing.JTextField();
        checkbox_allow = new javax.swing.JCheckBox();
        btn_cancel = new javax.swing.JButton();
        btn_draft = new javax.swing.JButton();
        btn_publish = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        combo_mode = new javax.swing.JComboBox<>();
        checkbox_latesubmission = new javax.swing.JCheckBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(0, 102, 102));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setBackground(new java.awt.Color(255, 255, 255));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 42)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("CREATE NEW ASSIGNMENT");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 20, 520, 40));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("MODE OF SUBMISSION :");
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 440, 160, 20));

        jPanel2.add(combo_courses, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 60, 180, 30));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("COURSE :");
        jPanel2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 34, 70, -1));
        jPanel2.add(txt_title, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 150, 500, 30));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("ASSIGNMENT TITLE :");
        jPanel2.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 120, 140, -1));
        jPanel2.add(txt_description, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 250, 520, 70));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setText("ASSIGNMENT DESCRIPTION :");
        jPanel2.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 210, 200, -1));

        lbl_attachment.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lbl_attachment.setText("ATTACHMENTS :");
        jPanel2.add(lbl_attachment, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 360, 120, -1));
        jPanel2.add(spinner_deadline, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 60, 160, 30));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel6.setText("DEADLINE :");
        jPanel2.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 30, 120, -1));

        txt_marks.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_marksActionPerformed(evt);
            }
        });
        jPanel2.add(txt_marks, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 370, 170, 30));

        checkbox_allow.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        checkbox_allow.setText("ALLOW RESUBMISSION");
        checkbox_allow.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                checkbox_allowActionPerformed(evt);
            }
        });
        jPanel2.add(checkbox_allow, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 470, 200, -1));

        btn_cancel.setBackground(new java.awt.Color(0, 102, 102));
        btn_cancel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_cancel.setForeground(new java.awt.Color(255, 255, 255));
        btn_cancel.setText("CANCEL");
        btn_cancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_cancelActionPerformed(evt);
            }
        });
        jPanel2.add(btn_cancel, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 550, 220, 40));

        btn_draft.setBackground(new java.awt.Color(0, 102, 102));
        btn_draft.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_draft.setForeground(new java.awt.Color(255, 255, 255));
        btn_draft.setText("SAVE AS DRAFT");
        btn_draft.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_draftActionPerformed(evt);
            }
        });
        jPanel2.add(btn_draft, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 550, 220, 40));

        btn_publish.setBackground(new java.awt.Color(0, 102, 102));
        btn_publish.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_publish.setForeground(new java.awt.Color(255, 255, 255));
        btn_publish.setText("PUBLISH");
        btn_publish.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_publishActionPerformed(evt);
            }
        });
        jPanel2.add(btn_publish, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 550, 220, 40));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setText("MARKS ALLOCATED :");
        jPanel2.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 340, 140, 20));

        combo_mode.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        combo_mode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "PDF", "DOCS" }));
        combo_mode.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                combo_modeActionPerformed(evt);
            }
        });
        jPanel2.add(combo_mode, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 470, 160, 30));

        checkbox_latesubmission.setText("ALLOW LATE SUBMISSION");
        checkbox_latesubmission.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                checkbox_latesubmissionActionPerformed(evt);
            }
        });
        jPanel2.add(checkbox_latesubmission, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 470, 190, -1));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 120, 960, 650));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1580, 900));

        setBounds(0, 0, 1601, 909);
    }// </editor-fold>//GEN-END:initComponents

    private void txt_marksActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_marksActionPerformed
        // Validate marks input
            try {
                String marksText = txt_marks.getText().trim();
                if (!marksText.isEmpty()) {
                    int marks = Integer.parseInt(marksText);
                    if (marks <= 0) {
                        JOptionPane.showMessageDialog(this, "Marks must be a positive number", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                        txt_marks.requestFocus();
                    }
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number for marks", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                txt_marks.requestFocus();
            }
    }//GEN-LAST:event_txt_marksActionPerformed

    private void checkbox_allowActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_checkbox_allowActionPerformed
        if (checkbox_allow.isSelected()) {
                int result = JOptionPane.showConfirmDialog(this, 
                    "Students will be able to cancel and resubmit their assignments before the deadline. Continue?",
                    "Allow Resubmission", 
                    JOptionPane.YES_NO_OPTION, 
                    JOptionPane.QUESTION_MESSAGE);
                
                if (result == JOptionPane.NO_OPTION) {
                    checkbox_allow.setSelected(false);
                }
            }
    }//GEN-LAST:event_checkbox_allowActionPerformed

    private void btn_draftActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_draftActionPerformed
        if (validateBasicFields()) {
            AssignmentData assignment = createAssignmentData();
            assignment.setStatus("DRAFT");
            
            if (saveAssignment(assignment)) {
                JOptionPane.showMessageDialog(this, 
                    "Assignment saved as draft successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Failed to save assignment. Please try again.", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btn_draftActionPerformed

    private void btn_publishActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_publishActionPerformed
        if (validateAllFields()) {
            AssignmentData assignment = createAssignmentData();
            assignment.setStatus("PUBLISHED");
            
            int result = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to publish this assignment?\nStudents will be able to view and submit immediately.", 
                "Confirm Publish", 
                JOptionPane.YES_NO_OPTION, 
                JOptionPane.QUESTION_MESSAGE);
            
            if (result == JOptionPane.YES_OPTION) {
                if (saveAssignment(assignment)) {
                    JOptionPane.showMessageDialog(this, 
                        "Assignment published successfully!\nStudents can now view and submit.", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Failed to publish assignment. Please try again.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }//GEN-LAST:event_btn_publishActionPerformed

    private void btn_cancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_cancelActionPerformed
        int result = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to cancel? All unsaved changes will be lost.", 
            "Confirm Cancel", 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            LecturerDashboard dashboard = new LecturerDashboard();
            dashboard.setVisible(true);
            this.dispose();
        }
    }//GEN-LAST:event_btn_cancelActionPerformed

    private void combo_modeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_combo_modeActionPerformed
        String selectedFormat = (String) combo_mode.getSelectedItem();
            String message;
            
            if ("PDF".equals(selectedFormat)) {
                message = "Students will only be able to submit PDF files for this assignment.";
            } else if ("DOCS".equals(selectedFormat)) {
                message = "Students will only be able to submit DOC and DOCX files for this assignment.";
            } else {
                message = "Students will be able to submit files in the selected format only.";
            }
            
            // Update tooltip
            combo_mode.setToolTipText(message);
            
            // Show information message when format changes
            if (evt.getSource() == combo_mode && combo_mode.hasFocus()) {
                JOptionPane.showMessageDialog(this, 
                    message + "\nThis restriction will be enforced when students attempt to submit their assignments.",
                    "Submission Format: " + selectedFormat, 
                    JOptionPane.INFORMATION_MESSAGE);
            }
    }//GEN-LAST:event_combo_modeActionPerformed

    private void checkbox_latesubmissionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_checkbox_latesubmissionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_checkbox_latesubmissionActionPerformed

    
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(() -> new GiveAssignment().setVisible(true));
    }
    
    private javax.swing.JButton btn_browse;
    private javax.swing.JLabel lbl_selected_files;

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_cancel;
    private javax.swing.JButton btn_draft;
    private javax.swing.JButton btn_publish;
    private javax.swing.JCheckBox checkbox_allow;
    private javax.swing.JCheckBox checkbox_latesubmission;
    private javax.swing.JComboBox<String> combo_courses;
    private javax.swing.JComboBox<String> combo_mode;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel lbl_attachment;
    private javax.swing.JSpinner spinner_deadline;
    private javax.swing.JTextField txt_description;
    private javax.swing.JTextField txt_marks;
    private javax.swing.JTextField txt_title;
    // End of variables declaration//GEN-END:variables
}

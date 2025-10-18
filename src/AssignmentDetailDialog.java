import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.sql.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;
import java.util.logging.Level;

public class AssignmentDetailDialog extends JDialog {
    
    private static final Logger logger = Logger.getLogger(AssignmentDetailDialog.class.getName());
    private static final String DB_URL = "jdbc:mysql://localhost:3306/assignment_app";
    private static final String USER = "root";
    private static final String PASS = "Emmadom1234@";
    
    private int assignmentId;
    private String studentId;
    private String submissionMode;
    private boolean resubmissionAllowed;
    private String currentSubmissionStatus;
    private Timestamp deadline;
    private File selectedFile;
    
    // UI Components
    private JLabel lblCourseCode, lblTitle, lblDescription, lblDeadline, lblMarks, lblMode, lblStatus;
    private JTextArea txtDescription;
    private JButton btnChooseFile, btnSubmit, btnClose, btnDownloadSubmission;
    private JLabel lblSelectedFile;
    private JScrollPane scrollDescription;
    private JLabel lblMarksObtained, lblRemarksLabel;
    private JTextArea txtRemarks;
    private JScrollPane scrollRemarks;
    private JPanel remarksPanel;
    
    public AssignmentDetailDialog(Frame parent, int assignmentId, String studentId) {
        super(parent, "Assignment Details", true);
        this.assignmentId = assignmentId;
        this.studentId = studentId;
        
        initializeComponents();
        loadAssignmentDetails();
        
        setSize(700, 750);
        setLocationRelativeTo(parent);
        setResizable(false);
        setTitle("View Assignment Details");
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout(10, 10));
        
        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);
        
        // Title panel
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(0, 102, 102));
        JLabel titleLabel = new JLabel("Assignment Details");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // Course Code
        mainPanel.add(createInfoPanel("Course Code:", lblCourseCode = new JLabel()));
        mainPanel.add(Box.createVerticalStrut(10));
        
        // Assignment Title
        mainPanel.add(createInfoPanel("Assignment Title:", lblTitle = new JLabel()));
        mainPanel.add(Box.createVerticalStrut(10));
        
        // Description
        JPanel descPanel = new JPanel(new BorderLayout(5, 5));
        descPanel.setBackground(Color.WHITE);
        descPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        descPanel.add(descLabel, BorderLayout.NORTH);
        
        txtDescription = new JTextArea(5, 40);
        txtDescription.setEditable(false);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtDescription.setBackground(new Color(245, 245, 245));
        scrollDescription = new JScrollPane(txtDescription);
        descPanel.add(scrollDescription, BorderLayout.CENTER);
        mainPanel.add(descPanel);
        mainPanel.add(Box.createVerticalStrut(10));
        
        // Deadline
        mainPanel.add(createInfoPanel("Deadline:", lblDeadline = new JLabel()));
        mainPanel.add(Box.createVerticalStrut(10));
        
        // Total Marks
        mainPanel.add(createInfoPanel("Total Marks:", lblMarks = new JLabel()));
        mainPanel.add(Box.createVerticalStrut(10));
        
        // Submission Mode
        mainPanel.add(createInfoPanel("Submission Mode:", lblMode = new JLabel()));
        mainPanel.add(Box.createVerticalStrut(10));
        
        // Current Status
        mainPanel.add(createInfoPanel("Current Status:", lblStatus = new JLabel()));
        mainPanel.add(Box.createVerticalStrut(10));

        // Marks Obtained
        mainPanel.add(createInfoPanel("Marks Obtained:", lblMarksObtained = new JLabel("-")));
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Lecturer Remarks section
        remarksPanel = new JPanel(new BorderLayout(5, 5));
        remarksPanel.setBackground(Color.WHITE);
        remarksPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        remarksPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0, 102, 102), 2),
            "Lecturer's Feedback",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14),
            new Color(0, 102, 102)
        ));

        txtRemarks = new JTextArea(4, 40);
        txtRemarks.setEditable(false);
        txtRemarks.setLineWrap(true);
        txtRemarks.setWrapStyleWord(true);
        txtRemarks.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtRemarks.setBackground(new Color(255, 255, 240));
        txtRemarks.setText("No feedback available yet.");
        scrollRemarks = new JScrollPane(txtRemarks);
        remarksPanel.add(scrollRemarks, BorderLayout.CENTER);
        remarksPanel.setVisible(false);
        mainPanel.add(remarksPanel);
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Submission section
        JPanel submissionPanel = new JPanel();
        submissionPanel.setLayout(new BoxLayout(submissionPanel, BoxLayout.Y_AXIS));
        submissionPanel.setBackground(new Color(240, 248, 255));
        submissionPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0, 102, 102), 2),
            "Submit Assignment",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14),
            new Color(0, 102, 102)
        ));
        submissionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel filePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filePanel.setBackground(new Color(240, 248, 255));
        
        btnChooseFile = new JButton("Choose File");
        btnChooseFile.setBackground(new Color(0, 102, 102));
        btnChooseFile.setForeground(Color.WHITE);
        btnChooseFile.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnChooseFile.addActionListener(e -> chooseFile());
        
        lblSelectedFile = new JLabel("No file selected");
        lblSelectedFile.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        
        filePanel.add(btnChooseFile);
        filePanel.add(lblSelectedFile);
        submissionPanel.add(filePanel);
        
        mainPanel.add(submissionPanel);
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        btnSubmit = new JButton("Submit Assignment");
        btnSubmit.setBackground(new Color(0, 153, 0));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSubmit.setPreferredSize(new Dimension(180, 35));
        btnSubmit.addActionListener(e -> submitAssignment());
        
        btnDownloadSubmission = new JButton("Download Submission");
        btnDownloadSubmission.setBackground(new Color(0, 102, 153));
        btnDownloadSubmission.setForeground(Color.WHITE);
        btnDownloadSubmission.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnDownloadSubmission.setPreferredSize(new Dimension(200, 35));
        btnDownloadSubmission.addActionListener(e -> downloadSubmission());
        btnDownloadSubmission.setEnabled(false);
        
        btnClose = new JButton("Close");
        btnClose.setBackground(new Color(153, 0, 0));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnClose.setPreferredSize(new Dimension(120, 35));
        btnClose.addActionListener(e -> dispose());
        
        buttonPanel.add(btnSubmit);
        buttonPanel.add(btnDownloadSubmission);
        buttonPanel.add(btnClose);
        mainPanel.add(buttonPanel);
        
        add(new JScrollPane(mainPanel), BorderLayout.CENTER);
    }
    
    private JPanel createInfoPanel(String label, JLabel valueLabel) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panel.setBackground(Color.WHITE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblName = new JLabel(label);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblName.setPreferredSize(new Dimension(150, 25));
        
        valueLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        panel.add(lblName);
        panel.add(valueLabel);
        
        return panel;
    }
    
    private void loadAssignmentDetails() {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            String query = """
                SELECT 
                    a.course_code,
                    a.assignment_title,
                    a.description,
                    a.deadline,
                    a.total_marks,
                    a.submission_mode,
                    a.resubmission_allowed,
                    a.allow_late_submission,
                    a.marks_published,
                    COALESCE(s.submission_status, 'Not Submitted') as status,
                    s.marks_obtained,
                    s.remarks
                FROM assignments a
                LEFT JOIN assignment_submissions s ON a.assignment_id = s.assignment_id 
                    AND s.student_id = (SELECT student_id FROM students WHERE reg_no = ?)
                WHERE a.assignment_id = ?
            """;
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, studentId);
            pstmt.setInt(2, assignmentId);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                lblCourseCode.setText(rs.getString("course_code"));
                lblTitle.setText(rs.getString("assignment_title"));
                txtDescription.setText(rs.getString("description"));
                
                deadline = rs.getTimestamp("deadline");
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                lblDeadline.setText(deadline.toLocalDateTime().format(formatter));
                
                lblMarks.setText(rs.getInt("total_marks") + " marks");
                
                submissionMode = rs.getString("submission_mode");
                lblMode.setText(submissionMode.toUpperCase());
                
                resubmissionAllowed = rs.getBoolean("resubmission_allowed");
                boolean allowLateSubmission = rs.getBoolean("allow_late_submission");
                boolean marksPublished = rs.getBoolean("marks_published");
                currentSubmissionStatus = rs.getString("status");
                lblStatus.setText(currentSubmissionStatus);
                
                if ("Submitted".equals(currentSubmissionStatus)) {
                    lblStatus.setForeground(new Color(0, 153, 0));
                    btnDownloadSubmission.setEnabled(true);
                } else if ("Late Submission".equals(currentSubmissionStatus)) {
                    lblStatus.setForeground(new Color(255, 140, 0));
                    btnDownloadSubmission.setEnabled(true);
                } else {
                    lblStatus.setForeground(Color.RED);
                }
                
                // Display marks if published
                if (marksPublished) {
                    Integer marksObtained = rs.getObject("marks_obtained", Integer.class);
                    if (marksObtained != null) {
                        int totalMarks = rs.getInt("total_marks");
                        lblMarksObtained.setText(marksObtained + " / " + totalMarks);
                        
                        double percentage = (marksObtained * 100.0) / totalMarks;
                        if (percentage >= 70) {
                            lblMarksObtained.setForeground(new Color(0, 153, 0));
                        } else if (percentage >= 50) {
                            lblMarksObtained.setForeground(new Color(255, 140, 0));
                        } else {
                            lblMarksObtained.setForeground(Color.RED);
                        }
                        lblMarksObtained.setFont(new Font("Segoe UI", Font.BOLD, 16));
                    } else {
                        lblMarksObtained.setText("Not graded yet");
                        lblMarksObtained.setForeground(Color.GRAY);
                    }
                    
                    // Display remarks if available
                    String remarks = rs.getString("remarks");
                    if (remarks != null && !remarks.trim().isEmpty()) {
                        txtRemarks.setText(remarks);
                        txtRemarks.setForeground(Color.BLACK);
                        remarksPanel.setVisible(true);
                    } else {
                        txtRemarks.setText("No feedback provided by the lecturer.");
                        txtRemarks.setForeground(Color.GRAY);
                        remarksPanel.setVisible(true);
                    }
                } else {
                    lblMarksObtained.setText("Marks not published yet");
                    lblMarksObtained.setForeground(Color.GRAY);
                    remarksPanel.setVisible(false);
                }
                
                // Check if submission should be allowed
                checkSubmissionEligibility(deadline.toLocalDateTime(), allowLateSubmission);
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading assignment details", e);
            JOptionPane.showMessageDialog(this,
                "Error loading assignment details: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void refreshMarksAndRemarks() {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            String query = """
                SELECT 
                    a.marks_published,
                    a.total_marks,
                    s.marks_obtained,
                    s.remarks,
                    s.submission_status
                FROM assignments a
                LEFT JOIN assignment_submissions s ON a.assignment_id = s.assignment_id 
                    AND s.student_id = (SELECT student_id FROM students WHERE reg_no = ?)
                WHERE a.assignment_id = ?
            """;
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, studentId);
            pstmt.setInt(2, assignmentId);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                boolean marksPublished = rs.getBoolean("marks_published");
                currentSubmissionStatus = rs.getString("submission_status");
                
                // Update status
                lblStatus.setText(currentSubmissionStatus != null ? currentSubmissionStatus : "Not Submitted");
                
                if ("Submitted".equals(currentSubmissionStatus)) {
                    lblStatus.setForeground(new Color(0, 153, 0));
                    btnDownloadSubmission.setEnabled(true);
                } else if ("Late Submission".equals(currentSubmissionStatus)) {
                    lblStatus.setForeground(new Color(255, 140, 0));
                    btnDownloadSubmission.setEnabled(true);
                }
                
                // Update marks if published
                if (marksPublished) {
                    Integer marksObtained = rs.getObject("marks_obtained", Integer.class);
                    if (marksObtained != null) {
                        int totalMarks = rs.getInt("total_marks");
                        lblMarksObtained.setText(marksObtained + " / " + totalMarks);
                        
                        double percentage = (marksObtained * 100.0) / totalMarks;
                        if (percentage >= 70) {
                            lblMarksObtained.setForeground(new Color(0, 153, 0));
                        } else if (percentage >= 50) {
                            lblMarksObtained.setForeground(new Color(255, 140, 0));
                        } else {
                            lblMarksObtained.setForeground(Color.RED);
                        }
                        lblMarksObtained.setFont(new Font("Segoe UI", Font.BOLD, 16));
                    }
                    
                    // Update remarks
                    String remarks = rs.getString("remarks");
                    if (remarks != null && !remarks.trim().isEmpty()) {
                        txtRemarks.setText(remarks);
                        txtRemarks.setForeground(Color.BLACK);
                        remarksPanel.setVisible(true);
                    } else {
                        txtRemarks.setText("No feedback provided by the lecturer.");
                        txtRemarks.setForeground(Color.GRAY);
                        remarksPanel.setVisible(true);
                    }
                }
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error refreshing marks and remarks", e);
        }
    }
    
    private void checkSubmissionEligibility(LocalDateTime deadline, boolean allowLateSubmission) {
        LocalDateTime now = LocalDateTime.now();
        boolean isPastDeadline = now.isAfter(deadline);
        boolean hasSubmitted = !"Not Submitted".equals(currentSubmissionStatus);
        
        if (hasSubmitted && !resubmissionAllowed) {
            btnSubmit.setEnabled(false);
            btnChooseFile.setEnabled(false);
            lblSelectedFile.setText("Resubmission not allowed");
            lblSelectedFile.setForeground(Color.RED);
        } else if (isPastDeadline && !allowLateSubmission) {
            btnSubmit.setEnabled(false);
            btnChooseFile.setEnabled(false);
            lblSelectedFile.setText("Deadline has passed - Submission closed");
            lblSelectedFile.setForeground(Color.RED);
        } else if (isPastDeadline && allowLateSubmission) {
            lblSelectedFile.setText("Note: Deadline has passed - Late submission allowed");
            lblSelectedFile.setForeground(new Color(255, 140, 0));
        }
    }
    
    private void chooseFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        
        // Set file filter based on submission mode
        FileNameExtensionFilter filter;
        switch (submissionMode.toLowerCase()) {
            case "pdf":
                filter = new FileNameExtensionFilter("PDF Documents (*.pdf)", "pdf");
                break;
            case "word":
            case "doc":
                filter = new FileNameExtensionFilter("Word Documents (*.doc, *.docx)", "doc", "docx");
                break;
            default:
                filter = new FileNameExtensionFilter("All Documents", "pdf", "doc", "docx");
        }
        
        fileChooser.setFileFilter(filter);
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            
            // Validate file
            if (validateFile(file)) {
                selectedFile = file;
                lblSelectedFile.setText(file.getName() + " (" + formatFileSize(file.length()) + ")");
                lblSelectedFile.setForeground(new Color(0, 102, 102));
            }
        }
    }
    
    private boolean validateFile(File file) {
        // Check file extension
        String fileName = file.getName().toLowerCase();
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1);
        
        switch (submissionMode.toLowerCase()) {
            case "pdf":
                if (!extension.equals("pdf")) {
                    JOptionPane.showMessageDialog(this,
                        "Invalid file type. Only PDF files are allowed for this assignment.",
                        "Invalid File Type",
                        JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                break;
            case "word":
            case "doc":
                if (!extension.equals("doc") && !extension.equals("docx")) {
                    JOptionPane.showMessageDialog(this,
                        "Invalid file type. Only Word documents (.doc, .docx) are allowed for this assignment.",
                        "Invalid File Type",
                        JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                break;
        }
        
        // Check maximum file size (5MB)
        long maxSize = 5 * 1024 * 1024;
        if (file.length() > maxSize) {
            JOptionPane.showMessageDialog(this,
                "File size must not exceed 5MB. Your file is " + formatFileSize(file.length()) + ".",
                "File Too Large",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
    }
    
    private void submitAssignment() {
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a file to submit.",
                "No File Selected",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            // Get student_id from reg_no
            String getStudentIdQuery = "SELECT student_id FROM students WHERE reg_no = ?";
            PreparedStatement getStudentIdStmt = conn.prepareStatement(getStudentIdQuery);
            getStudentIdStmt.setString(1, studentId);
            ResultSet studentRs = getStudentIdStmt.executeQuery();
            
            int actualStudentId = -1;
            if (studentRs.next()) {
                actualStudentId = studentRs.getInt("student_id");
            } else {
                JOptionPane.showMessageDialog(this,
                    "Student record not found.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Check deadline and late submission settings
            String deadlineQuery = "SELECT deadline, allow_late_submission FROM assignments WHERE assignment_id = ?";
            PreparedStatement deadlinePstmt = conn.prepareStatement(deadlineQuery);
            deadlinePstmt.setInt(1, assignmentId);
            ResultSet deadlineRs = deadlinePstmt.executeQuery();
            
            boolean isLateSubmission = false;
            boolean allowLateSubmission = false;
            
            if (deadlineRs.next()) {
                Timestamp deadlineTs = deadlineRs.getTimestamp("deadline");
                allowLateSubmission = deadlineRs.getBoolean("allow_late_submission");
                isLateSubmission = System.currentTimeMillis() > deadlineTs.getTime();
                
                if (isLateSubmission && !allowLateSubmission) {
                    JOptionPane.showMessageDialog(this,
                        "Cannot submit assignment. The deadline has passed and late submissions are not allowed.",
                        "Deadline Exceeded",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            // Check if student already has a submission
            String checkQuery = "SELECT submission_id, submission_status FROM assignment_submissions WHERE assignment_id = ? AND student_id = ?";
            PreparedStatement checkPstmt = conn.prepareStatement(checkQuery);
            checkPstmt.setInt(1, assignmentId);
            checkPstmt.setInt(2, actualStudentId);
            ResultSet checkRs = checkPstmt.executeQuery();
            
            boolean hasExistingSubmission = checkRs.next();
            int existingSubmissionId = hasExistingSubmission ? checkRs.getInt("submission_id") : -1;
            String existingStatus = hasExistingSubmission ? checkRs.getString("submission_status") : null;
            
            // Check resubmission eligibility
            if (hasExistingSubmission) {
                if (isLateSubmission && !resubmissionAllowed) {
                    JOptionPane.showMessageDialog(this,
                        "You have already submitted this assignment. Resubmission after the deadline is not allowed.",
                        "Resubmission Not Allowed",
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                int confirm = JOptionPane.showConfirmDialog(this,
                    "You have already submitted this assignment.\nDo you want to resubmit with the new file?\n\n" +
                    "Current status: " + existingStatus,
                    "Confirm Resubmission",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            
            // Create submissions directory
            String submissionsDir = "submissions/" + assignmentId + "/" + studentId + "/";
            File dir = new File(submissionsDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // Copy file to submissions directory
            String newFilePath = submissionsDir + selectedFile.getName();
            Files.copy(selectedFile.toPath(), Paths.get(newFilePath), StandardCopyOption.REPLACE_EXISTING);
            
            String submissionStatus = isLateSubmission ? "Late Submission" : "Submitted";
            
            if (hasExistingSubmission) {
                // Update existing submission
                String updateQuery = """
                    UPDATE assignment_submissions 
                    SET file_path = ?, 
                        file_name = ?, 
                        submission_date = ?, 
                        submission_status = ?, 
                        file_size = ?
                    WHERE submission_id = ?
                """;
                
                PreparedStatement updatePstmt = conn.prepareStatement(updateQuery);
                updatePstmt.setString(1, newFilePath);
                updatePstmt.setString(2, selectedFile.getName());
                updatePstmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
                updatePstmt.setString(4, submissionStatus);
                updatePstmt.setLong(5, selectedFile.length());
                updatePstmt.setInt(6, existingSubmissionId);
                
                updatePstmt.executeUpdate();
                
                JOptionPane.showMessageDialog(this,
                    "Assignment resubmitted successfully!" + 
                    (isLateSubmission ? "\n\nNote: This is a late submission." : ""),
                    "Resubmission Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                // Insert new submission
                String insertQuery = """
                    INSERT INTO assignment_submissions 
                    (assignment_id, student_id, submission_date, submission_status, file_path, file_name, file_size) 
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
                
                PreparedStatement insertPstmt = conn.prepareStatement(insertQuery);
                insertPstmt.setInt(1, assignmentId);
                insertPstmt.setInt(2, actualStudentId);
                insertPstmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
                insertPstmt.setString(4, submissionStatus);
                insertPstmt.setString(5, newFilePath);
                insertPstmt.setString(6, selectedFile.getName());
                insertPstmt.setLong(7, selectedFile.length());
                
                insertPstmt.executeUpdate();
                
                JOptionPane.showMessageDialog(this,
                    "Assignment submitted successfully!" + 
                    (isLateSubmission ? "\n\nNote: This is a late submission." : ""),
                    "Submission Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
            refreshMarksAndRemarks();
            dispose();
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error submitting assignment", e);
            JOptionPane.showMessageDialog(this,
                "Error submitting assignment: " + e.getMessage(),
                "Submission Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void downloadSubmission() {
    try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
        String query = """
            SELECT file_path, file_name 
            FROM assignment_submissions 
            WHERE assignment_id = ? 
            AND student_id = (SELECT student_id FROM students WHERE reg_no = ?)
            """;
        PreparedStatement pstmt = conn.prepareStatement(query);
        pstmt.setInt(1, assignmentId);
        pstmt.setString(2, studentId); // This is reg_no
        
        ResultSet rs = pstmt.executeQuery();
        
        if (rs.next()) {
            String filePath = rs.getString("file_path");
            String fileName = rs.getString("file_name");
            
            if (filePath != null && !filePath.isEmpty()) {
                File file = new File(filePath);
                
                if (file.exists()) {
                    JFileChooser fileChooser = new JFileChooser();
                    fileChooser.setSelectedFile(new File(fileName));
                    
                    int result = fileChooser.showSaveDialog(this);
                    if (result == JFileChooser.APPROVE_OPTION) {
                        File saveLocation = fileChooser.getSelectedFile();
                        Files.copy(file.toPath(), saveLocation.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        JOptionPane.showMessageDialog(this,
                            "File downloaded successfully!",
                            "Download Complete",
                            JOptionPane.INFORMATION_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Submission file not found on server.",
                        "File Not Found",
                        JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "No file was uploaded with this submission.",
                    "No File",
                    JOptionPane.WARNING_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                "No submission found.",
                "Not Found",
                JOptionPane.WARNING_MESSAGE);
        }
        
    } catch (Exception e) {
        logger.log(Level.SEVERE, "Error downloading submission", e);
        JOptionPane.showMessageDialog(this,
            "Error downloading submission: " + e.getMessage(),
            "Download Error",
            JOptionPane.ERROR_MESSAGE);
    }
}
}
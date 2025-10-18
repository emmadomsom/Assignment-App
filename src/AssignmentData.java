import java.io.File;
import java.util.Date;
import java.util.List;

public class AssignmentData {
    private String course;
    private String title;
    private String description;
    private int marks;
    private Date deadline;
    private boolean allowResubmission;
    private List<File> attachments;
    private String lecturerId;
    private Date createdDate;
    private String status;
    private String submissionMode; // New field for submission mode (PDF/DOCS)
    
    // Default constructor
    public AssignmentData() {
    }
    
    // Getters and Setters
    public String getCourse() {
        return course;
    }
    
    public void setCourse(String course) {
        this.course = course;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getMarks() {
        return marks;
    }
    
    public void setMarks(int marks) {
        this.marks = marks;
    }
    
    public Date getDeadline() {
        return deadline;
    }
    
    public void setDeadline(Date deadline) {
        this.deadline = deadline;
    }
    
    public boolean isAllowResubmission() {
        return allowResubmission;
    }
    
    public void setAllowResubmission(boolean allowResubmission) {
        this.allowResubmission = allowResubmission;
    }
    
    public List<File> getAttachments() {
        return attachments;
    }
    
    public void setAttachments(List<File> attachments) {
        this.attachments = attachments;
    }
    
    public String getLecturerId() {
        return lecturerId;
    }
    
    public void setLecturerId(String lecturerId) {
        this.lecturerId = lecturerId;
    }
    
    public Date getCreatedDate() {
        return createdDate;
    }
    
    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    // NEW METHODS FOR SUBMISSION MODE
    public String getSubmissionMode() {
        return submissionMode;
    }
    
    public void setSubmissionMode(String submissionMode) {
        this.submissionMode = submissionMode;
    }
    
    @Override
    public String toString() {
        return "AssignmentData{" +
                "course='" + course + '\'' +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", marks=" + marks +
                ", deadline=" + deadline +
                ", allowResubmission=" + allowResubmission +
                ", lecturerId='" + lecturerId + '\'' +
                ", status='" + status + '\'' +
                ", submissionMode='" + submissionMode + '\'' +
                ", attachments=" + (attachments != null ? attachments.size() + " files" : "no attachments") +
                ", createdDate=" + createdDate +
                '}';
    }
}
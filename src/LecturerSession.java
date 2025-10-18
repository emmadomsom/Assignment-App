public class LecturerSession {
    private static LecturerSession instance;
    private String lecturerId;
    private String fullName;
    private String email;
    
    private LecturerSession() {}
    
    public static LecturerSession getInstance() {
        if (instance == null) {
            instance = new LecturerSession();
        }
        return instance;
    }
    
    public void setLecturerData(String lecturerId, String fullName, String email) {
        this.lecturerId = lecturerId;
        this.fullName = fullName;
        this.email = email;
    }
    
    public String getLecturerId() {
        return lecturerId;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void clearSession() {
        lecturerId = null;
        fullName = null;
        email = null;
    }
}
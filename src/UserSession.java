public class UserSession {
    // UserSession class to manage user data including level
    private static UserSession instance;
    private String registrationNumber;
    private String fullName;
    private String level;
    
    private UserSession() {}
    
    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }
    
    // Updated method to include only reg_no, full_name, and level
    public void setUserData(String registrationNumber, String fullName, String level) {
        this.registrationNumber = registrationNumber;
        this.fullName = fullName;
        this.level = level;
    }
    
    public String getRegNo() {
        return registrationNumber;
    }
    
    public String getRegistrationNumber() {
        return registrationNumber;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public String getLevel() {
        return level;
    }
    
    public void clearSession() {
        registrationNumber = null;
        fullName = null;
        level = null;
    }
}
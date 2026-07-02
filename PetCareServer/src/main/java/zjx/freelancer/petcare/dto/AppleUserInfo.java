package zjx.freelancer.petcare.dto;

/**
 * 苹果用户信息DTO
 */
public class AppleUserInfo {
    
    private String appleUserId;
    private String email;
    private boolean emailVerified;
    private String fullName;
    private String firstName;
    private String lastName;
    
    public String getAppleUserId() {
        return appleUserId;
    }
    
    public void setAppleUserId(String appleUserId) {
        this.appleUserId = appleUserId;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public boolean isEmailVerified() {
        return emailVerified;
    }
    
    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
}

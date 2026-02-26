package ceb.model;

public class Member {
    private String memberId;   
    private String email;      
    private byte[] password;   
    private String role;       

    public Member() {}

    // Constructor tiện lợi
    public Member(String memberId, String email, byte[] password, String role) {
        this.memberId = memberId;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // Getter & Setter
    public String getMemberId() {
        return memberId;
    }
    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public byte[] getPassword() {
        return password;
    }
    public void setPassword(byte[] password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }
    public void setRole(String role) {
        this.role = role;
    }

    // Thêm tiện ích: kiểm tra role
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }

    public boolean isUser() {
        return "USER".equalsIgnoreCase(this.role);
    }
}

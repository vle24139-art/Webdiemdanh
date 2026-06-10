package model;

public class User {
    private String id;          
    private String email;
    private String password;    // THÊM MỚI: Mật khẩu đăng nhập
    private String fullname;
    private String role;        // "Sinh Viên" hoặc "Giảng Viên"
    private String personid;    // Mã đăng nhập (Mã SV/GV)
    private String classid;     
    private String faculty;     
    private String phoneNumber; 

    public User() {}

    public User(String id, String email, String password, String fullname, String role, 
                String personid, String classid, String faculty, String phoneNumber) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.fullname = fullname;
        this.role = role;
        this.personid = personid;
        this.classid = classid;
        this.faculty = faculty;
        this.phoneNumber = phoneNumber;
    }

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullname() { return fullname; }
    public void setFullname(String fullname) { this.fullname = fullname; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getPersonid() { return personid; }
    public void setPersonid(String personid) { this.personid = personid; }

    public String getClassid() { return classid; }
    public void setClassid(String classid) { this.classid = classid; }

    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
}
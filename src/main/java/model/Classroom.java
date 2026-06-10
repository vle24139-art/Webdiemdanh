package model;

public class Classroom {
    private String id;            // Document ID của Firestore
    private String courseClassId; // Mã lớp học phần (VD: D21CNTT01-JAVA)
    private String courseName;    // Tên môn học
    private String teacherId;     // Mã giảng viên phụ trách (personid)
    private String teacherName;   // Tên giảng viên (Lưu thêm để đỡ phải query lại bảng teacher)
    private String status;        // "Đang hoạt động" hoặc "Đã kết thúc"
    private int totalSessions;
    public Classroom() {}

    public Classroom(String id, String courseClassId, String courseName, String teacherId, String teacherName, String status) {
        this.id = id;
        this.courseClassId = courseClassId;
        this.courseName = courseName;
        this.teacherId = teacherId;
        this.teacherName = teacherName;
        this.status = status;
    }

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCourseClassId() { return courseClassId; }
    public void setCourseClassId(String courseClassId) { this.courseClassId = courseClassId; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }
    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getTotalSessions() {
        return totalSessions;
    }

    public void setTotalSessions(int totalSessions) {
        this.totalSessions = totalSessions;
    }
}
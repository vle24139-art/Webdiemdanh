package model;

import com.google.cloud.Timestamp;
import java.util.Date;

public class AttendanceLog {
    private String id;
    private String sessionId;
    private String studentId;
    private String studentName;
    private String classId;
    private Timestamp checkInTime;
    private String status;

    public AttendanceLog() {}

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }
    public Timestamp getCheckInTime() { return checkInTime; }
    public void setCheckInTime(Timestamp checkInTime) { this.checkInTime = checkInTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    // Helper để hiển thị giờ đẹp trên JSP
    public Date getCheckInDate() {
        return checkInTime != null ? checkInTime.toDate() : null;
    }
}
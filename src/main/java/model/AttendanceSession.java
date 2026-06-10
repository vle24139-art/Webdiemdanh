package model;

import com.google.cloud.Timestamp;

public class AttendanceSession {
    private String id;            // Document ID
    private String courseClassId; // Mã lớp học phần (VD: THLTW_DH17_01)
    private String sessionName;   // Tên buổi (VD: Buổi 1)
    private Timestamp date;       // Ngày diễn ra
    private Timestamp startTime;  // Giờ bắt đầu
    private Timestamp endTime;    // Giờ kết thúc
    private String qrCodeValue;   // Giá trị mã QR (Token bí mật)
    private String status;        // OPEN / CLOSED
    private Integer sessionIndex;
    public AttendanceSession() {}

    // Constructor, Getters, Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCourseClassId() { return courseClassId; }
    public void setCourseClassId(String courseClassId) { this.courseClassId = courseClassId; }
    public String getSessionName() { return sessionName; }
    public void setSessionName(String sessionName) { this.sessionName = sessionName; }
    public Timestamp getDate() { return date; }
    public void setDate(Timestamp date) { this.date = date; }
    public Timestamp getStartTime() { return startTime; }
    public void setStartTime(Timestamp startTime) { this.startTime = startTime; }
    public Timestamp getEndTime() { return endTime; }
    public void setEndTime(Timestamp endTime) { this.endTime = endTime; }
    public String getQrCodeValue() { return qrCodeValue; }
    public void setQrCodeValue(String qrCodeValue) { this.qrCodeValue = qrCodeValue; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getSessionIndex() {
        return sessionIndex;
    }
    public void setSessionIndex(Integer sessionIndex) {
        this.sessionIndex = sessionIndex;
    }
}
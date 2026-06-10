package service;

import java.util.List;

public class ClassAttendanceReport {
    private final String courseClassId;
    private final String courseName;
    private final int totalSessions;
    private final int conductedSessions;
    private final List<AttendanceReportRow> rows;
    private final int eligibleCount;
    private final int bannedCount;

    public ClassAttendanceReport(String courseClassId, String courseName, int totalSessions, int conductedSessions,
                                 List<AttendanceReportRow> rows, int eligibleCount, int bannedCount) {
        this.courseClassId = courseClassId;
        this.courseName = courseName;
        this.totalSessions = totalSessions;
        this.conductedSessions = conductedSessions;
        this.rows = rows;
        this.eligibleCount = eligibleCount;
        this.bannedCount = bannedCount;
    }

    public String getCourseClassId() {
        return courseClassId;
    }

    public String getCourseName() {
        return courseName;
    }

    public int getTotalSessions() {
        return totalSessions;
    }

    public int getConductedSessions() {
        return conductedSessions;
    }

    public List<AttendanceReportRow> getRows() {
        return rows;
    }

    public int getEligibleCount() {
        return eligibleCount;
    }

    public int getBannedCount() {
        return bannedCount;
    }
}

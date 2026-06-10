package service;

public class StudentAbsenceReportRow {
    private final String courseClassId;
    private final String courseName;
    private final int totalSessions;
    private final int conductedSessions;
    private final int presentCount;
    private final int absentCount;
    private final double absentRate;

    public StudentAbsenceReportRow(String courseClassId, String courseName, int totalSessions, int conductedSessions,
                                   int presentCount, int absentCount, double absentRate) {
        this.courseClassId = courseClassId;
        this.courseName = courseName;
        this.totalSessions = totalSessions;
        this.conductedSessions = conductedSessions;
        this.presentCount = presentCount;
        this.absentCount = absentCount;
        this.absentRate = absentRate;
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

    public int getPresentCount() {
        return presentCount;
    }

    public int getAbsentCount() {
        return absentCount;
    }

    public double getAbsentRate() {
        return absentRate;
    }

    public boolean hasAbsenceWarning() {
        return absentCount > 0;
    }

    public boolean isOverLimit() {
        return absentRate > 20.0;
    }
}

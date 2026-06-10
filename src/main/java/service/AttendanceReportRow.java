package service;

public class AttendanceReportRow {
    private final String studentId;
    private final String studentName;
    private final String studentClass;
    private final int presentCount;
    private final int absentCount;
    private final double absentRate;
    private final boolean eligible;

    public AttendanceReportRow(String studentId, String studentName, String studentClass, int presentCount,
                               int absentCount, double absentRate, boolean eligible) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentClass = studentClass;
        this.presentCount = presentCount;
        this.absentCount = absentCount;
        this.absentRate = absentRate;
        this.eligible = eligible;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentClass() {
        return studentClass;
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

    public boolean isEligible() {
        return eligible;
    }
}

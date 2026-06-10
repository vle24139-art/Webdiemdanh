package service;

import java.util.List;

public class StudentClassDashboardView {
    private final String classId;
    private final int presentCount;
    private final int absentCount;
    private final List<StudentSessionView> sessions;

    public StudentClassDashboardView(String classId, int presentCount, int absentCount, List<StudentSessionView> sessions) {
        this.classId = classId;
        this.presentCount = presentCount;
        this.absentCount = absentCount;
        this.sessions = sessions;
    }

    public String getClassId() {
        return classId;
    }

    public int getPresentCount() {
        return presentCount;
    }

    public int getAbsentCount() {
        return absentCount;
    }

    public List<StudentSessionView> getSessions() {
        return sessions;
    }
}

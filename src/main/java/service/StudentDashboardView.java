package service;

import java.util.List;

public class StudentDashboardView {
    private final int enrolledCount;
    private final int totalPresent;
    private final List<StudentClassDashboardView> classes;

    public StudentDashboardView(int enrolledCount, int totalPresent, List<StudentClassDashboardView> classes) {
        this.enrolledCount = enrolledCount;
        this.totalPresent = totalPresent;
        this.classes = classes;
    }

    public int getEnrolledCount() {
        return enrolledCount;
    }

    public int getTotalPresent() {
        return totalPresent;
    }

    public List<StudentClassDashboardView> getClasses() {
        return classes;
    }
}

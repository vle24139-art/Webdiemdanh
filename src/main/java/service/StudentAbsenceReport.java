package service;

import java.util.List;

public class StudentAbsenceReport {
    private final List<StudentAbsenceReportRow> rows;

    public StudentAbsenceReport(List<StudentAbsenceReportRow> rows) {
        this.rows = rows;
    }

    public List<StudentAbsenceReportRow> getRows() {
        return rows;
    }

    public boolean hasWarnings() {
        return rows.stream().anyMatch(StudentAbsenceReportRow::hasAbsenceWarning);
    }

    public boolean hasOverLimitWarnings() {
        return rows.stream().anyMatch(StudentAbsenceReportRow::isOverLimit);
    }
}

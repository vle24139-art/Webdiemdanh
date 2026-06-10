package service;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import util.AppConstants;
import util.FirestoreUtils;
import util.TextUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudentAbsenceReportService {
    private final Firestore db;

    public StudentAbsenceReportService(Firestore db) {
        this.db = db;
    }

    public StudentAbsenceReport buildReport(String studentId) throws Exception {
        String cleanStudentId = TextUtils.trimToEmpty(studentId);
        List<QueryDocumentSnapshot> memberDocs = FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_CLASS_MEMBERS).whereEqualTo("studentId", cleanStudentId)
        );

        List<String> classIds = new ArrayList<>();
        for (QueryDocumentSnapshot memberDoc : memberDocs) {
            String classId = TextUtils.trimToEmpty(memberDoc.getString("courseClassId"));
            if (!classId.isEmpty() && !classIds.contains(classId)) {
                classIds.add(classId);
            }
        }

        if (classIds.isEmpty()) {
            return new StudentAbsenceReport(List.of());
        }

        Map<String, DocumentSnapshot> classesById = loadClassesByCourseClassId(classIds);
        Map<String, List<QueryDocumentSnapshot>> sessionsByClass = loadSessionsByClass(classIds);
        Map<String, String> attendanceStatusBySession = loadAttendanceStatusBySession(cleanStudentId);

        List<StudentAbsenceReportRow> rows = new ArrayList<>();
        for (String classId : classIds) {
            DocumentSnapshot classDoc = classesById.get(classId);
            String courseName = classDoc == null ? "" : TextUtils.trimToEmpty(classDoc.getString("courseName"));
            int totalSessions = resolveTotalSessions(classDoc);

            int conductedSessions = 0;
            int presentCount = 0;
            int absentCount = 0;

            for (QueryDocumentSnapshot sessionDoc : sessionsByClass.getOrDefault(classId, List.of())) {
                String sessionId = sessionDoc.getId();
                String sessionStatus = TextUtils.trimToEmpty(sessionDoc.getString("status"));
                String attendanceStatus = TextUtils.trimToEmpty(attendanceStatusBySession.get(sessionId));

                if (isPresent(attendanceStatus)) {
                    presentCount++;
                    conductedSessions++;
                    continue;
                }

                if (isAbsent(attendanceStatus)) {
                    absentCount++;
                    conductedSessions++;
                    continue;
                }

                if (isConducted(sessionStatus)) {
                    conductedSessions++;
                    absentCount++;
                }
            }

            double absentRate = totalSessions > 0
                    ? Math.round(((double) absentCount * 1000.0) / totalSessions) / 10.0
                    : 0.0;
            rows.add(new StudentAbsenceReportRow(
                    classId,
                    courseName,
                    totalSessions,
                    conductedSessions,
                    presentCount,
                    absentCount,
                    absentRate
            ));
        }

        rows.sort(Comparator.comparing(StudentAbsenceReportRow::isOverLimit).reversed()
                .thenComparing(StudentAbsenceReportRow::getAbsentRate, Comparator.reverseOrder())
                .thenComparing(StudentAbsenceReportRow::getCourseClassId));
        return new StudentAbsenceReport(rows);
    }

    private Map<String, DocumentSnapshot> loadClassesByCourseClassId(List<String> classIds) throws Exception {
        Map<String, DocumentSnapshot> classesById = new HashMap<>();
        for (List<String> chunk : FirestoreUtils.chunkStrings(classIds, AppConstants.FIRESTORE_WHERE_IN_LIMIT)) {
            for (QueryDocumentSnapshot classDoc : FirestoreUtils.getDocuments(
                    db.collection(AppConstants.COLLECTION_CLASSES).whereIn("courseClassId", chunk))) {
                String classId = TextUtils.trimToEmpty(classDoc.getString("courseClassId"));
                if (!classId.isEmpty()) {
                    classesById.put(classId, classDoc);
                }
            }
        }
        return classesById;
    }

    private Map<String, List<QueryDocumentSnapshot>> loadSessionsByClass(List<String> classIds) throws Exception {
        Map<String, List<QueryDocumentSnapshot>> sessionsByClass = new LinkedHashMap<>();
        for (List<String> chunk : FirestoreUtils.chunkStrings(classIds, AppConstants.FIRESTORE_WHERE_IN_LIMIT)) {
            for (QueryDocumentSnapshot sessionDoc : FirestoreUtils.getDocuments(
                    db.collection(AppConstants.COLLECTION_SESSIONS).whereIn("courseClassId", chunk))) {
                String classId = TextUtils.trimToEmpty(sessionDoc.getString("courseClassId"));
                if (!classId.isEmpty()) {
                    sessionsByClass.computeIfAbsent(classId, key -> new ArrayList<>()).add(sessionDoc);
                }
            }
        }
        return sessionsByClass;
    }

    private Map<String, String> loadAttendanceStatusBySession(String studentId) throws Exception {
        Map<String, String> statusBySession = new HashMap<>();
        for (QueryDocumentSnapshot attendanceDoc : FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_ATTENDANCES).whereEqualTo("studentId", studentId))) {
            String sessionId = TextUtils.trimToEmpty(attendanceDoc.getString("sessionId"));
            if (!sessionId.isEmpty()) {
                statusBySession.put(sessionId, attendanceDoc.getString("status"));
            }
        }
        return statusBySession;
    }

    private int resolveTotalSessions(DocumentSnapshot classDoc) {
        if (classDoc == null || !classDoc.contains("totalSessions") || classDoc.getLong("totalSessions") == null) {
            return AppConstants.DEFAULT_TOTAL_SESSIONS;
        }
        return Math.max(1, classDoc.getLong("totalSessions").intValue());
    }

    private boolean isConducted(String sessionStatus) {
        return !sessionStatus.isEmpty()
                && !AppConstants.STATUS_PENDING.equalsIgnoreCase(sessionStatus)
                && !AppConstants.STATUS_OPEN.equalsIgnoreCase(sessionStatus);
    }

    private boolean isPresent(String attendanceStatus) {
        return AppConstants.STATUS_PRESENT.equalsIgnoreCase(attendanceStatus)
                || "Có mặt".equalsIgnoreCase(attendanceStatus)
                || "Co mat".equalsIgnoreCase(attendanceStatus);
    }

    private boolean isAbsent(String attendanceStatus) {
        return AppConstants.STATUS_ABSENT.equalsIgnoreCase(attendanceStatus)
                || "Vắng".equalsIgnoreCase(attendanceStatus)
                || "Vắng mặt".equalsIgnoreCase(attendanceStatus)
                || "Vang".equalsIgnoreCase(attendanceStatus)
                || "Vang mat".equalsIgnoreCase(attendanceStatus);
    }
}

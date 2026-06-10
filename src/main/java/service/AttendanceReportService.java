package service;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import model.User;
import util.AppConstants;
import util.FirestoreUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AttendanceReportService {
    private final Firestore db;

    public AttendanceReportService(Firestore db) {
        this.db = db;
    }

    public ClassAttendanceReport buildClassReport(String courseClassId) throws Exception {
        DocumentSnapshot classDoc = FirestoreUtils.getFirstOrNull(
                db.collection(AppConstants.COLLECTION_CLASSES).whereEqualTo("courseClassId", courseClassId)
        );
        if (classDoc == null) {
            throw new IllegalArgumentException("Không tìm thấy lớp học phần: " + courseClassId);
        }

        String courseName = classDoc.getString("courseName");
        int totalSessions = classDoc.contains("totalSessions")
                ? classDoc.getLong("totalSessions").intValue()
                : AppConstants.DEFAULT_TOTAL_SESSIONS;

        List<QueryDocumentSnapshot> sessionDocs = FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_SESSIONS).whereEqualTo("courseClassId", courseClassId)
        );
        Set<String> validSessionIds = new HashSet<>();
        int conductedSessions = 0;
        for (QueryDocumentSnapshot sessionDoc : sessionDocs) {
            validSessionIds.add(sessionDoc.getId());
            String status = sessionDoc.getString("status");
            if (status != null && !AppConstants.STATUS_PENDING.equalsIgnoreCase(status.trim())) {
                conductedSessions++;
            }
        }

        List<QueryDocumentSnapshot> memberDocs = FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_CLASS_MEMBERS).whereEqualTo("courseClassId", courseClassId)
        );
        List<String> studentIds = new ArrayList<>();
        for (QueryDocumentSnapshot memberDoc : memberDocs) {
            String studentId = memberDoc.getString("studentId");
            if (studentId != null && !studentId.trim().isEmpty()) {
                studentIds.add(studentId.trim());
            }
        }

        Map<String, User> userMap = loadUsersByPersonIds(studentIds);
        Map<String, Integer> presentCountByStudent = loadPresentCounts(courseClassId, validSessionIds);

        List<AttendanceReportRow> rows = new ArrayList<>();
        int eligibleCount = 0;
        int bannedCount = 0;

        for (String studentId : studentIds) {
            User user = userMap.get(studentId);
            if (user == null) {
                continue;
            }

            int presentCount = presentCountByStudent.getOrDefault(studentId, 0);
            int absentCount = Math.max(0, conductedSessions - presentCount);
            double absentRate = totalSessions > 0 ? Math.round(((double) absentCount * 1000.0) / totalSessions) / 10.0 : 0.0;
            boolean eligible = absentRate <= 20.0;

            if (eligible) {
                eligibleCount++;
            } else {
                bannedCount++;
            }

            rows.add(new AttendanceReportRow(
                    studentId,
                    user.getFullname(),
                    user.getClassid() == null ? "Chưa rõ" : user.getClassid(),
                    presentCount,
                    absentCount,
                    absentRate,
                    eligible
            ));
        }

        rows.sort(Comparator.comparing(AttendanceReportRow::isEligible).thenComparing(AttendanceReportRow::getStudentName));
        return new ClassAttendanceReport(courseClassId, courseName, totalSessions, conductedSessions, rows, eligibleCount, bannedCount);
    }

    private Map<String, User> loadUsersByPersonIds(List<String> personIds) throws Exception {
        Map<String, User> userMap = new HashMap<>();
        if (personIds.isEmpty()) {
            return userMap;
        }

        for (List<String> chunk : FirestoreUtils.chunkStrings(personIds, AppConstants.FIRESTORE_WHERE_IN_LIMIT)) {
            Query query = db.collection(AppConstants.COLLECTION_USERS).whereIn("personid", chunk);
            for (QueryDocumentSnapshot document : FirestoreUtils.getDocuments(query)) {
                String personId = document.getString("personid");
                if (personId == null) {
                    continue;
                }
                userMap.put(personId.trim(), document.toObject(User.class));
            }
        }
        return userMap;
    }

    private Map<String, Integer> loadPresentCounts(String courseClassId, Set<String> validSessionIds) throws Exception {
        Map<String, Integer> presentCountByStudent = new HashMap<>();
        if (validSessionIds.isEmpty()) {
            return presentCountByStudent;
        }

        Query attendancesQuery = db.collection(AppConstants.COLLECTION_ATTENDANCES)
                .whereEqualTo("classId", courseClassId)
                .whereEqualTo("status", AppConstants.STATUS_PRESENT);

        for (QueryDocumentSnapshot attendanceDoc : FirestoreUtils.getDocuments(attendancesQuery)) {
            String sessionId = attendanceDoc.getString("sessionId");
            String studentId = attendanceDoc.getString("studentId");
            if (sessionId == null || studentId == null || !validSessionIds.contains(sessionId)) {
                continue;
            }
            presentCountByStudent.put(studentId, presentCountByStudent.getOrDefault(studentId, 0) + 1);
        }

        return presentCountByStudent;
    }
}

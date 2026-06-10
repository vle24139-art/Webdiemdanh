package service;

import com.google.cloud.Timestamp;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import model.User;
import util.AppConstants;
import util.FirestoreUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudentDashboardService {
    private final Firestore db;

    public StudentDashboardService(Firestore db) {
        this.db = db;
    }

    public StudentDashboardView buildDashboard(User currentUser) throws Exception {
        String studentId = currentUser.getPersonid() == null ? "" : currentUser.getPersonid().trim();
        List<QueryDocumentSnapshot> memberDocs = FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_CLASS_MEMBERS).whereEqualTo("studentId", studentId)
        );

        List<String> enrolledClassIds = new ArrayList<>();
        for (QueryDocumentSnapshot memberDoc : memberDocs) {
            String classId = memberDoc.getString("courseClassId");
            if (classId != null && !classId.isBlank()) {
                enrolledClassIds.add(classId);
            }
        }

        if (enrolledClassIds.isEmpty()) {
            return new StudentDashboardView(0, 0, List.of());
        }

        Map<String, String> attendanceStatusBySession = new HashMap<>();
        Map<String, Timestamp> attendanceTimeBySession = new HashMap<>();
        for (QueryDocumentSnapshot attendanceDoc : FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_ATTENDANCES).whereEqualTo("studentId", studentId))) {
            String sessionId = attendanceDoc.getString("sessionId");
            if (sessionId == null) {
                continue;
            }
            attendanceStatusBySession.put(sessionId, attendanceDoc.getString("status"));
            attendanceTimeBySession.put(sessionId, attendanceDoc.getTimestamp("timestamp"));
        }

        Map<String, List<StudentSessionView>> sessionsByClass = new LinkedHashMap<>();
        int totalPresent = 0;

        for (List<String> chunk : FirestoreUtils.chunkStrings(enrolledClassIds, AppConstants.FIRESTORE_WHERE_IN_LIMIT)) {
            Query query = db.collection(AppConstants.COLLECTION_SESSIONS).whereIn("courseClassId", chunk);
            for (QueryDocumentSnapshot sessionDoc : FirestoreUtils.getDocuments(query)) {
                String classId = sessionDoc.getString("courseClassId");
                if (classId == null) {
                    continue;
                }

                String sessionId = sessionDoc.getId();
                String attendanceStatus = attendanceStatusBySession.get(sessionId);
                Timestamp attendanceTime = attendanceTimeBySession.get(sessionId);
                String sessionStatus = sessionDoc.getString("status");
                String displayStatus = resolveDisplayStatus(attendanceStatus, sessionStatus);

                if ("Có mặt".equals(displayStatus)) {
                    totalPresent++;
                }

                long sessionIndex = sessionDoc.getLong("sessionIndex") == null ? 0L : sessionDoc.getLong("sessionIndex");
                StudentSessionView sessionView = new StudentSessionView(
                        sessionDoc.getString("sessionName"),
                        sessionIndex,
                        displayStatus,
                        attendanceTime == null ? null : attendanceTime.toDate()
                );
                sessionsByClass.computeIfAbsent(classId, key -> new ArrayList<>()).add(sessionView);
            }
        }

        List<StudentClassDashboardView> classViews = new ArrayList<>();
        for (String classId : enrolledClassIds) {
            List<StudentSessionView> sessions = sessionsByClass.getOrDefault(classId, new ArrayList<>());
            sessions.sort(Comparator.comparingLong(StudentSessionView::getSessionIndex));

            int classPresent = 0;
            int classAbsent = 0;
            for (StudentSessionView session : sessions) {
                if ("Có mặt".equals(session.getDisplayStatus())) {
                    classPresent++;
                } else if ("Vắng mặt".equals(session.getDisplayStatus())) {
                    classAbsent++;
                }
            }

            classViews.add(new StudentClassDashboardView(classId, classPresent, classAbsent, sessions));
        }

        return new StudentDashboardView(enrolledClassIds.size(), totalPresent, classViews);
    }

    private String resolveDisplayStatus(String attendanceStatus, String sessionStatus) {
        if (attendanceStatus != null) {
            if (AppConstants.STATUS_PRESENT.equalsIgnoreCase(attendanceStatus) || "Có mặt".equalsIgnoreCase(attendanceStatus)) {
                return "Có mặt";
            }
            if (AppConstants.STATUS_ABSENT.equalsIgnoreCase(attendanceStatus) || "Vắng".equalsIgnoreCase(attendanceStatus)) {
                return "Vắng mặt";
            }
        }

        if (AppConstants.STATUS_EXPIRED.equals(sessionStatus) || AppConstants.STATUS_CLOSED.equals(sessionStatus)) {
            return "Vắng mặt";
        }
        if (AppConstants.STATUS_OPEN.equals(sessionStatus)) {
            return "Đang mở";
        }
        return "Chưa học";
    }
}

package servlet;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import firebase.FirebaseInitializer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Classroom;
import model.Teacher;
import model.User;
import util.AppConstants;
import util.FirestoreUtils;
import util.ServletUtils;
import util.SessionUtils;
import util.TextUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@WebServlet(name = "ClassServlet", urlPatterns = {"/ClassServlet"})
public class ClassServlet extends HttpServlet {
    @Override
    protected void doGet(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtils.requireTeacherOrAdmin(req, resp)) {
            return;
        }

        try {
            Firestore db = FirebaseInitializer.getFirestore();
            User currentUser = SessionUtils.getCurrentUser(req);
            String action = TextUtils.trimToNull(req.getParameter("action"));
            String id = TextUtils.trimToNull(req.getParameter("id"));

            if ("delete".equals(action) && id != null && SessionUtils.isAdmin(currentUser)) {
                deleteClassCascade(db, id);
                ServletUtils.setSessionMessage(req, "Đã xóa lớp và toàn bộ dữ liệu thành công!");
                resp.sendRedirect("ClassServlet");
                return;
            }

            if ("edit".equals(action) && id != null && SessionUtils.isAdmin(currentUser)) {
                DocumentSnapshot document = db.collection(AppConstants.COLLECTION_CLASSES).document(id).get().get();
                if (document.exists()) {
                    Classroom classroom = document.toObject(Classroom.class);
                    classroom.setId(document.getId());
                    req.setAttribute("classroom", classroom);
                }
            }

            List<Classroom> classList = loadClasses(db, currentUser);
            classList.sort(Comparator.comparing(Classroom::getCourseClassId));
            req.setAttribute("classes", classList);

            populateClassStats(req, db, classList);
            populateStudentData(req, db);
            if (SessionUtils.isAdmin(currentUser)) {
                req.setAttribute("teachers", loadTeachers(db));
            }

            req.getRequestDispatcher("/jsp/ClassManagement.jsp").forward(req, resp);
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("message", "Lỗi tải dữ liệu: " + e.getMessage());
            req.getRequestDispatcher("/jsp/ClassManagement.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtils.requireTeacherOrAdmin(req, resp)) {
            return;
        }

        req.setCharacterEncoding("UTF-8");
        final User currentUser = SessionUtils.getCurrentUser(req);
        
        String id = TextUtils.trimToNull(req.getParameter("id"));
        String courseClassId = TextUtils.trimToEmpty(req.getParameter("courseClassId"));
        String courseName = TextUtils.trimToEmpty(req.getParameter("courseName"));
        String teacherInfo = TextUtils.trimToEmpty(req.getParameter("teacherInfo"));
        String status = TextUtils.trimToEmpty(req.getParameter("status"));
        String totalSessionsStr = req.getParameter("totalSessions");

        try {
            final Firestore db = FirebaseInitializer.getFirestore();
            if (!SessionUtils.isAdmin(currentUser)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ admin mới được tạo hoặc sửa lớp học.");
                return;
            }

            String[] teacherParts = teacherInfo.contains("|") ? teacherInfo.split("\\|", 2) : new String[]{"", ""};
            String teacherId = teacherParts[0];
            String teacherName = teacherParts.length > 1 ? teacherParts[1] : "";

            if (id != null) {
                updateClass(db, id, courseClassId, courseName, teacherId, teacherName, status);
                ServletUtils.setSessionMessage(req, "Cập nhật thông tin lớp học thành công!");
            } else {
                createClass(db, courseClassId, courseName, teacherId, teacherName, status, totalSessionsStr);
                ServletUtils.setSessionMessage(req, "Tạo lớp và lịch buổi học thành công!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            ServletUtils.setSessionMessage(req, "Lỗi hệ thống: " + e.getMessage());
        }

        resp.sendRedirect("ClassServlet");
    }

    private List<Classroom> loadClasses(final Firestore db, final User currentUser) throws Exception {
        final Query query = SessionUtils.isAdmin(currentUser)
                ? db.collection(AppConstants.COLLECTION_CLASSES)
                : db.collection(AppConstants.COLLECTION_CLASSES).whereEqualTo("teacherId", currentUser.getPersonid());

        List<Classroom> classes = new ArrayList<>();
        for (QueryDocumentSnapshot document : FirestoreUtils.getDocuments(query)) {
            Classroom classroom = document.toObject(Classroom.class);
            classroom.setId(document.getId());
            classes.add(classroom);
        }
        return classes;
    }

    private void populateClassStats(final HttpServletRequest req, final Firestore db, final List<Classroom> classList) throws Exception {
        if (classList.isEmpty()) {
            return;
        }

        final Set<String> classIds = classList.stream().map(Classroom::getCourseClassId).collect(Collectors.toSet());

        final Map<String, Integer> conductedSessionsMap = calculateConductedSessions(db, classIds);
        final Map<String, Integer> studentCounts = new HashMap<>();
        final Map<String, StringBuilder> enrolledMap = new HashMap<>();
        calculateMembershipStats(db, classIds, studentCounts, enrolledMap);

        final Map<String, Integer> progressPercentMap = calculateProgressAndLockClasses(db, classList, conductedSessionsMap);

        req.setAttribute("conductedMap", conductedSessionsMap);
        req.setAttribute("progressMap", progressPercentMap);
        req.setAttribute("studentCounts", studentCounts);
        req.setAttribute("enrolledStudentsJson", buildEnrolledJson(enrolledMap));
    }
    
    private Map<String, Integer> calculateConductedSessions(final Firestore db, final Set<String> classIds) throws Exception {
        final Map<String, Integer> conductedSessionsMap = new HashMap<>();
        for (List<String> chunk : FirestoreUtils.chunkStrings(classIds, AppConstants.FIRESTORE_WHERE_IN_LIMIT)) {
            for (QueryDocumentSnapshot sessionDoc : FirestoreUtils.getDocuments(db.collection(AppConstants.COLLECTION_SESSIONS).whereIn("courseClassId", chunk))) {
                String classId = sessionDoc.getString("courseClassId");
                String sessionStatus = sessionDoc.getString("status");
                if (sessionStatus != null && !AppConstants.STATUS_PENDING.equalsIgnoreCase(sessionStatus)) {
                    conductedSessionsMap.put(classId, conductedSessionsMap.getOrDefault(classId, 0) + 1);
                }
            }
        }
        return conductedSessionsMap;
    }

    private void calculateMembershipStats(final Firestore db, final Set<String> classIds, final Map<String, Integer> studentCounts, final Map<String, StringBuilder> enrolledMap) throws Exception {
        for (List<String> chunk : FirestoreUtils.chunkStrings(classIds, AppConstants.FIRESTORE_WHERE_IN_LIMIT)) {
            for (QueryDocumentSnapshot memberDoc : FirestoreUtils.getDocuments(db.collection(AppConstants.COLLECTION_CLASS_MEMBERS).whereIn("courseClassId", chunk))) {
                String classId = memberDoc.getString("courseClassId");
                String studentId = memberDoc.getString("studentId");
                if (classId == null || studentId == null) {
                    continue;
                }
                studentCounts.put(classId, studentCounts.getOrDefault(classId, 0) + 1);
                enrolledMap.computeIfAbsent(classId, key -> new StringBuilder()).append(studentId.trim()).append(",");
            }
        }
    }

    private Map<String, Integer> calculateProgressAndLockClasses(final Firestore db, final List<Classroom> classList, final Map<String, Integer> conductedSessionsMap) throws Exception {
        final Map<String, Integer> progressPercentMap = new HashMap<>();
        final List<FirestoreUtils.BatchOperation> lockOperations = new ArrayList<>();

        for (Classroom classroom : classList) {
            int totalSessions = classroom.getTotalSessions() > 0 ? classroom.getTotalSessions() : AppConstants.DEFAULT_TOTAL_SESSIONS;
            int conducted = conductedSessionsMap.getOrDefault(classroom.getCourseClassId(), 0);
            int percent = (totalSessions == 0) ? 100 : Math.min(100, conducted * 100 / totalSessions);
            progressPercentMap.put(classroom.getCourseClassId(), percent);

            if (percent >= 100 && !AppConstants.STATUS_CLASS_LOCKED.equals(classroom.getStatus())) {
                classroom.setStatus(AppConstants.STATUS_CLASS_LOCKED);
                DocumentReference classRef = db.collection(AppConstants.COLLECTION_CLASSES).document(classroom.getId());
                lockOperations.add(batch -> batch.update(classRef, "status", AppConstants.STATUS_CLASS_LOCKED));
            }
        }

        if (!lockOperations.isEmpty()) {
            FirestoreUtils.commitInChunks(db, lockOperations);
        }
        return progressPercentMap;
    }

    private void populateStudentData(final HttpServletRequest req, final Firestore db) throws Exception {
        StringBuilder jsonBuilder = new StringBuilder("[");
        boolean first = true;
        for (QueryDocumentSnapshot document : FirestoreUtils.getDocuments(db.collection(AppConstants.COLLECTION_USERS))) {
            String role = document.getString("role");
            if (!AppConstants.ROLE_STUDENT.equalsIgnoreCase(TextUtils.trimToEmpty(role))) {
                continue;
            }
            String personId = sanitizeForJson(document.getString("personid"));
            String fullName = sanitizeForJson(document.getString("fullname"));
            String className = sanitizeForJson(document.getString("classid"));
            if (className.isEmpty()) {
                className = "Chưa xếp lớp";
            }
            if (!first) {
                jsonBuilder.append(",");
            }
            jsonBuilder.append(String.format("{\"id\":\"%s\", \"name\":\"%s\", \"cls\":\"%s\"}", personId, fullName, className));
            first = false;
        }
        jsonBuilder.append("]");
        req.setAttribute("allStudentsJson", jsonBuilder.toString());
    }

    private List<Teacher> loadTeachers(final Firestore db) throws Exception {
        List<Teacher> teachers = new ArrayList<>();
        for (QueryDocumentSnapshot document : FirestoreUtils.getDocuments(db.collection(AppConstants.COLLECTION_TEACHERS))) {
            teachers.add(document.toObject(Teacher.class));
        }
        teachers.sort(Comparator.comparing(Teacher::getFullname));
        return teachers;
    }

    private void deleteClassCascade(final Firestore db, final String classDocumentId) throws Exception {
        DocumentSnapshot classSnapshot = db.collection(AppConstants.COLLECTION_CLASSES).document(classDocumentId).get().get();
        if (!classSnapshot.exists()) {
            return;
        }

        String courseClassId = classSnapshot.getString("courseClassId");
        List<FirestoreUtils.BatchOperation> operations = new ArrayList<>();
        for (DocumentSnapshot document : FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_SESSIONS).whereEqualTo("courseClassId", courseClassId))) {
            operations.add(batch -> batch.delete(document.getReference()));
        }
        for (DocumentSnapshot document : FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_CLASS_MEMBERS).whereEqualTo("courseClassId", courseClassId))) {
            operations.add(batch -> batch.delete(document.getReference()));
        }
        for (DocumentSnapshot document : FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_ATTENDANCES).whereEqualTo("classId", courseClassId))) {
            operations.add(batch -> batch.delete(document.getReference()));
        }
        operations.add(batch -> batch.delete(db.collection(AppConstants.COLLECTION_CLASSES).document(classDocumentId)));
        FirestoreUtils.commitInChunks(db, operations);
    }

    private void updateClass(final Firestore db, final String id, final String courseClassId, final String courseName,
                             final String teacherId, final String teacherName, final String status) throws Exception {
        Map<String, Object> updates = new HashMap<>();
        updates.put("courseName", courseName);
        updates.put("teacherId", teacherId);
        updates.put("teacherName", teacherName);
        updates.put("status", status.isEmpty() ? AppConstants.STATUS_CLASS_ACTIVE : status);
        db.collection(AppConstants.COLLECTION_CLASSES).document(id).update(updates).get();

        List<FirestoreUtils.BatchOperation> operations = new ArrayList<>();
        for (QueryDocumentSnapshot sessionDoc : FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_SESSIONS).whereEqualTo("courseClassId", courseClassId))) {
            operations.add(batch -> batch.update(sessionDoc.getReference(), "teacherId", teacherId));
        }
        FirestoreUtils.commitInChunks(db, operations);
    }

    private void createClass(final Firestore db, final String courseClassId, final String courseName, final String teacherId,
                             final String teacherName, final String status, final String totalSessionsStr) throws Exception {
        if (FirestoreUtils.getFirstOrNull(
                db.collection(AppConstants.COLLECTION_CLASSES).whereEqualTo("courseClassId", courseClassId)) != null) {
            throw new IllegalArgumentException("Mã lớp đã tồn tại!");
        }

        int totalSessions = Math.max(1, ServletUtils.parseIntOrDefault(totalSessionsStr, AppConstants.DEFAULT_TOTAL_SESSIONS));
        DocumentReference classRef = db.collection(AppConstants.COLLECTION_CLASSES).document();
        Map<String, Object> classData = new HashMap<>();
        classData.put("courseClassId", courseClassId);
        classData.put("courseName", courseName);
        classData.put("teacherId", teacherId);
        classData.put("teacherName", teacherName);
        classData.put("status", status.isEmpty() ? AppConstants.STATUS_CLASS_ACTIVE : status);
        classData.put("totalSessions", totalSessions);
        classData.put("createdAt", com.google.cloud.Timestamp.now());

        List<FirestoreUtils.BatchOperation> operations = new ArrayList<>();
        operations.add(batch -> batch.set(classRef, classData));
        for (int sessionIndex = 1; sessionIndex <= totalSessions; sessionIndex++) {
            DocumentReference sessionRef = db.collection(AppConstants.COLLECTION_SESSIONS)
                    .document(courseClassId + "_B" + sessionIndex);
            Map<String, Object> sessionData = new HashMap<>();
            sessionData.put("courseClassId", courseClassId);
            sessionData.put("sessionIndex", sessionIndex);
            sessionData.put("sessionName", "Buổi " + sessionIndex);
            sessionData.put("status", AppConstants.STATUS_PENDING);
            sessionData.put("teacherId", teacherId);
            operations.add(batch -> batch.set(sessionRef, sessionData));
        }
        FirestoreUtils.commitInChunks(db, operations);
    }

    private String buildEnrolledJson(final Map<String, StringBuilder> enrolledMap) {
        StringBuilder enrolledJson = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, StringBuilder> entry : enrolledMap.entrySet()) {
            if (!first) {
                enrolledJson.append(",");
            }
            String list = entry.getValue().toString();
            if (list.endsWith(",")) {
                list = list.substring(0, list.length() - 1);
            }
            enrolledJson.append(String.format("\"%s\":\"%s\"", entry.getKey(), list));
            first = false;
        }
        enrolledJson.append("}");
        return enrolledJson.toString();
    }

    private String sanitizeForJson(final String value) {
        return TextUtils.trimToEmpty(value)
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}

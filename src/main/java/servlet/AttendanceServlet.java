package servlet;

import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import firebase.FirebaseInitializer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Cookie;
import model.AttendanceSession;
import model.User;
import service.AttendanceReportRow;
import service.AttendanceReportService;
import service.ClassAttendanceReport;
import service.TeacherSessionCardView;
import util.AppConstants;
import util.FirestoreUtils;
import util.ServletUtils;
import util.SessionUtils;
import util.TextUtils;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.text.SimpleDateFormat;

@WebServlet(name = "AttendanceServlet", urlPatterns = {"/AttendanceServlet"})
public class AttendanceServlet extends HttpServlet {
    private static final double DEFAULT_SESSION_RADIUS_METERS = 50.0;
    private static final double DEFAULT_LOCATION_ACCURACY_METERS = 0.0;
    private static final double MAX_LOCATION_COMPENSATION_METERS = 80.0;
    private static final double MAX_ACCEPTABLE_STUDENT_ACCURACY_METERS = 120.0;
    private static final double MAX_ACCEPTABLE_TEACHER_ACCURACY_METERS = 100.0;
    private static final String GPS_REQUEST_HTML_TEMPLATE = 
            "<html><head><meta name='viewport' content='width=device-width, initial-scale=1.0'><title>Đang xác minh vị trí...</title><style>body{font-family: sans-serif; text-align: center; margin-top: 30px; padding: 20px; background: #f9fafb; color: #111827;} .box{background: white; padding: 25px; border-radius: 12px; box-shadow: 0 4px 6px rgba(0,0,0,0.05); max-width: 400px; margin: auto;} .btn{padding: 12px 24px; background: #4f46e5; color: white; border: none; border-radius: 8px; font-size: 16px; margin-top: 15px; cursor: pointer; font-weight: bold; width: 100%;} .btn:hover{background: #4338ca;} .loader{border: 4px solid #f3f3f3; border-top: 4px solid #4f46e5; border-radius: 50%; width: 40px; height: 40px; animation: spin 1s linear infinite; margin: 0 auto 15px;} @keyframes spin { 0% { transform: rotate(0deg); } 100% { transform: rotate(360deg); } }</style></head><body><div class='box'><div id='spinner' class='loader'></div><h3 id='statusText' style='margin-top:0;'>Đang xác minh vị trí...</h3><p id='descText' style='color: #4b5563; font-size: 14px;'>Hệ thống đang lấy tọa độ GPS để kiểm tra khoảng cách. Vui lòng bấm <b>Cho phép (Allow)</b>.</p><button id='retryBtn' class='btn' style='display:none;' onclick='requestLocation()'>Thử lại</button></div><script>var targetUrl = '{{TARGET_URL}}';\n" +
            "function requestLocation() {\n" +
            "    document.getElementById('retryBtn').style.display = 'none';\n" +
            "    document.getElementById('spinner').style.display = 'block';\n" +
            "    document.getElementById('statusText').innerText = 'Đang lấy tọa độ GPS...';\n" +
            "    document.getElementById('statusText').style.color = '#111827';\n" +
            "    document.getElementById('descText').innerText = 'Quá trình này có thể mất vài giây. Vui lòng giữ màn hình luôn sáng...';\n" +
            "    if (navigator.geolocation) {\n" +
            "        navigator.geolocation.getCurrentPosition(function(position) {\n" +
            "            document.getElementById('statusText').innerText = 'Hoàn tất! Đang xử lý...';\n" +
            "            window.location.replace(targetUrl + '&lat=' + position.coords.latitude + '&lng=' + position.coords.longitude + '&acc=' + Math.round(position.coords.accuracy));\n" +
            "        }, function(error) {\n" +
            "            document.getElementById('spinner').style.display = 'none';\n" +
            "            document.getElementById('statusText').innerText = 'Lỗi lấy vị trí!';\n" +
            "            document.getElementById('statusText').style.color = '#dc2626';\n" +
            "            var reason = 'Không rõ lỗi.';\n" +
            "            if (error.code == 1) reason = 'Bạn đã từ chối cấp quyền.';\n" +
            "            else if (error.code == 2) reason = 'Không có tín hiệu GPS.';\n" +
            "            else if (error.code == 3) reason = 'Quá thời gian chờ (Timeout). Hãy ra khu vực cửa sổ/thoáng hơn.';\n" +
            "            document.getElementById('descText').innerHTML = '<b>Lý do:</b> ' + reason + '<br><br>Vui lòng bật GPS trên máy và bấm Thử lại.';\n" +
            "            document.getElementById('retryBtn').style.display = 'block';\n" +
            "        }, { enableHighAccuracy: true, timeout: 15000, maximumAge: 0 });\n" +
            "    } else {\n" +
            "        document.getElementById('spinner').style.display = 'none';\n" +
            "        document.getElementById('statusText').innerText = 'Lỗi trình duyệt!';\n" +
            "        document.getElementById('descText').innerText = 'Trình duyệt của bạn không hỗ trợ định vị GPS.';\n" +
            "    }\n" +
            "}\n" +
            "requestLocation();</script></body></html>";

    @Override
    protected void doGet(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        resp.setHeader("ngrok-skip-browser-warning", "true");

        final HttpSession session = req.getSession();
        final User currentUser = SessionUtils.getCurrentUser(req);
        final String action = TextUtils.trimToEmpty(req.getParameter("action"));

        if ("mobile_scan".equals(action)) {
            handleMobileScan(req, resp, session, currentUser);
            return;
        }

        if (!SessionUtils.requireTeacherOrAdmin(req, resp)) {
            return;
        }

        try {
            final Firestore db = FirebaseInitializer.getFirestore();
            switch (action) {
                case "get_live_stats":
                    handleLiveStats(req, resp, db, currentUser);
                    return;
                case "view_sessions":
                    handleViewSessions(req, resp, db, currentUser);
                    return;
                case "view_session_logs":
                    handleViewSessionLogs(req, resp, db, currentUser);
                    return;
                case "view_report":
                    handleViewReport(req, resp, db, currentUser);
                    return;
                default:
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action không hợp lệ.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtils.requireTeacherOrAdmin(req, resp)) {
            return;
        }

        req.setCharacterEncoding("UTF-8");
        final User currentUser = SessionUtils.getCurrentUser(req);
        final String action = TextUtils.trimToEmpty(req.getParameter("action"));

        try {
            final Firestore db = FirebaseInitializer.getFirestore();
            final String courseClassId = TextUtils.trimToEmpty(req.getParameter("courseClassId"));

            if (!courseClassId.isEmpty()) {
                enforceClassAccess(db, currentUser, courseClassId);
                DocumentSnapshot classDoc = FirestoreUtils.getFirstOrNull(
                        db.collection(AppConstants.COLLECTION_CLASSES).whereEqualTo("courseClassId", courseClassId)
                );
                if (classDoc != null && AppConstants.STATUS_CLASS_LOCKED.equals(classDoc.getString("status"))) {
                    ServletUtils.setSessionMessage(req, "Lỗi bảo mật: học phần này đã kết thúc và bị khóa dữ liệu.");
                    resp.sendRedirect(req.getHeader("referer"));
                    return;
                }
            }

            switch (action) {
                case "open_session":
                    handleOpenSession(req, resp, db);
                    return;
                case "refresh_qr":
                    handleRefreshQr(req, resp, db);
                    return;
                case "save_manual":
                    handleSaveManual(req, resp, db);
                    return;
                default:
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action không hợp lệ.");
            }
        } catch (SecurityException ex) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, ex.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi: " + e.getMessage());
        }
    }

    private void handleMobileScan(final HttpServletRequest req, final HttpServletResponse resp, final HttpSession session, final User currentUser)
            throws IOException, ServletException {
        final String rawCode = req.getParameter("code");
        if (currentUser == null) {
            final String redirectUrl = req.getRequestURI() + "?" + req.getQueryString();
            session.setAttribute(AppConstants.SESSION_REDIRECT_URL, redirectUrl);
            session.setAttribute(AppConstants.SESSION_ERROR_MESSAGE, "Vui lòng đăng nhập để xác nhận điểm danh!");
            resp.sendRedirect(req.getContextPath() + "/jsp/login.jsp");
            return;
        }
        try {
            handleMobileAttendance(req, resp, currentUser, rawCode);
        } catch (Exception e) {
            throw new ServletException("Không thể xử lý điểm danh QR.", e);
        }
    }

    private void handleLiveStats(final HttpServletRequest req, final HttpServletResponse resp, final Firestore db, final User currentUser) throws Exception {
        final String sessionId = TextUtils.trimToNull(req.getParameter("sessionId"));
        final String courseClassId = TextUtils.trimToNull(req.getParameter("courseClassId"));
        if (sessionId == null || courseClassId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thiếu dữ liệu.");
            return;
        }

        enforceClassAccess(db, currentUser, courseClassId);

        final int total = FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_CLASS_MEMBERS).whereEqualTo("courseClassId", courseClassId)).size();
        final int present = FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_ATTENDANCES)
                        .whereEqualTo("sessionId", sessionId)
                        .whereEqualTo("status", AppConstants.STATUS_PRESENT)).size();

        ServletUtils.writeJson(resp, "{\"total\": " + total + ", \"present\": " + present + "}");
    }

    private void handleViewSessions(final HttpServletRequest req, final HttpServletResponse resp, final Firestore db, final User currentUser) throws Exception {
        String courseClassId = TextUtils.trimToNull(req.getParameter("courseClassId"));
        if (courseClassId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thiếu mã lớp.");
            return;
        }

        enforceClassAccess(db, currentUser, courseClassId);
        DocumentSnapshot classDoc = FirestoreUtils.getFirstOrNull(
                db.collection(AppConstants.COLLECTION_CLASSES).whereEqualTo("courseClassId", courseClassId)
        );
        if (classDoc == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy lớp.");
            return;
        }

        int totalSessions = classDoc.contains("totalSessions")
                ? classDoc.getLong("totalSessions").intValue()
                : AppConstants.DEFAULT_TOTAL_SESSIONS;
        String currentStatus = classDoc.getString("status");

        List<AttendanceSession> sessions = new ArrayList<>();
        List<TeacherSessionCardView> sessionCards = new ArrayList<>();
        long now = System.currentTimeMillis();
        int conductedSessions = 0;
        int completedSessions = 0;

        for (QueryDocumentSnapshot document : FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_SESSIONS).whereEqualTo("courseClassId", courseClassId))) {
            AttendanceSession session = document.toObject(AttendanceSession.class);
            session.setId(document.getId());

            if (AppConstants.STATUS_OPEN.equals(session.getStatus())
                    && session.getEndTime() != null
                    && session.getEndTime().toDate().getTime() < now) {
                session.setStatus(AppConstants.STATUS_EXPIRED);
                db.collection(AppConstants.COLLECTION_SESSIONS).document(session.getId())
                        .update("status", AppConstants.STATUS_EXPIRED);
            }

            if (!AppConstants.STATUS_PENDING.equals(session.getStatus())) {
                conductedSessions++;
            }
            if (AppConstants.STATUS_EXPIRED.equals(session.getStatus())
                    || AppConstants.STATUS_CLOSED.equals(session.getStatus())) {
                completedSessions++;
            }
            sessions.add(session);
        }

        sessions.sort(Comparator.comparing(session -> session.getSessionIndex() != null ? session.getSessionIndex() : 0));
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        for (AttendanceSession session : sessions) {
            boolean pending = AppConstants.STATUS_PENDING.equals(session.getStatus());
            boolean open = AppConstants.STATUS_OPEN.equals(session.getStatus());
            boolean completed = AppConstants.STATUS_EXPIRED.equals(session.getStatus())
                    || AppConstants.STATUS_CLOSED.equals(session.getStatus());
            String displayDate = "Chưa mở";
            String displayTime = "--:--";
            if (!pending && session.getStartTime() != null) {
                displayDate = dateFormat.format(session.getStartTime().toDate());
                if (session.getEndTime() != null) {
                    displayTime = timeFormat.format(session.getStartTime().toDate())
                            + " - " + timeFormat.format(session.getEndTime().toDate());
                }
            }
            sessionCards.add(new TeacherSessionCardView(
                    session.getId(),
                    session.getSessionName(),
                    session.getSessionIndex() == null ? 0 : session.getSessionIndex(),
                    session.getQrCodeValue(),
                    displayDate,
                    displayTime,
                    pending,
                    open,
                    completed
            ));
        }

        if (completedSessions >= totalSessions && !AppConstants.STATUS_CLASS_LOCKED.equals(currentStatus)) {
            db.collection(AppConstants.COLLECTION_CLASSES).document(classDoc.getId())
                    .update("status", AppConstants.STATUS_CLASS_LOCKED);
            currentStatus = AppConstants.STATUS_CLASS_LOCKED;
        }

        int progressPercent = totalSessions > 0 ? Math.min(100, conductedSessions * 100 / totalSessions) : 0;
        boolean isClassLocked = AppConstants.STATUS_CLASS_LOCKED.equals(currentStatus);
        int totalStudents = FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_CLASS_MEMBERS).whereEqualTo("courseClassId", courseClassId)).size();

        Map<String, Integer> presentMap = new HashMap<>();
        for (QueryDocumentSnapshot attendanceDoc : FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_ATTENDANCES).whereEqualTo("classId", courseClassId))) {
            if (AppConstants.STATUS_PRESENT.equalsIgnoreCase(attendanceDoc.getString("status"))) {
                String sessionId = attendanceDoc.getString("sessionId");
                presentMap.put(sessionId, presentMap.getOrDefault(sessionId, 0) + 1);
            }
        }

        req.setAttribute("sessions", sessions);
        req.setAttribute("currentClassId", courseClassId);
        req.setAttribute("totalStudents", totalStudents);
        req.setAttribute("presentMap", presentMap);
        req.setAttribute("totalSessions", totalSessions);
        req.setAttribute("conductedSessions", conductedSessions);
        req.setAttribute("progressPercent", progressPercent);
        req.setAttribute("isClassLocked", isClassLocked);
        req.setAttribute("sessionCards", sessionCards);
        req.getRequestDispatcher("/jsp/TeacherSessionManager.jsp").forward(req, resp);
    }

    private void handleViewSessionLogs(final HttpServletRequest req, final HttpServletResponse resp, final Firestore db, final User currentUser) throws Exception {
        final String sessionId = TextUtils.trimToNull(req.getParameter("sessionId"));
        final String sessionName = TextUtils.trimToEmpty(req.getParameter("sessionName"));
        if (sessionId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thiếu mã buổi học.");
            return;
        }

        DocumentSnapshot sessionDoc = db.collection(AppConstants.COLLECTION_SESSIONS).document(sessionId).get().get();
        if (!sessionDoc.exists()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy buổi học.");
            return;
        }

        String courseClassId = sessionDoc.getString("courseClassId");
        enforceClassAccess(db, currentUser, courseClassId);

        DocumentSnapshot classDoc = FirestoreUtils.getFirstOrNull(
                db.collection(AppConstants.COLLECTION_CLASSES).whereEqualTo("courseClassId", courseClassId)
        );
        boolean isClassLocked = classDoc != null && AppConstants.STATUS_CLASS_LOCKED.equals(classDoc.getString("status"));

        Map<String, String> presentMap = new HashMap<>();
        for (QueryDocumentSnapshot attendanceDoc : FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_ATTENDANCES).whereEqualTo("sessionId", sessionId))) {
            presentMap.put(attendanceDoc.getString("studentId"), attendanceDoc.getString("status"));
        }

        List<Map<String, Object>> logs = new ArrayList<>();
        int presentCount = 0;
        for (QueryDocumentSnapshot memberDoc : FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_CLASS_MEMBERS).whereEqualTo("courseClassId", courseClassId))) {
            String studentId = memberDoc.getString("studentId");
            String status = presentMap.getOrDefault(studentId, AppConstants.STATUS_ABSENT);

            Map<String, Object> log = new HashMap<>();
            log.put("studentId", studentId);
            log.put("studentName", memberDoc.getString("studentName"));
            if (AppConstants.STATUS_PRESENT.equalsIgnoreCase(status) || "Có mặt".equals(status)) {
                log.put("status", "Có mặt");
                presentCount++;
            } else {
                log.put("status", "Vắng");
            }
            logs.add(log);
        }

        logs.sort((left, right) -> String.valueOf(left.get("studentId")).compareTo(String.valueOf(right.get("studentId"))));
        req.setAttribute("allStudentsForDropdown", new ArrayList<>(logs));

        String searchQuery = TextUtils.trimToEmpty(req.getParameter("searchQuery"));
        if (!searchQuery.isEmpty()) {
            String keyword = searchQuery.toLowerCase();
            String searchId = TextUtils.extractCodePrefix(searchQuery).toLowerCase();
            logs = logs.stream().filter(log -> {
                String studentName = String.valueOf(log.getOrDefault("studentName", "")).toLowerCase();
                String studentId = String.valueOf(log.getOrDefault("studentId", "")).toLowerCase();
                return studentId.contains(searchId) || studentId.contains(keyword) || studentName.contains(keyword);
            }).toList();
        }

        int page = Math.max(1, ServletUtils.parseIntOrDefault(req.getParameter("page"), 1));
        int totalRecords = logs.size();
        int totalPages = (int) Math.ceil((double) totalRecords / AppConstants.DEFAULT_LOG_PAGE_SIZE);
        if (totalPages > 0) {
            page = Math.min(page, totalPages);
        }
        int startIndex = (page - 1) * AppConstants.DEFAULT_LOG_PAGE_SIZE;
        int endIndex = Math.min(startIndex + AppConstants.DEFAULT_LOG_PAGE_SIZE, totalRecords);
        List<Map<String, Object>> paginatedLogs = totalRecords > 0 ? logs.subList(startIndex, endIndex) : List.of();

        req.setAttribute("logs", paginatedLogs);
        req.setAttribute("sessionName", sessionName);
        req.setAttribute("courseClassId", courseClassId);
        req.setAttribute("totalCount", totalRecords);
        req.setAttribute("presentCount", presentCount);
        req.setAttribute("absentCount", totalRecords - presentCount);
        req.setAttribute("isClassLocked", isClassLocked);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("startIndex", startIndex);
        req.setAttribute("searchQuery", searchQuery);
        req.getRequestDispatcher("/jsp/SessionLogs.jsp").forward(req, resp);
    }

    private void handleViewReport(final HttpServletRequest req, final HttpServletResponse resp, final Firestore db, final User currentUser) throws Exception {
        String courseClassId = TextUtils.trimToNull(req.getParameter("classId"));
        if (courseClassId == null) {
            resp.sendRedirect("ClassServlet");
            return;
        }

        enforceClassAccess(db, currentUser, courseClassId);
        ClassAttendanceReport report = new AttendanceReportService(db).buildClassReport(courseClassId);

        List<Map<String, Object>> allReportRows = new ArrayList<>();
        for (AttendanceReportRow row : report.getRows()) {
            Map<String, Object> item = new HashMap<>();
            item.put("studentId", row.getStudentId());
            item.put("studentName", row.getStudentName());
            item.put("studentClass", row.getStudentClass());
            item.put("presentCount", row.getPresentCount());
            item.put("absentCount", row.getAbsentCount());
            item.put("absentRate", row.getAbsentRate());
            item.put("isEligible", row.isEligible());
            allReportRows.add(item);
        }

        int pageSize = AppConstants.DEFAULT_PAGE_SIZE;
        int totalRecords = allReportRows.size();
        int totalPages = (int) Math.ceil((double) totalRecords / pageSize);
        int currentPage = Math.max(1, ServletUtils.parseIntOrDefault(req.getParameter("page"), 1));
        if (totalPages > 0) {
            currentPage = Math.min(currentPage, totalPages);
        }
        int startIndex = (currentPage - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalRecords);
        List<Map<String, Object>> reportList = totalRecords == 0
                ? List.of()
                : allReportRows.subList(startIndex, endIndex);

        req.setAttribute("courseClassId", report.getCourseClassId());
        req.setAttribute("courseName", report.getCourseName());
        req.setAttribute("totalSessions", report.getTotalSessions());
        req.setAttribute("conductedSessions", report.getConductedSessions());
        req.setAttribute("reportList", reportList);
        req.setAttribute("totalRecords", totalRecords);
        req.setAttribute("currentPage", currentPage);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("startOrder", startIndex + 1);
        req.setAttribute("eligibleCount", report.getEligibleCount());
        req.setAttribute("bannedCount", report.getBannedCount());
        req.getRequestDispatcher("/jsp/ClassReport.jsp").forward(req, resp);
    }

    private void handleOpenSession(final HttpServletRequest req, final HttpServletResponse resp, final Firestore db) throws Exception {
        String sessionId = TextUtils.trimToEmpty(req.getParameter("sessionId"));
        String courseClassId = TextUtils.trimToEmpty(req.getParameter("courseClassId"));
        int durationMinutes = ServletUtils.parseIntOrDefault(req.getParameter("duration"), 15);
        String latStr = req.getParameter("latitude");
        String lngStr = req.getParameter("longitude");
        String radiusStr = req.getParameter("radius");
        String accuracyStr = req.getParameter("accuracy");

        long nowMillis = System.currentTimeMillis();
        long expireMillis = nowMillis + durationMinutes * 60L * 1000L;
        String randomQR = courseClassId + "_" + UUID.randomUUID().toString().substring(0, 8);

        Map<String, Object> updates = new HashMap<>();
        updates.put("status", AppConstants.STATUS_OPEN);
        updates.put("qrCodeValue", randomQR);
        updates.put("previousQrCodeValue", "");
        updates.put("startTime", Timestamp.of(new Date(nowMillis)));
        updates.put("endTime", Timestamp.of(new Date(expireMillis)));
        applySessionLocation(updates, latStr, lngStr, accuracyStr, radiusStr);

        // Lưu lại IP mạng của Giảng viên lúc mở điểm danh

        if (latStr != null && !latStr.isEmpty() && lngStr != null && !lngStr.isEmpty()) {
            try {
                updates.put("latitude", Double.parseDouble(latStr));
                updates.put("longitude", Double.parseDouble(lngStr));
                updates.put("radius", (double) ServletUtils.parseIntOrDefault(radiusStr, 50)); // Mặc định 50m
            } catch (NumberFormatException e) {
                // Bỏ qua nếu lỗi format tọa độ
            }
        }

        db.collection(AppConstants.COLLECTION_SESSIONS).document(sessionId).update(updates).get();
        resp.sendRedirect("AttendanceServlet?action=view_sessions&courseClassId=" + courseClassId);
    }

    private void handleRefreshQr(final HttpServletRequest req, final HttpServletResponse resp, final Firestore db) throws Exception {
        String sessionId = TextUtils.trimToEmpty(req.getParameter("sessionId"));
        String courseClassId = TextUtils.trimToEmpty(req.getParameter("courseClassId"));

        DocumentSnapshot sessionDoc = db.collection(AppConstants.COLLECTION_SESSIONS).document(sessionId).get().get();
        String currentQR = sessionDoc.getString("qrCodeValue");
        String newRandomQR = courseClassId + "_" + UUID.randomUUID().toString().substring(0, 8);

        Map<String, Object> updates = new HashMap<>();
        updates.put("qrCodeValue", newRandomQR);
        updates.put("previousQrCodeValue", currentQR);
        db.collection(AppConstants.COLLECTION_SESSIONS).document(sessionId).update(updates).get();

        ServletUtils.writeJson(resp, "{\"status\":\"success\", \"qrCodeValue\":\"" + newRandomQR + "\"}");
    }

    private void handleSaveManual(final HttpServletRequest req, final HttpServletResponse resp, final Firestore db) throws Exception {
        String sessionId = TextUtils.trimToEmpty(req.getParameter("sessionId"));
        String courseClassId = TextUtils.trimToEmpty(req.getParameter("courseClassId"));
        String sessionName = TextUtils.trimToEmpty(req.getParameter("sessionName"));
        String[] studentIds = req.getParameterValues("studentIds");
        if (studentIds == null) {
            ServletUtils.setSessionMessage(req, "Không có danh sách sinh viên.");
            resp.sendRedirect(req.getHeader("referer"));
            return;
        }

        List<FirestoreUtils.BatchOperation> operations = new ArrayList<>();
        for (String rawStudentId : studentIds) {
            String studentId = TextUtils.trimToEmpty(rawStudentId);
            if (studentId.isEmpty()) {
                continue;
            }
            String status = TextUtils.trimToEmpty(req.getParameter("status_" + studentId));
            if (status.isEmpty()) {
                status = AppConstants.STATUS_ABSENT;
            }

            DocumentSnapshot existing = db.collection(AppConstants.COLLECTION_ATTENDANCES)
                    .document(courseClassId + "_" + sessionId + "_" + studentId).get().get();
            Map<String, Object> attendanceData = new HashMap<>();
            attendanceData.put("classId", courseClassId);
            attendanceData.put("sessionId", sessionId);
            attendanceData.put("studentId", studentId);
            attendanceData.put("status", status);
            attendanceData.put("timestamp", existing.contains("timestamp") ? existing.getTimestamp("timestamp") : Timestamp.now());

            String documentId = courseClassId + "_" + sessionId + "_" + studentId;
            operations.add(batch -> batch.set(
                    db.collection(AppConstants.COLLECTION_ATTENDANCES).document(documentId),
                    attendanceData
            ));
        }

        FirestoreUtils.commitInChunks(db, operations);
        ServletUtils.setSessionMessage(req, "Đã lưu điểm danh thành công!");

        String redirectUrl = req.getContextPath()
                + "/AttendanceServlet?action=view_session_logs&sessionId=" + sessionId
                + "&sessionName=" + URLEncoder.encode(sessionName, "UTF-8");
        String searchQuery = TextUtils.trimToEmpty(req.getParameter("searchQuery"));
        if (!searchQuery.isEmpty()) {
            redirectUrl += "&searchQuery=" + URLEncoder.encode(searchQuery, "UTF-8");
        }
        resp.sendRedirect(redirectUrl);
    }

    private void enforceClassAccess(final Firestore db, final User currentUser, final String courseClassId) throws Exception {
        if (SessionUtils.isAdmin(currentUser)) {
            return;
        }
        DocumentSnapshot classDoc = FirestoreUtils.getFirstOrNull(
                db.collection(AppConstants.COLLECTION_CLASSES)
                        .whereEqualTo("courseClassId", courseClassId)
                        .whereEqualTo("teacherId", currentUser.getPersonid())
        );
        if (classDoc == null) {
            throw new SecurityException("Bạn không có quyền với lớp học phần này.");
        }
    }

    private void handleMobileAttendance(final HttpServletRequest req, final HttpServletResponse resp, final User currentUser, String rawCode) throws Exception {
        if (!SessionUtils.isStudent(currentUser)) {
            forwardMobileResult(req, resp, "error", "Chỉ sinh viên mới có thể xác nhận điểm danh.", null, null);
            return;
        }

        final Firestore db = FirebaseInitializer.getFirestore();
        String cleanCode = TextUtils.trimToEmpty(rawCode);
        if (cleanCode.contains("code=")) {
            cleanCode = cleanCode.substring(cleanCode.indexOf("code=") + 5);
            if (cleanCode.contains("&")) {
                cleanCode = cleanCode.substring(0, cleanCode.indexOf("&"));
            }
        }

        List<QueryDocumentSnapshot> documents = FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_SESSIONS).whereEqualTo("qrCodeValue", cleanCode)
        );
        if (documents.isEmpty()) {
            documents = FirestoreUtils.getDocuments(
                    db.collection(AppConstants.COLLECTION_SESSIONS).whereEqualTo("previousQrCodeValue", cleanCode)
            );
            if (documents.isEmpty()) {
                forwardMobileResult(req, resp, "error", "Mã QR đã hết hạn hoặc không hợp lệ!", null, null);
                return;
            }
        }

        DocumentSnapshot sessionDoc = documents.get(0);
        String sessionId = sessionDoc.getId();
        String courseClassId = sessionDoc.getString("courseClassId");

        if (!AppConstants.STATUS_OPEN.equals(sessionDoc.getString("status"))) {
            forwardMobileResult(req, resp, "error", "Phiên điểm danh này đã đóng!", sessionDoc, null);
            return;
        }

        Timestamp endTime = sessionDoc.getTimestamp("endTime");
        if (endTime != null && endTime.toDate().getTime() < System.currentTimeMillis()) {
            db.collection(AppConstants.COLLECTION_SESSIONS).document(sessionId)
                    .update("status", AppConstants.STATUS_EXPIRED).get();
            forwardMobileResult(req, resp, "error", "Mã QR đã hết thời gian cho phép!", sessionDoc, null);
            return;
        }

        if (FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_CLASS_MEMBERS)
                        .whereEqualTo("courseClassId", courseClassId)
                        .whereEqualTo("studentId", currentUser.getPersonid())).isEmpty()) {
            forwardMobileResult(req, resp, "error", "Bạn không có tên trong danh sách lớp học phần này!", sessionDoc, null);
            return;
        }

        // --- LỚP BẢO MẬT 1: ĐỊNH VỊ GPS SINH VIÊN ---
        if (!verifyLocation(req, resp, sessionDoc, cleanCode)) {
            return;
        }

        // --- LỚP BẢO MẬT 2: KHÓA THIẾT BỊ ---
        String deviceCookieName = "attend_device_" + sessionId;
        if (!verifyDeviceCookie(req, resp, sessionDoc, sessionId, currentUser.getPersonid())) {
            return;
        }

        String attendanceId = courseClassId + "_" + sessionId + "_" + currentUser.getPersonid();
        DocumentSnapshot existingAtt = db.collection(AppConstants.COLLECTION_ATTENDANCES).document(attendanceId).get().get();
        if (existingAtt.exists()) {
            String existingStatus = existingAtt.getString("status");
            if (AppConstants.STATUS_PRESENT.equalsIgnoreCase(existingStatus) || "Có mặt".equals(existingStatus)) {
                Timestamp existingTime = existingAtt.getTimestamp("timestamp");
                forwardMobileResult(req, resp, "warning",
                        "Bạn đã điểm danh thành công cho buổi học này trước đó rồi!",
                        sessionDoc,
                        existingTime == null ? null : existingTime.toDate());
                return;
            }
        }

        // Lưu Cookie đánh dấu thiết bị này đã điểm danh (tồn tại 2 tiếng)
        Cookie deviceCookie = new Cookie(deviceCookieName, currentUser.getPersonid());
        deviceCookie.setMaxAge(60 * 60 * 2); 
        deviceCookie.setPath("/");
        resp.addCookie(deviceCookie);

        Map<String, Object> attendanceData = new HashMap<>();
        attendanceData.put("classId", courseClassId);
        attendanceData.put("sessionId", sessionId);
        attendanceData.put("studentId", currentUser.getPersonid());
        attendanceData.put("studentName", currentUser.getFullname());
        attendanceData.put("timestamp", Timestamp.now());
        attendanceData.put("status", AppConstants.STATUS_PRESENT);
        db.collection(AppConstants.COLLECTION_ATTENDANCES).document(attendanceId).set(attendanceData).get();

        forwardMobileResult(req, resp, "success",
                "Điểm danh thành công " + sessionDoc.getString("sessionName") + "!",
                sessionDoc,
                Timestamp.now().toDate());
    }

    private void forwardMobileResult(final HttpServletRequest req, final HttpServletResponse resp, final String status, final String message,
                                     DocumentSnapshot sessionDoc, Date checkInTime) throws Exception {
        req.setAttribute("status", status);
        req.setAttribute("message", message);
        if (sessionDoc != null) {
            req.setAttribute("sessionInfo", sessionDoc.getData());
        }
        req.setAttribute("checkInTime", checkInTime);
        if (checkInTime != null) {
            req.setAttribute("checkInDisplay", new SimpleDateFormat("HH:mm:ss dd/MM").format(checkInTime));
        } else {
            req.setAttribute("checkInDisplay", new SimpleDateFormat("HH:mm:ss dd/MM").format(new Date()));
        }
        req.getRequestDispatcher("/jsp/MobileAttendanceResult.jsp").forward(req, resp);
    }

    private boolean verifyLocation(final HttpServletRequest req, final HttpServletResponse resp, final DocumentSnapshot sessionDoc, final String cleanCode) throws Exception {
        Double sessionLat = sessionDoc.getDouble("latitude");
        Double sessionLng = sessionDoc.getDouble("longitude");

        if (sessionLat == null || sessionLng == null) {
            return true;
        }

        LocationPoint studentLocation = extractStudentLocation(req);
        if (studentLocation == null) {
            sendGpsRequestPage(req, resp, cleanCode);
            return false;
        }

        try {
            double sessionRadius = resolveSessionRadius(sessionDoc);
            double teacherAccuracy = resolveAccuracy(sessionDoc.getDouble("locationAccuracy"));
            double studentAccuracy = studentLocation.accuracy;
            if (studentAccuracy > MAX_ACCEPTABLE_STUDENT_ACCURACY_METERS) {
                forwardMobileResult(req, resp, "error",
                        String.format("GPS cua ban dang sai so qua lon (%dm). Vui long dung lai o vi tri thoang hon, bat GPS chinh xac cao roi thu lai.",
                                Math.round(studentAccuracy)),
                        sessionDoc, null);
                return false;
            }

            double distance = calculateDistance(sessionLat, sessionLng, studentLocation.latitude, studentLocation.longitude);
            double studentAcc = studentAccuracy;

            // Bù trừ sai số: Nới lỏng bán kính thêm một khoảng bằng sai số của thiết bị (tối đa cho phép bù trừ 100 mét)
            double allowedRadius = sessionRadius
                    + Math.min(teacherAccuracy, MAX_LOCATION_COMPENSATION_METERS)
                    + Math.min(studentAccuracy, MAX_LOCATION_COMPENSATION_METERS);
            if (distance > allowedRadius) {
                String msg = String.format("Bạn đang ở cách lớp học %d mét (Cho phép %dm). Sai số GPS máy bạn là %dm. Vui lòng di chuyển ra khu vực thoáng hơn rồi thử lại để hệ thống định vị chính xác hơn.",
                        Math.round(distance), Math.round(sessionRadius), Math.round(studentAcc));
                forwardMobileResult(req, resp, "error", "Vị trí không hợp lệ: " + msg, sessionDoc, null);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            forwardMobileResult(req, resp, "error", "Lỗi xác định tọa độ. Vui lòng thử lại!", sessionDoc, null);
            return false;
        }
    }

    private void applySessionLocation(final Map<String, Object> updates, final String latStr, final String lngStr,
                                      final String accuracyStr, final String radiusStr) {
        if (TextUtils.trimToNull(latStr) == null || TextUtils.trimToNull(lngStr) == null) {
            return;
        }

        try {
            updates.put("latitude", Double.parseDouble(latStr));
            updates.put("longitude", Double.parseDouble(lngStr));
            updates.put("radius", parseRadius(radiusStr));
            updates.put("locationAccuracy", parseAccuracy(accuracyStr));
        } catch (NumberFormatException ignored) {
        }
    }

    private LocationPoint extractStudentLocation(final HttpServletRequest req) {
        String latStr = TextUtils.trimToNull(req.getParameter("lat"));
        String lngStr = TextUtils.trimToNull(req.getParameter("lng"));
        if (latStr == null || lngStr == null) {
            return null;
        }

        return new LocationPoint(
                Double.parseDouble(latStr),
                Double.parseDouble(lngStr),
                parseAccuracy(req.getParameter("acc"))
        );
    }

    private double resolveSessionRadius(final DocumentSnapshot sessionDoc) {
        Double radius = sessionDoc.getDouble("radius");
        return radius != null && radius > 0 ? radius : DEFAULT_SESSION_RADIUS_METERS;
    }

    private double parseRadius(final String radiusStr) {
        int radius = ServletUtils.parseIntOrDefault(radiusStr, (int) DEFAULT_SESSION_RADIUS_METERS);
        return radius > 0 ? radius : DEFAULT_SESSION_RADIUS_METERS;
    }

    private double parseAccuracy(final String accuracyStr) {
        if (TextUtils.trimToNull(accuracyStr) == null) {
            return DEFAULT_LOCATION_ACCURACY_METERS;
        }
        return resolveAccuracy(Double.parseDouble(accuracyStr));
    }

    private double resolveAccuracy(final Double accuracy) {
        if (accuracy == null || accuracy.isNaN() || accuracy < 0) {
            return DEFAULT_LOCATION_ACCURACY_METERS;
        }
        return accuracy;
    }

    private String buildLocationRejectedMessage(final double distance, final double sessionRadius,
                                                final double teacherAccuracy, final double studentAccuracy,
                                                final double allowedRadius) {
        String teacherWarning = teacherAccuracy > MAX_ACCEPTABLE_TEACHER_ACCURACY_METERS
                ? " Tọa độ mở buổi của giảng viên đang có sai số cao, nên mở lại buổi ở vị trí GPS ổn định hơn."
                : "";
        return String.format(
                "Vị trí không hợp lệ: bạn cách tâm điểm danh %dm, ngưỡng hợp lệ hiện tại là %dm (bán kính lớp %dm, sai số GV %dm, sai số SV %dm).%s",
                Math.round(distance),
                Math.round(allowedRadius),
                Math.round(sessionRadius),
                Math.round(teacherAccuracy),
                Math.round(studentAccuracy),
                teacherWarning
        );
    }

    private void sendGpsRequestPage(final HttpServletRequest req, final HttpServletResponse resp, final String cleanCode) throws IOException {
        String exactUrl = req.getRequestURL().toString() + "?action=mobile_scan&code=" + cleanCode;
        resp.setContentType("text/html; charset=UTF-8");
        resp.getWriter().write(getGpsRequestHtml(exactUrl));
    }

    private String getGpsRequestHtml(final String exactUrl) {
        return GPS_REQUEST_HTML_TEMPLATE.replace("{{TARGET_URL}}", exactUrl);
    }

    private boolean verifyDeviceCookie(final HttpServletRequest req, final HttpServletResponse resp, final DocumentSnapshot sessionDoc, final String sessionId, final String studentId) throws Exception {
        Cookie[] cookies = req.getCookies();
        String deviceCookieName = "attend_device_" + sessionId;
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (deviceCookieName.equals(c.getName())) {
                    String previousStudentId = c.getValue();
                    if (!previousStudentId.equals(studentId)) {
                        forwardMobileResult(req, resp, "error", "Lỗi gian lận: Thiết bị điện thoại này đã được sử dụng để điểm danh cho một người khác!", sessionDoc, null);
                        return false;
                    }
                }
            }
        }
        return true;
    }

    // Hàm tính khoảng cách giữa 2 tọa độ GPS (Công thức Haversine)
    private double calculateDistance(final double lat1, final double lon1, final double lat2, final double lon2) {
        final int R = 6371; // Bán kính trái đất (km)
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c * 1000; // Đổi ra mét
    }
    private static final class LocationPoint {
        private final double latitude;
        private final double longitude;
        private final double accuracy;

        private LocationPoint(final double latitude, final double longitude, final double accuracy) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.accuracy = accuracy;
        }
    }
}

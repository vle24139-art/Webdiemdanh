package listener;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import firebase.FirebaseInitializer;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import service.StudentAbsenceReport;
import service.StudentAbsenceReportRow;
import service.StudentAbsenceReportService;
import util.AppConstants;
import util.EmailUtil;
import util.TextUtils;

import java.text.DecimalFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@WebListener
public class DailyNotificationListener implements ServletContextListener {
    private static final ZoneId ZONE_ID = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final int DEFAULT_HOUR = 22;
    private static final int DEFAULT_MINUTE = 0;
    private static final DecimalFormat RATE_FORMAT = new DecimalFormat("0.#");

    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        scheduler = Executors.newSingleThreadScheduledExecutor();

        boolean testMode = Boolean.parseBoolean(System.getenv().getOrDefault("APP_MAIL_TEST_MODE", "true"));
        long initialDelayMs;
        long periodMs;

        if (testMode) {
            initialDelayMs = 10_000L;
            periodMs = TimeUnit.DAYS.toMillis(1);
        } else {
            ZonedDateTime now = ZonedDateTime.now(ZONE_ID);
            ZonedDateTime target = now.with(LocalTime.of(DEFAULT_HOUR, DEFAULT_MINUTE));
            if (now.compareTo(target) > 0) {
                target = target.plusDays(1);
            }
            initialDelayMs = Duration.between(now, target).toMillis();
            periodMs = TimeUnit.DAYS.toMillis(1);
        }

        System.out.println("==================================================");
        System.out.println("[SCHEDULER] Bộ gửi email cảnh báo nghỉ học đã kích hoạt.");
        System.out.println("==================================================");
        scheduler.scheduleAtFixedRate(this::processAndSendDailyEmails, initialDelayMs, periodMs, TimeUnit.MILLISECONDS);
    }

    private void processAndSendDailyEmails() {
        System.out.println("[SCHEDULER] Bắt đầu quét dữ liệu và gửi email cảnh báo nghỉ học...");
        try {
            Firestore db = FirebaseInitializer.getFirestore();
            StudentAbsenceReportService reportService = new StudentAbsenceReportService(db);
            LocalDate today = LocalDate.now(ZONE_ID);
            String todayDisplay = today.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            for (QueryDocumentSnapshot student : db.collection(AppConstants.COLLECTION_USERS)
                    .whereEqualTo("role", AppConstants.ROLE_STUDENT).get().get().getDocuments()) {
                String studentId = TextUtils.trimToNull(student.getString("personid"));
                String studentName = TextUtils.trimToEmpty(student.getString("fullname"));
                String studentEmail = TextUtils.trimToNull(student.getString("email"));
                if (studentId == null || studentEmail == null) {
                    continue;
                }

                StudentAbsenceReport report = reportService.buildReport(studentId);
                if (report.getRows().isEmpty()) {
                    continue;
                }

                String subjectPrefix = report.hasOverLimitWarnings()
                        ? "[CẢNH BÁO NGHỈ HỌC QUÁ MỨC]"
                        : (report.hasWarnings() ? "[Cảnh báo nghỉ học]" : "[Báo cáo chuyên cần]");
                String subject = subjectPrefix + " " + studentName + " - " + todayDisplay;
                String htmlContent = buildEmailContent(studentEmail, todayDisplay, studentName, studentId, report);

                EmailUtil.sendHtmlEmail(studentEmail, subject, htmlContent);
            }
            System.out.println("[SCHEDULER] Gửi email cảnh báo hoàn tất.");
        } catch (Exception e) {
            System.err.println("[SCHEDULER] Lỗi khi gửi email cảnh báo nghỉ học:");
            e.printStackTrace();
        }
    }

    private String buildEmailContent(String originalRecipient, String todayDisplay, String studentName,
                                     String studentId, StudentAbsenceReport report) {
        StringBuilder rowsHtml = new StringBuilder();
        for (StudentAbsenceReportRow row : report.getRows()) {
            String badgeColor = row.isOverLimit() ? "#dc2626" : (row.hasAbsenceWarning() ? "#d97706" : "#16a34a");
            String badgeText = row.isOverLimit()
                    ? "Vượt ngưỡng 20%"
                    : (row.hasAbsenceWarning() ? "Cần chú ý" : "Ổn định");
            rowsHtml.append("<tr>")
                    .append("<td style=\"padding:12px;border-bottom:1px solid #e5e7eb;\"><b>")
                    .append(escapeHtml(row.getCourseClassId()))
                    .append("</b><br><span style=\"color:#6b7280;font-size:12px;\">")
                    .append(escapeHtml(row.getCourseName()))
                    .append("</span></td>")
                    .append("<td style=\"padding:12px;border-bottom:1px solid #e5e7eb;text-align:center;\">")
                    .append(row.getAbsentCount()).append(" / ").append(row.getTotalSessions())
                    .append("</td>")
                    .append("<td style=\"padding:12px;border-bottom:1px solid #e5e7eb;text-align:center;font-weight:700;color:")
                    .append(badgeColor).append(";\">")
                    .append(formatRate(row.getAbsentRate())).append("%</td>")
                    .append("<td style=\"padding:12px;border-bottom:1px solid #e5e7eb;text-align:center;\">")
                    .append(row.getPresentCount()).append(" có mặt / ")
                    .append(row.getConductedSessions()).append(" buổi đã học")
                    .append("</td>")
                    .append("<td style=\"padding:12px;border-bottom:1px solid #e5e7eb;text-align:center;\">")
                    .append("<span style=\"display:inline-block;padding:4px 8px;border-radius:999px;background:")
                    .append(badgeColor).append(";color:white;font-size:12px;font-weight:700;\">")
                    .append(badgeText)
                    .append("</span></td>")
                    .append("</tr>");
        }

        String headline = report.hasWarnings()
                ? "Hệ thống phát hiện sinh viên có buổi nghỉ học cần theo dõi."
                : "Hiện tại chưa có cảnh báo nghỉ học.";

        return "<div style=\"font-family:Arial,sans-serif;max-width:760px;margin:auto;border:1px solid #e5e7eb;border-radius:10px;overflow:hidden;color:#111827;\">"
                + buildDemoBanner(originalRecipient)
                + "<div style=\"background:#1e40af;color:white;padding:22px;text-align:center;\">"
                + "<h2 style=\"margin:0;font-size:22px;\">BÁO CÁO CẢNH BÁO NGHỈ HỌC</h2>"
                + "<p style=\"margin:6px 0 0 0;opacity:.9;\">Cập nhật ngày " + todayDisplay + "</p>"
                + "</div>"
                + "<div style=\"padding:22px;\">"
                + "<p>Xin chào <b>" + escapeHtml(studentName) + "</b> (MSSV: <b>" + escapeHtml(studentId) + "</b>),</p>"
                + "<p style=\"font-size:15px;\">" + headline + "</p>"
                + "<div style=\"background:#fff7ed;border:1px solid #fed7aa;border-radius:10px;padding:14px;margin:16px 0;color:#9a3412;\">"
                + "</div>"
                + "<table style=\"width:100%;border-collapse:collapse;border:1px solid #e5e7eb;border-radius:8px;overflow:hidden;\">"
                + "<thead><tr style=\"background:#f3f4f6;color:#374151;font-size:13px;\">"
                + "<th style=\"padding:12px;text-align:left;\">Lớp học phần</th>"
                + "<th style=\"padding:12px;text-align:center;\">Đã nghỉ / Tổng buổi</th>"
                + "<th style=\"padding:12px;text-align:center;\">Tỷ lệ nghỉ</th>"
                + "<th style=\"padding:12px;text-align:center;\">Tiến độ học</th>"
                + "<th style=\"padding:12px;text-align:center;\">Cảnh báo</th>"
                + "</tr></thead><tbody>"
                + rowsHtml
                + "</tbody></table>"
                + "</div>"
                + "<div style=\"background:#f9fafb;padding:15px;text-align:center;font-size:12px;color:#6b7280;border-top:1px solid #e5e7eb;\">"
                + "Email tự động từ hệ thống quản lý điểm danh."
                + "</div>"
                + "</div>";
    }

    private String buildDemoBanner(String originalRecipient) {
        if (!EmailUtil.isDemoMode()) {
            return "";
        }
        return "<div style=\"background:#fff3cd;color:#856404;padding:14px;border-bottom:1px solid #ffeeba;font-size:13px;\">"
                + "<b>[DEMO MODE]</b><br>Thư gốc dành cho: <b>"
                + escapeHtml(originalRecipient)
                + "</b></div>";
    }

    private String formatRate(double value) {
        return RATE_FORMAT.format(value);
    }

    private String escapeHtml(String value) {
        return TextUtils.trimToEmpty(value)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null) {
            scheduler.shutdownNow();
            System.out.println("[SCHEDULER] Đã tắt an toàn.");
        }
    }
}

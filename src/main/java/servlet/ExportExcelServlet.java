package servlet;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import firebase.FirebaseInitializer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import service.AttendanceReportRow;
import service.AttendanceReportService;
import service.ClassAttendanceReport;
import util.AppConstants;
import util.FirestoreUtils;
import util.SessionUtils;
import util.TextUtils;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "ExportExcelServlet", urlPatterns = {"/ExportExcelServlet"})
public class ExportExcelServlet extends HttpServlet {
    @Override
    protected void doGet(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtils.requireTeacherOrAdmin(req, resp)) {
            return;
        }

        User currentUser = SessionUtils.getCurrentUser(req);
        String courseClassId = TextUtils.trimToNull(req.getParameter("classId"));
        if (courseClassId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thiếu mã lớp học phần!");
            return;
        }

        String credits = TextUtils.trimToEmpty(req.getParameter("credits"));
        if (credits.isEmpty()) {
            credits = "3";
        }

        String courseCode = TextUtils.trimToEmpty(req.getParameter("courseCode"));
        if (courseCode.isEmpty()) {
            courseCode = "........";
        }

        String requestedTeacherName = TextUtils.trimToEmpty(req.getParameter("teacherName"));

        try {
            Firestore db = FirebaseInitializer.getFirestore();
            enforceClassAccess(db, currentUser, courseClassId);

            DocumentSnapshot classDoc = FirestoreUtils.getFirstOrNull(
                    db.collection(AppConstants.COLLECTION_CLASSES).whereEqualTo("courseClassId", courseClassId)
            );
            if (classDoc == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy lớp học phần.");
                return;
            }

            String databaseTeacherName = classDoc.getString("teacherName");
            String finalTeacherName = requestedTeacherName.isEmpty()
                    ? (TextUtils.trimToEmpty(databaseTeacherName).isEmpty() ? currentUser.getFullname() : databaseTeacherName)
                    : requestedTeacherName;

            ClassAttendanceReport report = new AttendanceReportService(db).buildClassReport(courseClassId);
            writeWorkbook(resp, report, courseCode, credits, finalTeacherName);
        } catch (SecurityException ex) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, ex.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi tạo Excel: " + e.getMessage());
        }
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
            throw new SecurityException("Bạn không có quyền xuất báo cáo của lớp học phần này.");
        }
    }

    private Map<String, CellStyle> createCellStyles(final Workbook workbook) {
        final Map<String, CellStyle> styles = new HashMap<>();

        final Font departmentFont = workbook.createFont();
        departmentFont.setBold(true);
        departmentFont.setFontHeightInPoints((short) 11);
        final CellStyle departmentStyle = workbook.createCellStyle();
        departmentStyle.setFont(departmentFont);
        styles.put("department", departmentStyle);

        final Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);
        final CellStyle titleStyle = workbook.createCellStyle();
        titleStyle.setFont(titleFont);
        titleStyle.setAlignment(HorizontalAlignment.CENTER);
        titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        titleStyle.setWrapText(true);
        styles.put("title", titleStyle);

        final Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 11);
        final CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setWrapText(true);
        styles.put("header", headerStyle);

        final CellStyle borderStyle = workbook.createCellStyle();
        borderStyle.setBorderBottom(BorderStyle.THIN);
        borderStyle.setBorderTop(BorderStyle.THIN);
        borderStyle.setBorderLeft(BorderStyle.THIN);
        borderStyle.setBorderRight(BorderStyle.THIN);
        styles.put("border", borderStyle);

        final CellStyle borderLeftStyle = workbook.createCellStyle();
        borderLeftStyle.cloneStyleFrom(borderStyle);
        borderLeftStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        styles.put("border_left", borderLeftStyle);

        final CellStyle borderCenterStyle = workbook.createCellStyle();
        borderCenterStyle.cloneStyleFrom(borderStyle);
        borderCenterStyle.setAlignment(HorizontalAlignment.CENTER);
        borderCenterStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        styles.put("border_center", borderCenterStyle);

        return styles;
    }

    private void writeWorkbook(final HttpServletResponse resp, final ClassAttendanceReport report, final String courseCode,
                               final String credits, final String finalTeacherName) throws Exception {
        try (Workbook workbook = new XSSFWorkbook()) {
            final Map<String, CellStyle> styles = createCellStyles(workbook);

            buildIneligibleSheet(workbook, report, courseCode, credits, finalTeacherName, styles);
            buildExamSheet(workbook, report, courseCode, credits, finalTeacherName, styles);
            buildMinutesSheet(workbook, report, courseCode, credits, finalTeacherName, styles);

            String safeFileName = URLEncoder.encode("PhieuDiemQuaTrinh_" + report.getCourseClassId() + ".xlsx", "UTF-8").replace("+", "%20");
            resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            resp.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + safeFileName);
            workbook.write(resp.getOutputStream());
        }
    }

    private void buildIneligibleSheet(final Workbook workbook, final ClassAttendanceReport report, final String courseCode, final String credits,
                                      final String teacherName, final Map<String, CellStyle> styles) {
        Sheet sheet = workbook.createSheet("DS_Ko_Du_DK");
        sheet.setColumnWidth(0, 1500);
        sheet.setColumnWidth(1, 4000);
        sheet.setColumnWidth(2, 6500);
        sheet.setColumnWidth(3, 3000);
        sheet.setColumnWidth(4, 3500);
        sheet.setColumnWidth(5, 3000);
        sheet.setColumnWidth(6, 4500);

        sheet.createRow(0).createCell(0).setCellValue("KHOA CÔNG NGHỆ THÔNG TIN");
        sheet.getRow(0).getCell(0).setCellStyle(styles.get("department"));
        Row titleRow = sheet.createRow(2);
        titleRow.setHeight((short) 800);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("DANH SÁCH SINH VIÊN\nKHÔNG ĐỦ ĐIỀU KIỆN DỰ THI KẾT THÚC HỌC PHẦN");
        titleCell.setCellStyle(styles.get("title"));
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 6));

        fillCourseHeader(sheet, report, courseCode, credits, teacherName);

        Row headerRow = sheet.createRow(9);
        headerRow.setHeight((short) 600);
        String[] headers = {"TT", "Mã SV", "Họ và tên", "Số tiết\nđã học", "Vắng mặt\n(Số tiết)", "Tỷ lệ vắng\n(%)", "Ghi chú"};
        for (int index = 0; index < headers.length; index++) {
            Cell cell = headerRow.createCell(index);
            cell.setCellValue(headers[index]);
            cell.setCellStyle(styles.get("header"));
        }

        int rowIndex = 10;
        int stt = 1;
        for (AttendanceReportRow row : report.getRows()) {
            if (row.isEligible()) {
                continue;
            }
            Row dataRow = sheet.createRow(rowIndex++);
            dataRow.createCell(0).setCellValue(stt++);
            dataRow.createCell(1).setCellValue(row.getStudentId());
            dataRow.createCell(2).setCellValue(row.getStudentName());
            dataRow.createCell(3).setCellValue(report.getTotalSessions());
            dataRow.createCell(4).setCellValue(row.getAbsentCount());
            dataRow.createCell(5).setCellValue(row.getAbsentRate() + "%");
            dataRow.createCell(6).setCellValue("Vắng quá 20%");
            for (int cellIndex = 0; cellIndex < 7; cellIndex++) {
                dataRow.getCell(cellIndex).setCellStyle((cellIndex == 2 || cellIndex == 6) ? styles.get("border_left") : styles.get("border_center"));
            }
        }
    }

    private void buildExamSheet(final Workbook workbook, final ClassAttendanceReport report, final String courseCode, final String credits,
                                final String teacherName, final Map<String, CellStyle> styles) {
        Sheet sheet = workbook.createSheet("Danh_Sach_KT");
        sheet.setColumnWidth(0, 1500);
        sheet.setColumnWidth(1, 4000);
        sheet.setColumnWidth(2, 6500);
        sheet.setColumnWidth(3, 3000);
        sheet.setColumnWidth(4, 5000);
        sheet.setColumnWidth(5, 4500);

        sheet.createRow(0).createCell(0).setCellValue("KHOA CÔNG NGHỆ THÔNG TIN");
        sheet.getRow(0).getCell(0).setCellStyle(styles.get("department"));
        Row titleRow = sheet.createRow(2);
        titleRow.setHeight((short) 800);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("DANH SÁCH\nKIỂM TRA");
        titleCell.setCellStyle(styles.get("title"));
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 5));

        fillCourseHeader(sheet, report, courseCode, credits, teacherName);

        Row headerRow = sheet.createRow(9);
        headerRow.setHeight((short) 400);
        String[] headers = {"TT", "Mã SV", "Họ và tên", "Mã đề", "Chữ ký của SV", "Ghi chú"};
        for (int index = 0; index < headers.length; index++) {
            Cell cell = headerRow.createCell(index);
            cell.setCellValue(headers[index]);
            cell.setCellStyle(styles.get("header"));
        }

        int rowIndex = 10;
        int stt = 1;
        for (AttendanceReportRow row : report.getRows()) {
            if (!row.isEligible()) {
                continue;
            }
            Row dataRow = sheet.createRow(rowIndex++);
            dataRow.createCell(0).setCellValue(stt++);
            dataRow.createCell(1).setCellValue(row.getStudentId());
            dataRow.createCell(2).setCellValue(row.getStudentName());
            dataRow.createCell(3).setCellValue("");
            dataRow.createCell(4).setCellValue("");
            dataRow.createCell(5).setCellValue("");
            for (int cellIndex = 0; cellIndex < 6; cellIndex++) {
                dataRow.getCell(cellIndex).setCellStyle(cellIndex == 2 ? styles.get("border_left") : styles.get("border_center"));
            }
        }
    }

    private void buildMinutesSheet(final Workbook workbook, final ClassAttendanceReport report, final String courseCode, final String credits,
                                   final String teacherName, final Map<String, CellStyle> styles) {
        Sheet sheet = workbook.createSheet("Bien_Ban_KT");
        sheet.setColumnWidth(0, 2000);
        sheet.setColumnWidth(1, 7000);
        sheet.setColumnWidth(2, 4500);
        sheet.setColumnWidth(3, 4500);

        sheet.createRow(0).createCell(0).setCellValue("KHOA CÔNG NGHỆ THÔNG TIN");
        sheet.getRow(0).getCell(0).setCellStyle(styles.get("department"));
        Row titleRow = sheet.createRow(2);
        titleRow.setHeight((short) 800);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("BIÊN BẢN\nKIỂM TRA");
        titleCell.setCellStyle(styles.get("title"));
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 3));

        fillCourseHeader(sheet, report, courseCode, credits, teacherName);

        sheet.createRow(10).createCell(0).setCellValue("- Tổng số SV theo danh sách: " + report.getRows().size());
        sheet.createRow(11).createCell(0).setCellValue("- Số SV không đủ điều kiện: " + report.getBannedCount());
        sheet.createRow(12).createCell(0).setCellValue("- Số SV đủ điều kiện dự thi: " + report.getEligibleCount());
        sheet.createRow(13).createCell(0).setCellValue("- Số có mặt: ..........................................");

        sheet.createRow(15).createCell(0).setCellValue("- SV vắng mặt:");
        Row headerRow = sheet.createRow(16);
        headerRow.setHeight((short) 400);
        String[] headers = {"TT", "Họ, tên SV", "Nghỉ có phép", "Nghỉ không phép"};
        for (int index = 0; index < headers.length; index++) {
            Cell cell = headerRow.createCell(index);
            cell.setCellValue(headers[index]);
            cell.setCellStyle(styles.get("header"));
        }

        for (int rowIndex = 17; rowIndex <= 21; rowIndex++) {
            Row emptyRow = sheet.createRow(rowIndex);
            for (int cellIndex = 0; cellIndex < 4; cellIndex++) {
                Cell emptyCell = emptyRow.createCell(cellIndex);
                emptyCell.setCellValue("");
                emptyCell.setCellStyle(styles.get("border"));
            }
        }
    }

    private void fillCourseHeader(final Sheet sheet, final ClassAttendanceReport report, final String courseCode, final String credits, final String teacherName) {
        sheet.createRow(5).createCell(0).setCellValue("Tên học phần: " + report.getCourseName());
        sheet.createRow(6).createCell(0).setCellValue("Mã HP: " + courseCode + "  Số TC: " + credits);
        sheet.createRow(7).createCell(0).setCellValue("Lớp: " + report.getCourseClassId());
        sheet.createRow(8).createCell(0).setCellValue("CB giảng dạy: " + teacherName);
    }
}

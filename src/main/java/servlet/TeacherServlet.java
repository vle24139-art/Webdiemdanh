package servlet;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import firebase.FirebaseInitializer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import model.Teacher;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import util.AppConstants;
import util.FirestoreUtils;
import util.PasswordUtil;
import util.ServletUtils;
import util.SessionUtils;
import util.TextUtils;

import java.io.IOException;
import java.io.InputStream;
import java.text.Collator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet(name = "TeacherServlet", urlPatterns = {"/TeacherServlet"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 1024 * 1024 * 10,
        maxRequestSize = 1024 * 1024 * 100
)
public class TeacherServlet extends HttpServlet {
    @Override
    protected void doGet(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtils.requireAdmin(req, resp)) {
            return;
        }

        ServletUtils.disableCache(resp);

        try {
            final Firestore db = FirebaseInitializer.getFirestore();
            final String action = TextUtils.trimToNull(req.getParameter("action"));
            final String id = TextUtils.trimToNull(req.getParameter("id"));

            if ("delete".equals(action) && id != null) {
                db.collection(AppConstants.COLLECTION_TEACHERS).document(id).delete().get();
                ServletUtils.setSessionMessage(req, "Đã xóa giảng viên thành công!");
                ServletUtils.redirect(resp, req, "/TeacherServlet");
                return;
            }

            if ("edit".equals(action) && id != null) {
                DocumentSnapshot document = db.collection(AppConstants.COLLECTION_TEACHERS).document(id).get().get();
                if (document.exists()) {
                    Teacher teacher = document.toObject(Teacher.class);
                    teacher.setId(document.getId());
                    req.setAttribute("teacher", teacher);
                }
            }

            final List<Teacher> teachers = loadAllTeachers(db);
            populateListView(req, teachers);
            req.getRequestDispatcher("/jsp/TeacherManagement.jsp").forward(req, resp);
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("message", "Lỗi: " + e.getMessage());
            req.getRequestDispatcher("/jsp/TeacherManagement.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtils.requireAdmin(req, resp)) {
            return;
        }

        req.setCharacterEncoding("UTF-8");

        try {
            final Firestore db = FirebaseInitializer.getFirestore();
            String action = TextUtils.trimToEmpty(req.getParameter("action"));
            if ("import_excel".equals(action)) {
                importFromExcel(req, db);
                ServletUtils.redirect(resp, req, "/TeacherServlet");
                return;
            }

            saveTeacher(req, db);
        } catch (Exception e) {
            e.printStackTrace();
            ServletUtils.setSessionMessage(req, "Lỗi xử lý: " + e.getMessage());
        }

        ServletUtils.redirect(resp, req, "/TeacherServlet");
    }

    private List<Teacher> loadAllTeachers(final Firestore db) throws Exception {
        List<Teacher> teachers = new ArrayList<>();
        for (QueryDocumentSnapshot document : FirestoreUtils.getDocuments(db.collection(AppConstants.COLLECTION_TEACHERS))) {
            Teacher teacher = document.toObject(Teacher.class);
            teacher.setId(document.getId());
            teachers.add(teacher);
        }
        return teachers;
    }

    private void populateListView(final HttpServletRequest req, final List<Teacher> teachers) {
        final String search = TextUtils.trimToEmpty(req.getParameter("search"));
        final String filterFaculty = TextUtils.trimToEmpty(req.getParameter("filterFaculty"));
        final String searchId = TextUtils.normalizeSearch(TextUtils.extractCodePrefix(search));
        final String keyword = TextUtils.normalizeSearch(search);

        final Collator collator = Collator.getInstance(new Locale("vi", "VN"));
        final List<Teacher> filtered = teachers.stream()
                .filter(teacher -> filterFaculty.isEmpty()
                        || filterFaculty.equalsIgnoreCase(TextUtils.trimToEmpty(teacher.getFaculty())))
                .filter(teacher -> matchesTeacherSearch(teacher, searchId, keyword))
                .sorted((left, right) -> {
                    String leftName = TextUtils.trimToEmpty(left.getFullname());
                    String rightName = TextUtils.trimToEmpty(right.getFullname());
                    int result = collator.compare(TextUtils.getGivenName(leftName), TextUtils.getGivenName(rightName));
                    return result != 0 ? result : collator.compare(leftName, rightName);
                })
                .collect(Collectors.toList());

        req.setAttribute("allTeachersForDropdown", new ArrayList<>(filtered));

        final int pageSize = AppConstants.DEFAULT_PAGE_SIZE;
        final int totalRecords = filtered.size();
        final int totalPages = (int) Math.ceil((double) totalRecords / pageSize);
        int currentPage = Math.max(1, ServletUtils.parseIntOrDefault(req.getParameter("page"), 1));
        if (totalPages > 0) {
            currentPage = Math.min(currentPage, totalPages);
        }

        int startIndex = (currentPage - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalRecords);
        final List<Teacher> paginated = startIndex < totalRecords ? filtered.subList(startIndex, endIndex) : new ArrayList<>();

        req.setAttribute("teachers", paginated);
        req.setAttribute("currentPage", currentPage);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("totalRecords", totalRecords);
        req.setAttribute("currentFaculty", filterFaculty);
        req.setAttribute("currentSearch", search);
    }

    private boolean matchesTeacherSearch(final Teacher teacher, final String searchId, final String keyword) {
        if (keyword.isEmpty()) {
            return true;
        }
        String normalizedName = TextUtils.normalizeSearch(teacher.getFullname());
        String normalizedId = TextUtils.normalizeSearch(teacher.getPersonid());
        return normalizedId.contains(searchId) || normalizedId.contains(keyword) || normalizedName.contains(keyword);
    }

    private void importFromExcel(final HttpServletRequest req, final Firestore db) throws Exception {
        final Part filePart = req.getPart("excelFile");
        if (filePart == null || filePart.getSize() == 0) {
            ServletUtils.setSessionMessage(req, "Lỗi: Không tìm thấy file upload!");
            return;
        }

        final List<FirestoreUtils.BatchOperation> operations = new ArrayList<>();
        int count = 0;

        try (InputStream fileContent = filePart.getInputStream(); Workbook workbook = new XSSFWorkbook(fileContent)) {
            final Sheet sheet = workbook.getSheetAt(0);
            final DataFormatter formatter = new DataFormatter();

            for (int index = 1; index <= sheet.getLastRowNum(); index++) {
                Row row = sheet.getRow(index);
                if (row == null) {
                    continue;
                }

                final String personid = TextUtils.trimToEmpty(formatter.formatCellValue(row.getCell(0)));
                final String fullname = TextUtils.trimToEmpty(formatter.formatCellValue(row.getCell(1)));
                if (personid.isEmpty() || fullname.isEmpty()) {
                    continue;
                }

                final Map<String, Object> data = buildTeacherPayload(
                        fullname,
                        formatter.formatCellValue(row.getCell(2)),
                        personid,
                        formatter.formatCellValue(row.getCell(3)),
                        formatter.formatCellValue(row.getCell(4))
                );
                data.put("password", PasswordUtil.hash(AppConstants.DEFAULT_PASSWORD));
                data.put(AppConstants.FIELD_MUST_CHANGE_PASSWORD, true);

                final DocumentReference documentReference = FirestoreUtils.newDocument(db.collection(AppConstants.COLLECTION_TEACHERS));
                operations.add(batch -> batch.set(documentReference, data));
                count++;
            }
        }

        FirestoreUtils.commitInChunks(db, operations);
        ServletUtils.setSessionMessage(req, "Import thành công " + count + " giảng viên từ Excel!");
    }

    private void saveTeacher(final HttpServletRequest req, final Firestore db) throws Exception {
        final String id = TextUtils.trimToNull(req.getParameter("id"));
        final String fullname = req.getParameter("fullname");
        final String email = req.getParameter("email");
        final String personid = req.getParameter("personid");
        final String faculty = req.getParameter("faculty");
        final String phoneNumber = req.getParameter("phoneNumber");

        if (isPersonIdExists(db, TextUtils.trimToEmpty(personid), id)) {
            ServletUtils.setSessionMessage(req, "Lỗi: Mã " + personid + " đã tồn tại!");
            return;
        }

        final Map<String, Object> data = buildTeacherPayload(fullname, email, personid, faculty, phoneNumber);
        if (id == null) {
            data.put("password", PasswordUtil.hash(AppConstants.DEFAULT_PASSWORD));
            data.put(AppConstants.FIELD_MUST_CHANGE_PASSWORD, true);
            db.collection(AppConstants.COLLECTION_TEACHERS).add(data).get();
            ServletUtils.setSessionMessage(req, "Thêm Giảng viên mới thành công!");
        } else {
            db.collection(AppConstants.COLLECTION_TEACHERS).document(id).update(data).get();
            ServletUtils.setSessionMessage(req, "Cập nhật thông tin thành công!");
        }
    }

    private Map<String, Object> buildTeacherPayload(final String fullname, final String email, final String personid,
                                                    final String faculty, final String phoneNumber) {
        final Map<String, Object> data = new HashMap<>();
        data.put("fullname", TextUtils.trimToEmpty(fullname));
        data.put("email", TextUtils.trimToEmpty(email));
        data.put("role", AppConstants.ROLE_TEACHER);
        data.put("personid", TextUtils.trimToEmpty(personid));
        data.put("faculty", TextUtils.trimToEmpty(faculty));
        data.put("phoneNumber", TextUtils.trimToEmpty(phoneNumber));
        return data;
    }

    private boolean isPersonIdExists(final Firestore db, final String personid, final String currentDocId) throws Exception {
        final List<QueryDocumentSnapshot> documents = FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_TEACHERS).whereEqualTo("personid", personid)
        );
        if (documents.isEmpty()) {
            return false;
        }
        if (currentDocId == null) {
            return true;
        }
        return documents.stream().anyMatch(document -> !document.getId().equals(currentDocId));
    }
}

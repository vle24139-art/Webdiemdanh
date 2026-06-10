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
import model.User;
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
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@WebServlet(name = "UserServlet", urlPatterns = {"/UserServlet"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 1024 * 1024 * 10,
        maxRequestSize = 1024 * 1024 * 100
)
public class UserServlet extends HttpServlet {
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
                db.collection(AppConstants.COLLECTION_USERS).document(id).delete().get();
                ServletUtils.setSessionMessage(req, "Đã xóa sinh viên thành công!");
                ServletUtils.redirect(resp, req, "/UserServlet");
                return;
            }

            if ("edit".equals(action) && id != null) {
                DocumentSnapshot document = db.collection(AppConstants.COLLECTION_USERS).document(id).get().get();
                if (document.exists()) {
                    User user = document.toObject(User.class);
                    user.setId(document.getId());
                    req.setAttribute("user", user);
                }
            }

            final List<User> allUsers = loadAllStudents(db);
            populateListView(req, allUsers);
            req.getRequestDispatcher("/jsp/UserManagement.jsp").forward(req, resp);
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("message", "Lỗi hệ thống: " + e.getMessage());
            req.getRequestDispatcher("/jsp/UserManagement.jsp").forward(req, resp);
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
                ServletUtils.redirect(resp, req, "/UserServlet");
                return;
            }

            saveUser(req, db);
        } catch (Exception e) {
            e.printStackTrace();
            ServletUtils.setSessionMessage(req, "Lỗi xử lý: " + e.getMessage());
        }

        ServletUtils.redirect(resp, req, "/UserServlet");
    }

    private List<User> loadAllStudents(final Firestore db) throws Exception {
        final List<User> users = new ArrayList<>();
        final List<QueryDocumentSnapshot> documents = FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_USERS).whereEqualTo("role", AppConstants.ROLE_STUDENT)
        );
        for (QueryDocumentSnapshot document : documents) {
            User user = document.toObject(User.class);
            user.setId(document.getId());
            users.add(user);
        }
        return users;
    }

    private void populateListView(final HttpServletRequest req, final List<User> allUsers) {
        final String filterFaculty = TextUtils.trimToEmpty(req.getParameter("filterFaculty"));
        final String filterClass = TextUtils.trimToEmpty(req.getParameter("filterClass"));
        final String rawSearch = TextUtils.trimToEmpty(req.getParameter("search"));

        req.setAttribute("allUsersForDropdown", new ArrayList<>(allUsers));

        final Set<String> distinctFaculties = allUsers.stream()
                .map(User::getFaculty)
                .filter(value -> value != null && !value.isBlank())
                .collect(Collectors.toCollection(TreeSet::new));

        final Set<String> distinctClasses = allUsers.stream()
                .filter(user -> filterFaculty.isEmpty() || filterFaculty.equals(user.getFaculty()))
                .map(User::getClassid)
                .filter(value -> value != null && !value.isBlank())
                .collect(Collectors.toCollection(TreeSet::new));

        final String searchId = TextUtils.extractCodePrefix(rawSearch);
        final String[] searchTokens = TextUtils.normalizeSearch(rawSearch).isEmpty()
                ? new String[0]
                : TextUtils.normalizeSearch(rawSearch).split("\\s+");
        final String searchIdNoAccent = TextUtils.normalizeSearch(searchId);

        final List<User> filteredUsers = allUsers.stream()
                .filter(user -> filterFaculty.isEmpty() || filterFaculty.equals(user.getFaculty()))
                .filter(user -> filterClass.isEmpty() || filterClass.equals(user.getClassid()))
                .filter(user -> matchesUserSearch(user, searchIdNoAccent, searchTokens))
                .sorted((left, right) -> {
                    final Collator collator = Collator.getInstance(new Locale("vi", "VN"));
                    String leftGivenName = TextUtils.getGivenName(left.getFullname());
                    String rightGivenName = TextUtils.getGivenName(right.getFullname());
                    int result = collator.compare(leftGivenName, rightGivenName);
                    return result != 0 ? result : collator.compare(left.getFullname(), right.getFullname());
                })
                .collect(Collectors.toList());

        final int pageSize = AppConstants.DEFAULT_PAGE_SIZE;
        final int totalRecords = filteredUsers.size();
        final int totalPages = (int) Math.ceil((double) totalRecords / pageSize);
        int currentPage = Math.max(1, ServletUtils.parseIntOrDefault(req.getParameter("page"), 1));
        if (totalPages > 0) {
            currentPage = Math.min(currentPage, totalPages);
        }

        int startIndex = (currentPage - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalRecords);
        final List<User> paginatedUsers = startIndex < totalRecords ? filteredUsers.subList(startIndex, endIndex) : new ArrayList<>();

        req.setAttribute("users", paginatedUsers);
        req.setAttribute("distinctFaculties", distinctFaculties);
        req.setAttribute("distinctClasses", distinctClasses);
        req.setAttribute("currentFaculty", filterFaculty);
        req.setAttribute("currentClass", filterClass);
        req.setAttribute("currentSearch", rawSearch);
        req.setAttribute("currentPage", currentPage);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("totalRecords", totalRecords);
    }

    private boolean matchesUserSearch(final User user, final String searchIdNoAccent, final String[] searchTokens) {
        if (searchTokens.length == 0) {
            return true;
        }

        final String normalizedUserId = TextUtils.normalizeSearch(user.getPersonid());
        if (!searchIdNoAccent.isEmpty() && normalizedUserId.contains(searchIdNoAccent)) {
            return true;
        }

        final String combinedData = TextUtils.normalizeSearch(
                TextUtils.trimToEmpty(user.getFullname()) + " "
                        + TextUtils.trimToEmpty(user.getPersonid()) + " "
                        + TextUtils.trimToEmpty(user.getClassid()) + " "
                        + TextUtils.trimToEmpty(user.getFaculty())
        );
        for (final String token : searchTokens) {
            if (!combinedData.contains(token)) {
                return false;
            }
        }
        return true;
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

                final Map<String, Object> data = buildUserPayload(
                        fullname,
                        formatter.formatCellValue(row.getCell(2)),
                        personid,
                        formatter.formatCellValue(row.getCell(4)),
                        formatter.formatCellValue(row.getCell(3)),
                        formatter.formatCellValue(row.getCell(5))
                );
                data.put("password", PasswordUtil.hash(AppConstants.DEFAULT_PASSWORD));
                data.put(AppConstants.FIELD_MUST_CHANGE_PASSWORD, true);

                final DocumentReference documentReference = FirestoreUtils.newDocument(db.collection(AppConstants.COLLECTION_USERS));
                operations.add(batch -> batch.set(documentReference, data));
                count++;
            }
        }

        FirestoreUtils.commitInChunks(db, operations);
        ServletUtils.setSessionMessage(req, "Import thành công " + count + " sinh viên từ Excel!");
    }

    private void saveUser(final HttpServletRequest req, final Firestore db) throws Exception {
        final String id = TextUtils.trimToNull(req.getParameter("id"));
        final String fullname = req.getParameter("fullname");
        final String email = req.getParameter("email");
        final String personid = req.getParameter("personid");
        final String classid = req.getParameter("classid");
        final String faculty = req.getParameter("faculty");
        final String phoneNumber = req.getParameter("phoneNumber");

        if (isPersonIdExists(db, TextUtils.trimToEmpty(personid), id)) {
            ServletUtils.setSessionMessage(req, "Lỗi: Mã " + personid + " đã tồn tại!");
            return;
        }

        final Map<String, Object> data = buildUserPayload(fullname, email, personid, classid, faculty, phoneNumber);
        if (id == null) {
            data.put("password", PasswordUtil.hash(AppConstants.DEFAULT_PASSWORD));
            data.put(AppConstants.FIELD_MUST_CHANGE_PASSWORD, true);
            db.collection(AppConstants.COLLECTION_USERS).add(data).get();
            ServletUtils.setSessionMessage(req, "Thêm Sinh viên thành công!");
        } else {
            db.collection(AppConstants.COLLECTION_USERS).document(id).update(data).get();
            ServletUtils.setSessionMessage(req, "Cập nhật thành công!");
        }
    }

    private Map<String, Object> buildUserPayload(final String fullname, final String email, final String personid,
                                                 final String classid, final String faculty, final String phoneNumber) {
        final Map<String, Object> data = new HashMap<>();
        data.put("fullname", TextUtils.trimToEmpty(fullname));
        data.put("email", TextUtils.trimToEmpty(email));
        data.put("role", AppConstants.ROLE_STUDENT);
        data.put("personid", TextUtils.trimToEmpty(personid));
        data.put("classid", TextUtils.trimToEmpty(classid));
        data.put("faculty", TextUtils.trimToEmpty(faculty));
        data.put("phoneNumber", TextUtils.trimToEmpty(phoneNumber));
        return data;
    }

    private boolean isPersonIdExists(final Firestore db, final String personid, final String currentDocId) throws Exception {
        final List<QueryDocumentSnapshot> documents = FirestoreUtils.getDocuments(
                db.collection(AppConstants.COLLECTION_USERS).whereEqualTo("personid", personid)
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

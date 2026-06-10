package servlet;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import firebase.FirebaseInitializer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import util.AppConstants;
import util.PasswordUtil;
import util.ServletUtils;
import util.SessionUtils;
import util.TextUtils;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "ChangePasswordServlet", urlPatterns = {"/ChangePasswordServlet"})
public class ChangePasswordServlet extends HttpServlet {
    @Override
    protected void doGet(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtils.requireLogin(req, resp)) {
            return;
        }

        final User currentUser = SessionUtils.getCurrentUser(req);
        if (SessionUtils.isAdmin(currentUser)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Tài khoản quản trị không hỗ trợ đổi mật khẩu tại đây.");
            return;
        }

        req.setAttribute("forcePasswordChange", SessionUtils.isPasswordChangeRequired(req));
        req.setAttribute("backPath", getSuccessPath(currentUser));
        req.getRequestDispatcher("/jsp/ChangePassword.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtils.requireLogin(req, resp)) {
            return;
        }

        final User currentUser = SessionUtils.getCurrentUser(req);
        if (SessionUtils.isAdmin(currentUser)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Tài khoản quản trị không hỗ trợ đổi mật khẩu tại đây.");
            return;
        }

        req.setCharacterEncoding("UTF-8");
        final String currentPassword = TextUtils.trimToEmpty(req.getParameter("currentPassword"));
        String newPassword = TextUtils.trimToEmpty(req.getParameter("newPassword"));
        String confirmPassword = TextUtils.trimToEmpty(req.getParameter("confirmPassword"));

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            forwardWithError(req, resp, "Vui lòng nhập đầy đủ thông tin.");
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            forwardWithError(req, resp, "Mật khẩu xác nhận không khớp.");
            return;
        }
        if (newPassword.length() < 8) {
            forwardWithError(req, resp, "Mật khẩu mới phải có ít nhất 8 ký tự.");
            return;
        }
        if (AppConstants.DEFAULT_PASSWORD.equals(newPassword)) {
            forwardWithError(req, resp, "Không được tiếp tục dùng mật khẩu mặc định.");
            return;
        }

        try {
            final Firestore db = FirebaseInitializer.getFirestore();
            if (db == null) {
                throw new ServletException("Lỗi kết nối Firestore.");
            }

            final String collectionName = resolveCollectionName(currentUser);
            final DocumentSnapshot document = resolveAccountDocument(db, collectionName, currentUser);
            if (!document.exists()) {
                forwardWithError(req, resp, "Không tìm thấy tài khoản để cập nhật.");
                return;
            }

            String storedPassword = TextUtils.trimToEmpty(document.getString("password"));
            if (storedPassword.isEmpty()) {
                storedPassword = AppConstants.DEFAULT_PASSWORD;
            }
            if (!PasswordUtil.matches(currentPassword, storedPassword)) {
                forwardWithError(req, resp, "Mật khẩu hiện tại không đúng.");
                return;
            }
            if (PasswordUtil.matches(newPassword, storedPassword)) {
                forwardWithError(req, resp, "Mật khẩu mới phải khác mật khẩu hiện tại.");
                return;
            }

            final Map<String, Object> updates = new HashMap<>();
            updates.put("password", PasswordUtil.hash(newPassword));
            updates.put(AppConstants.FIELD_MUST_CHANGE_PASSWORD, false);
            document.getReference().update(updates).get();

            currentUser.setId(document.getId());
            req.getSession().setAttribute(AppConstants.SESSION_CURRENT_USER, currentUser);

            SessionUtils.setPasswordChangeRequired(req, false);
            ServletUtils.setSessionMessage(req, "Đổi mật khẩu thành công.");
            resp.sendRedirect(req.getContextPath() + getSuccessPath(currentUser));
        } catch (Exception e) {
            e.printStackTrace();
            forwardWithError(req, resp, "Lỗi cập nhật mật khẩu: " + e.getMessage());
        }
    }

    private void forwardWithError(final HttpServletRequest req, final HttpServletResponse resp, final String message)
            throws ServletException, IOException {
        req.setAttribute("forcePasswordChange", SessionUtils.isPasswordChangeRequired(req));
        req.setAttribute("errorMessage", message);
        req.setAttribute("backPath", getSuccessPath(SessionUtils.getCurrentUser(req)));
        req.getRequestDispatcher("/jsp/ChangePassword.jsp").forward(req, resp);
    }

    private DocumentSnapshot resolveAccountDocument(final Firestore db, final String collectionName, final User currentUser)
            throws Exception {
        final String documentId = TextUtils.trimToNull(currentUser.getId());
        if (documentId != null) {
            return db.collection(collectionName).document(documentId).get().get();
        }

        final String personid = TextUtils.trimToNull(currentUser.getPersonid());
        if (personid == null) {
            throw new IllegalArgumentException("Session khong co ma tai khoan de cap nhat mat khau.");
        }

        final List<QueryDocumentSnapshot> documents = db.collection(collectionName)
                .whereEqualTo("personid", personid)
                .limit(1)
                .get()
                .get()
                .getDocuments();
        if (documents.isEmpty()) {
            throw new IllegalArgumentException("Khong tim thay tai khoan: " + personid);
        }
        return documents.get(0);
    }

    private String resolveCollectionName(final User currentUser) {
        if (SessionUtils.isTeacher(currentUser)) {
            return AppConstants.COLLECTION_TEACHERS;
        }
        return AppConstants.COLLECTION_USERS;
    }

    private String getSuccessPath(final User currentUser) {
        if (SessionUtils.isTeacher(currentUser)) {
            return "/ClassServlet";
        }
        return "/StudentDashboardServlet";
    }
}

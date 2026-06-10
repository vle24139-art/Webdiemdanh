package servlet;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import firebase.FirebaseInitializer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Teacher;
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
import java.util.function.Function;

@WebServlet(name = "LoginServlet", urlPatterns = {"/LoginServlet"})
public class LoginServlet extends HttpServlet {
    private static final String ADMIN_USER = System.getenv().getOrDefault("APP_ADMIN_USER", "admin");
    private static final String ADMIN_PASSWORD = System.getenv().getOrDefault("APP_ADMIN_PASSWORD", "admin");

    @Override
    protected void doPost(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setCharacterEncoding("UTF-8");
            final String personid = TextUtils.trimToEmpty(req.getParameter("personid"));
            final String password = TextUtils.trimToEmpty(req.getParameter("password"));

            if (ADMIN_USER.equals(personid) && ADMIN_PASSWORD.equals(password)) {
                User adminUser = new User();
                adminUser.setFullname("Quản Trị Hệ Thống");
                adminUser.setRole(AppConstants.ROLE_ADMIN);
                adminUser.setPersonid(ADMIN_USER);
                req.getSession().setAttribute(AppConstants.SESSION_CURRENT_USER, adminUser);
                SessionUtils.setPasswordChangeRequired(req, false);
                resp.sendRedirect(req.getContextPath() + "/jsp/AdminDashboard.jsp");
                return;
            }

            final Firestore db = FirebaseInitializer.getFirestore();
            if (db == null) {
                throw new ServletException("Lỗi kết nối Firestore.");
            }

            AuthResult authResult = authenticate(db, AppConstants.COLLECTION_USERS, personid, password, doc -> doc.toObject(User.class));
            if (authResult == null) {
                authResult = authenticate(db, AppConstants.COLLECTION_TEACHERS, personid, password, doc -> {
                    Teacher teacher = doc.toObject(Teacher.class);
                    User teacherAsUser = new User();
                    teacherAsUser.setId(doc.getId());
                    teacherAsUser.setFullname(teacher.getFullname());
                    teacherAsUser.setRole(AppConstants.ROLE_TEACHER);
                    teacherAsUser.setPersonid(teacher.getPersonid());
                    return teacherAsUser;
                });
            }

            if (authResult != null) {
                final HttpSession session = req.getSession();
                session.setAttribute(AppConstants.SESSION_CURRENT_USER, authResult.user());
                session.setAttribute("role", authResult.user().getRole());
                SessionUtils.setPasswordChangeRequired(req, authResult.mustChangePassword());

                if (authResult.mustChangePassword()) {
                    resp.sendRedirect(req.getContextPath() + "/ChangePasswordServlet");
                    return;
                }

                handleLoginSuccess(req, resp, authResult.user());
            } else {
                ServletUtils.setSessionError(req, "Sai tài khoản hoặc mật khẩu!");
                ServletUtils.redirect(resp, req, "/jsp/login.jsp");
            }
        } catch (Exception e) {
            e.printStackTrace();
            ServletUtils.setSessionError(req, "Lỗi: " + e.getMessage());
            ServletUtils.redirect(resp, req, "/jsp/login.jsp");
        }
    }

    private void handleLoginSuccess(final HttpServletRequest req, final HttpServletResponse resp, final User user) throws IOException {
        if (SessionUtils.isStudent(user)) {
            final String redirectUrl = (String) req.getSession().getAttribute(AppConstants.SESSION_REDIRECT_URL);
            if (redirectUrl != null) {
                req.getSession().removeAttribute(AppConstants.SESSION_REDIRECT_URL);
                resp.sendRedirect(redirectUrl);
            } else {
                resp.sendRedirect(req.getContextPath() + "/StudentDashboardServlet");
            }
        } else if (SessionUtils.isTeacher(user)) {
            resp.sendRedirect(req.getContextPath() + "/ClassServlet");
        } else {
            // Fallback for any other roles
            resp.sendRedirect(req.getContextPath() + "/index.html");
        }
    }

    private AuthResult authenticate(final Firestore db, final String collection, final String personid, final String rawPassword,
                                    final Function<QueryDocumentSnapshot, User> userMapper) throws Exception {
        final ApiFuture<QuerySnapshot> future = db.collection(collection)
                .whereEqualTo("personid", personid)
                .get();
        final List<QueryDocumentSnapshot> documents = future.get().getDocuments();
        if (documents.isEmpty()) {
            return null;
        }

        final QueryDocumentSnapshot document = documents.get(0);
        final String storedPassword = document.getString("password");
        final String effectiveStoredPassword = (storedPassword == null || storedPassword.isEmpty())
                ? AppConstants.DEFAULT_PASSWORD
                : storedPassword;

        if (!PasswordUtil.matches(rawPassword, effectiveStoredPassword)) {
            return null;
        }

        final User user = userMapper.apply(document);
        user.setId(document.getId());
        final boolean mustChangePassword = resolveMustChangePassword(document, effectiveStoredPassword);
        upgradeLegacyPasswordIfNeeded(db, collection, document.getId(), effectiveStoredPassword, rawPassword, mustChangePassword);
        return new AuthResult(user, mustChangePassword);
    }

    private void upgradeLegacyPasswordIfNeeded(final Firestore db, final String collectionName, final String documentId,
                                               final String storedPassword, final String rawPassword,
                                               final boolean mustChangePassword) throws Exception {
        if (PasswordUtil.isHashed(storedPassword)) {
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("password", PasswordUtil.hash(rawPassword));
        updates.put(AppConstants.FIELD_MUST_CHANGE_PASSWORD, mustChangePassword);
        db.collection(collectionName).document(documentId).update(updates).get();
    }

    private boolean resolveMustChangePassword(final QueryDocumentSnapshot document, final String storedPassword) {
        Boolean mustChangeFlag = document.getBoolean(AppConstants.FIELD_MUST_CHANGE_PASSWORD);
        if (Boolean.TRUE.equals(mustChangeFlag)) {
            return true;
        }
        return PasswordUtil.matches(AppConstants.DEFAULT_PASSWORD, storedPassword);
    }

    @Override
    protected void doGet(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/index.html");
    }

    private static class AuthResult {
        private final User user;
        private final boolean mustChangePassword;

        public AuthResult(User user, boolean mustChangePassword) {
            this.user = user;
            this.mustChangePassword = mustChangePassword;
        }

        public User user() {
            return user;
        }

        public boolean mustChangePassword() {
            return mustChangePassword;
        }
    }
}

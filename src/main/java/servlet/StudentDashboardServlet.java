package servlet;

import com.google.cloud.firestore.Firestore;
import firebase.FirebaseInitializer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import service.StudentDashboardService;
import service.StudentDashboardView;
import util.ServletUtils;
import util.SessionUtils;
import util.TextUtils;

import java.io.IOException;

@WebServlet(name = "StudentDashboardServlet", urlPatterns = {"/StudentDashboardServlet"})
public class StudentDashboardServlet extends HttpServlet {
    @Override
    protected void doGet(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtils.requireLogin(req, resp)) {
            return;
        }

        final User currentUser = SessionUtils.getCurrentUser(req);
        if (!SessionUtils.isStudent(currentUser)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ sinh viên mới có thể truy cập trang này.");
            return;
        }

        ServletUtils.disableCache(resp);

        try {
            final Firestore db = FirebaseInitializer.getFirestore();
            final StudentDashboardView dashboard = new StudentDashboardService(db).buildDashboard(currentUser);

            req.setAttribute("dashboard", dashboard);
            req.setAttribute("avatarInitial", resolveAvatarInitial(currentUser));
            req.getRequestDispatcher("/jsp/StudentDashboard.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Không thể tải dashboard sinh viên.", e);
        }
    }

    private String resolveAvatarInitial(final User currentUser) {
        final String fullName = TextUtils.trimToEmpty(currentUser.getFullname());
        return fullName.isEmpty() ? "S" : fullName.substring(0, 1).toUpperCase();
    }
}

package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import util.AppConstants;
import util.SessionUtils;

import java.io.IOException;

@WebServlet(name = "HomeServlet", urlPatterns = {"/home", "/HomeServlet"})
public class HomeServlet extends HttpServlet {
    @Override
    protected void doGet(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        final User currentUser = SessionUtils.getCurrentUser(req);
        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/index.html");
            return;
        }

        if (SessionUtils.isStudent(currentUser)) {
            resp.sendRedirect(req.getContextPath() + "/StudentDashboardServlet");
            return;
        }

        if (SessionUtils.isTeacher(currentUser)) {
            resp.sendRedirect(req.getContextPath() + "/ClassServlet");
            return;
        }

        if (AppConstants.ROLE_ADMIN.equals(currentUser.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/jsp/AdminDashboard.jsp");
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/index.html");
    }
}

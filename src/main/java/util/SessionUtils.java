package util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;

import java.io.IOException;

public final class SessionUtils {
    private SessionUtils() {
    }

    public static User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(AppConstants.SESSION_CURRENT_USER);
        return value instanceof User ? (User) value : null;
    }

    public static boolean hasRole(User user, String role) {
        return user != null && role.equalsIgnoreCase(TextUtils.trimToEmpty(user.getRole()));
    }

    public static boolean isAdmin(User user) {
        return hasRole(user, AppConstants.ROLE_ADMIN);
    }

    public static boolean isTeacher(User user) {
        return hasRole(user, AppConstants.ROLE_TEACHER);
    }

    public static boolean isStudent(User user) {
        return hasRole(user, AppConstants.ROLE_STUDENT);
    }

    public static boolean requireLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (getCurrentUser(request) != null) {
            return true;
        }
        response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        return false;
    }

    public static boolean requireAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User currentUser = getCurrentUser(request);
        if (isAdmin(currentUser)) {
            return true;
        }
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập.");
        }
        return false;
    }

    public static boolean requireTeacherOrAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User currentUser = getCurrentUser(request);
        if (isAdmin(currentUser) || isTeacher(currentUser)) {
            return true;
        }
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập.");
        }
        return false;
    }

    public static boolean isPasswordChangeRequired(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && Boolean.TRUE.equals(session.getAttribute(AppConstants.SESSION_FORCE_PASSWORD_CHANGE));
    }

    public static void setPasswordChangeRequired(HttpServletRequest request, boolean required) {
        HttpSession session = request.getSession();
        if (required) {
            session.setAttribute(AppConstants.SESSION_FORCE_PASSWORD_CHANGE, true);
        } else {
            session.removeAttribute(AppConstants.SESSION_FORCE_PASSWORD_CHANGE);
        }
    }
}

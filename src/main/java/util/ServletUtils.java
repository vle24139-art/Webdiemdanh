package util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public final class ServletUtils {
    private ServletUtils() {
    }

    public static void disableCache(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }

    public static int parseIntOrDefault(String rawValue, int defaultValue) {
        try {
            return Integer.parseInt(TextUtils.trimToEmpty(rawValue));
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    public static void setSessionMessage(HttpServletRequest request, String message) {
        request.getSession().setAttribute(AppConstants.SESSION_MESSAGE, message);
    }

    public static void setSessionError(HttpServletRequest request, String message) {
        request.getSession().setAttribute(AppConstants.SESSION_ERROR_MESSAGE, message);
    }

    public static void redirect(HttpServletResponse response, HttpServletRequest request, String path) throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    public static void writeJson(HttpServletResponse response, String body) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(body);
    }
}

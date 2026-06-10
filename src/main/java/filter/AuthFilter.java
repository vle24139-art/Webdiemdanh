package filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import util.AppConstants;
import util.SessionUtils;

import java.io.IOException;

@WebFilter(urlPatterns = {"/*"}) 
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String reqURI = req.getRequestURI();
        String contextPath = req.getContextPath();

        boolean isLoginRequest = reqURI.endsWith("/login.jsp") 
                              || reqURI.endsWith("/LoginServlet")
                              || reqURI.endsWith("/ChangePasswordServlet")
                              || reqURI.endsWith("/ChangePassword.jsp")
                              || reqURI.endsWith("/index.html")
                              || reqURI.equals(contextPath + "/");
                              
        boolean isStaticResource = reqURI.contains("/css/") 
                                || reqURI.contains("/js/") 
                                || reqURI.contains("/images/")
                                || reqURI.contains("/assets/");

        if (isLoginRequest || isStaticResource) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        boolean isLoggedIn = SessionUtils.getCurrentUser(req) != null;

        if (!isLoggedIn) {
            String action = req.getParameter("action");
            if ("mobile_scan".equals(action)) {
                String fullUrl = req.getRequestURL().toString() + "?" + req.getQueryString();
                req.getSession(true).setAttribute(AppConstants.SESSION_REDIRECT_URL, fullUrl);
                req.getSession().setAttribute(AppConstants.SESSION_ERROR_MESSAGE, "Vui lòng đăng nhập để xác nhận điểm danh!");
            }

            resp.sendRedirect(contextPath + "/jsp/login.jsp");
            return;
        }

        if (SessionUtils.isPasswordChangeRequired(req)) {
            boolean isPasswordChangePage = reqURI.endsWith("/ChangePasswordServlet")
                    || reqURI.endsWith("/ChangePassword.jsp")
                    || reqURI.endsWith("/LoginServlet");
            if (!isPasswordChangePage) {
                resp.sendRedirect(contextPath + "/ChangePasswordServlet");
                return;
            }
        }

        if (SessionUtils.isStudent(SessionUtils.getCurrentUser(req))) {
            boolean isManagerPage = reqURI.endsWith("/UserServlet")
                    || reqURI.endsWith("/TeacherServlet")
                    || reqURI.endsWith("/ClassServlet")
                    || reqURI.endsWith("/EnrollStudentServlet")
                    || reqURI.endsWith("/ExportExcelServlet");

            if (isManagerPage) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Sinh viên không có quyền truy cập trang quản trị!");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}

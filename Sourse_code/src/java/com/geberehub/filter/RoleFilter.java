package com.geberehub.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Enforces role-based access control for /admin/*, /farmer/*, and /buyer/* routes.
 */
public class RoleFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userRole") == null) {
            response.sendRedirect(request.getContextPath() + "/login?error=auth");
            return;
        }

        String role = (String) session.getAttribute("userRole");
        String path = request.getRequestURI().substring(request.getContextPath().length());

        boolean authorized = false;
        if (path.startsWith("/admin/")) {
            authorized = "ADMIN".equals(role);
        } else if (path.startsWith("/farmer/")) {
            authorized = "FARMER".equals(role);
        } else if (path.startsWith("/buyer/")) {
            authorized = "BUYER".equals(role);
        }

        if (!authorized) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.getRequestDispatcher("/WEB-INF/views/errors/403.jsp").forward(request, response);
            return;
        }

        chain.doFilter(req, res);
    }
}

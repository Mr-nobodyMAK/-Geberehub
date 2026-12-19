package com.geberehub.controller;

import com.geberehub.dao.UserDAO;
import com.geberehub.model.User;
import com.geberehub.util.CsrfUtil;
import com.geberehub.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

@WebServlet(urlPatterns = {"/admin/users", "/admin/users/status"})
public class UserManagementServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String search = ValidationUtil.trimToNull(request.getParameter("q"));
        String roleFilter = ValidationUtil.trimToNull(request.getParameter("role"));
        String statusFilter = ValidationUtil.trimToNull(request.getParameter("status"));

        try {
            List<User> users = userDAO.findAll(search, roleFilter, statusFilter);
            request.setAttribute("users", users);
            request.setAttribute("search", search);
            request.setAttribute("selectedRole", roleFilter);
            request.setAttribute("selectedStatus", statusFilter);
            CsrfUtil.getToken(request);

            request.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        if (!CsrfUtil.isValid(request)) {
            response.sendRedirect(ctx + "/admin/users?error=" + encode("Security token expired."));
            return;
        }

        HttpSession session = request.getSession(false);
        int currentAdminId = (Integer) session.getAttribute("userId");

        Integer userId = ValidationUtil.parsePositiveInt(request.getParameter("userId"));
        String accountStatus = ValidationUtil.trimToNull(request.getParameter("accountStatus"));

        if (userId == null || (!"ACTIVE".equals(accountStatus) && !"SUSPENDED".equals(accountStatus))) {
            response.sendRedirect(ctx + "/admin/users?error=" + encode("Invalid user status update request."));
            return;
        }
        if (userId == currentAdminId && "SUSPENDED".equals(accountStatus)) {
            response.sendRedirect(ctx + "/admin/users?error=" + encode("You cannot suspend your own administrator account."));
            return;
        }

        try {
            userDAO.updateAccountStatus(userId, accountStatus);
            response.sendRedirect(ctx + "/admin/users?updated=" + userId);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect(ctx + "/admin/users?error=" + encode("Failed to update user status."));
        }
    }

    private String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}

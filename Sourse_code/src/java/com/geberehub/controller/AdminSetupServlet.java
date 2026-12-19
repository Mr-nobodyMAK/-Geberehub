package com.geberehub.controller;

import com.geberehub.dao.UserDAO;
import com.geberehub.model.User;
import com.geberehub.util.AdminSetupManager;
import com.geberehub.util.CsrfUtil;
import com.geberehub.util.PasswordUtil;
import com.geberehub.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Secure one-time initial administrator setup endpoint.
 * Automatically locks itself once at least one ADMIN user exists in the database.
 */
@WebServlet("/admin-setup")
public class AdminSetupServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if (userDAO.hasAnyAdmin()) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.setAttribute("message", "Administrator setup is already complete.");
                request.getRequestDispatcher("/WEB-INF/views/errors/403.jsp").forward(request, response);
                return;
            }
            AdminSetupManager.ensureSetupToken();
            request.setAttribute("envConfigured", AdminSetupManager.isEnvConfigured());
            CsrfUtil.getToken(request);
            request.getRequestDispatcher("/auth/admin-setup.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if (userDAO.hasAnyAdmin()) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.getRequestDispatcher("/WEB-INF/views/errors/403.jsp").forward(request, response);
                return;
            }

            request.setAttribute("envConfigured", AdminSetupManager.isEnvConfigured());

            if (!CsrfUtil.isValid(request)) {
                request.setAttribute("error", "Security token expired. Please try again.");
                CsrfUtil.getToken(request);
                request.getRequestDispatcher("/auth/admin-setup.jsp").forward(request, response);
                return;
            }

            String setupToken = request.getParameter("setupToken");
            String fullName = ValidationUtil.trimToNull(request.getParameter("fullName"));
            String email = ValidationUtil.trimToNull(request.getParameter("email"));
            String phone = ValidationUtil.trimToNull(request.getParameter("phone"));
            String password = request.getParameter("password");
            String confirmPassword = request.getParameter("confirmPassword");

            request.setAttribute("fullNameValue", fullName);
            request.setAttribute("emailValue", email);
            request.setAttribute("phoneValue", phone);

            if (!AdminSetupManager.verifySetupToken(setupToken)) {
                request.setAttribute("error", "Invalid setup token. Check GEBEREHUB_ADMIN_SETUP_KEY or the Tomcat server log.");
                request.getRequestDispatcher("/auth/admin-setup.jsp").forward(request, response);
                return;
            }
            if (fullName == null || fullName.length() < 2) {
                request.setAttribute("error", "Administrator full name is required.");
                request.getRequestDispatcher("/auth/admin-setup.jsp").forward(request, response);
                return;
            }
            if (!ValidationUtil.isValidEmail(email)) {
                request.setAttribute("error", "Please enter a valid email address.");
                request.getRequestDispatcher("/auth/admin-setup.jsp").forward(request, response);
                return;
            }
            if (userDAO.findByEmail(email) != null) {
                request.setAttribute("error", "That email address is already registered.");
                request.getRequestDispatcher("/auth/admin-setup.jsp").forward(request, response);
                return;
            }
            if (!ValidationUtil.isStrongPassword(password)) {
                request.setAttribute("error", "Password must be at least 8 characters and include letters and numbers.");
                request.getRequestDispatcher("/auth/admin-setup.jsp").forward(request, response);
                return;
            }
            if (!password.equals(confirmPassword)) {
                request.setAttribute("error", "Passwords do not match.");
                request.getRequestDispatcher("/auth/admin-setup.jsp").forward(request, response);
                return;
            }

            User admin = new User(fullName, email.toLowerCase(), PasswordUtil.hashPassword(password), phone, "ADMIN");
            admin.setAccountStatus("ACTIVE");
            userDAO.registerUser(admin);
            AdminSetupManager.clearGeneratedToken();

            response.sendRedirect(request.getContextPath() + "/login?registered=admin");
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Failed to create administrator account.");
            request.getRequestDispatcher("/auth/admin-setup.jsp").forward(request, response);
        }
    }
}

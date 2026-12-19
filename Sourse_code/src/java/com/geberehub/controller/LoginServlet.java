package com.geberehub.controller;

import com.geberehub.dao.FarmerDAO;
import com.geberehub.dao.UserDAO;
import com.geberehub.model.Farmer;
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
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final FarmerDAO farmerDAO = new FarmerDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            String role = (String) session.getAttribute("userRole");
            response.sendRedirect(request.getContextPath() + dashboardPathForRole(role));
            return;
        }

        try {
            request.setAttribute("needsAdminSetup", !userDAO.hasAnyAdmin());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        CsrfUtil.getToken(request);
        request.getRequestDispatcher("/auth/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(request)) {
            request.setAttribute("error", "Security token expired. Please try logging in again.");
            CsrfUtil.getToken(request);
            request.getRequestDispatcher("/auth/login.jsp").forward(request, response);
            return;
        }

        String email = ValidationUtil.trimToNull(request.getParameter("email"));
        String password = request.getParameter("password");

        if (email == null || password == null || password.isEmpty()) {
            request.setAttribute("error", "Please enter both email and password.");
            request.setAttribute("emailValue", email);
            request.getRequestDispatcher("/auth/login.jsp").forward(request, response);
            return;
        }

        try {
            User user = userDAO.login(email, password);
            if (user == null) {
                request.setAttribute("error", "Invalid email or password.");
                request.setAttribute("emailValue", email);
                request.getRequestDispatcher("/auth/login.jsp").forward(request, response);
                return;
            }

            if (!"ACTIVE".equals(user.getAccountStatus())) {
                request.setAttribute("error", "Your account has been suspended. Please contact an administrator.");
                request.setAttribute("emailValue", email);
                request.getRequestDispatcher("/auth/login.jsp").forward(request, response);
                return;
            }

            // Regenerate session ID on login to prevent session fixation
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = request.getSession(true);
            newSession.setMaxInactiveInterval(30 * 60);
            newSession.setAttribute("userId", user.getUserId());
            newSession.setAttribute("userName", user.getFullName());
            newSession.setAttribute("userEmail", user.getEmail());
            newSession.setAttribute("userRole", user.getRole());
            newSession.setAttribute("userProfileImage", user.getProfileImage());
            CsrfUtil.getToken(newSession);

            if ("FARMER".equals(user.getRole())) {
                Farmer farmer = farmerDAO.findByUserId(user.getUserId());
                if (farmer != null) {
                    newSession.setAttribute("farmerId", farmer.getFarmerId());
                    newSession.setAttribute("farmName", farmer.getFarmName());
                    newSession.setAttribute("farmerVerificationStatus", farmer.getVerificationStatus());
                }
            }

            response.sendRedirect(request.getContextPath() + dashboardPathForRole(user.getRole()));
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Unable to sign in right now. Please try again.");
            request.getRequestDispatcher("/auth/login.jsp").forward(request, response);
        }
    }

    private String dashboardPathForRole(String role) {
        if ("ADMIN".equals(role)) {
            return "/admin/dashboard";
        }
        if ("FARMER".equals(role)) {
            return "/farmer/dashboard";
        }
        if ("BUYER".equals(role)) {
            return "/buyer/dashboard";
        }
        return "/";
    }
}

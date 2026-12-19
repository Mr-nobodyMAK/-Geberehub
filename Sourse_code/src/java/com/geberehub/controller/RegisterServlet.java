package com.geberehub.controller;

import com.geberehub.dao.UserDAO;
import com.geberehub.model.Farmer;
import com.geberehub.model.User;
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

@WebServlet(urlPatterns = {"/register", "/register/buyer", "/register/farmer"})
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        CsrfUtil.getToken(request);
        String path = request.getServletPath();
        if ("/register/buyer".equals(path)) {
            request.getRequestDispatcher("/auth/buyer-register.jsp").forward(request, response);
        } else if ("/register/farmer".equals(path)) {
            request.getRequestDispatcher("/auth/farmer-register.jsp").forward(request, response);
        } else {
            request.getRequestDispatcher("/auth/register.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();
        String requestedRole = ValidationUtil.trimToNull(request.getParameter("role"));
        if ("/register/farmer".equals(path)) {
            requestedRole = "FARMER";
        } else if ("/register/buyer".equals(path)) {
            requestedRole = "BUYER";
        }

        String targetJsp = "FARMER".equals(requestedRole)
                ? "/auth/farmer-register.jsp"
                : "/auth/buyer-register.jsp";

        if (!CsrfUtil.isValid(request)) {
            request.setAttribute("error", "Security token expired. Please submit the form again.");
            CsrfUtil.getToken(request);
            request.getRequestDispatcher(targetJsp).forward(request, response);
            return;
        }

        if (requestedRole == null || !ValidationUtil.ALLOWED_ROLES.contains(requestedRole)) {
            request.setAttribute("error", "Invalid registration role selected.");
            request.getRequestDispatcher("/auth/register.jsp").forward(request, response);
            return;
        }

        String fullName = ValidationUtil.trimToNull(request.getParameter("fullName"));
        String email = ValidationUtil.trimToNull(request.getParameter("email"));
        String phone = ValidationUtil.trimToNull(request.getParameter("phone"));
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        String farmName = ValidationUtil.trimToNull(request.getParameter("farmName"));
        String location = ValidationUtil.trimToNull(request.getParameter("location"));
        String description = ValidationUtil.trimToNull(request.getParameter("description"));

        String buyerType = ValidationUtil.trimToNull(request.getParameter("buyerType"));
        String businessName = ValidationUtil.trimToNull(request.getParameter("businessName"));
        String address = ValidationUtil.trimToNull(request.getParameter("address"));

        if ("BUYER".equals(requestedRole) && (buyerType == null || !ValidationUtil.BUYER_TYPES.contains(buyerType))) {
            buyerType = "INDIVIDUAL";
        }

        preserveFormValues(request, fullName, email, phone, farmName, location, description, buyerType, businessName, address);

        String error = validateRegistration(requestedRole, fullName, email, phone, password, confirmPassword, farmName, location);
        if (error != null) {
            request.setAttribute("error", error);
            request.getRequestDispatcher(targetJsp).forward(request, response);
            return;
        }

        try {
            if (userDAO.findByEmail(email) != null) {
                request.setAttribute("error", "An account with this email address already exists.");
                request.getRequestDispatcher(targetJsp).forward(request, response);
                return;
            }

            String hash = PasswordUtil.hashPassword(password);
            User user = new User(fullName, email.toLowerCase(), hash, phone, requestedRole);
            user.setAccountStatus("ACTIVE");

            if ("FARMER".equals(requestedRole)) {
                Farmer farmer = new Farmer(0, farmName, location, description);
                userDAO.registerFarmerAccount(user, farmer);
                response.sendRedirect(request.getContextPath() + "/login?registered=farmer");
            } else {
                user.setBuyerType(buyerType);
                user.setBusinessName(businessName);
                user.setAddress(address);
                userDAO.registerUser(user);
                response.sendRedirect(request.getContextPath() + "/login?registered=buyer");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Registration failed due to a server error. Please try again.");
            request.getRequestDispatcher(targetJsp).forward(request, response);
        }
    }

    private String validateRegistration(String role, String fullName, String email, String phone,
                                        String password, String confirmPassword,
                                        String farmName, String location) {
        if (fullName == null || fullName.length() < 2 || fullName.length() > 100) {
            return "Full name must be between 2 and 100 characters.";
        }
        if (!ValidationUtil.isValidEmail(email)) {
            return "Please provide a valid email address.";
        }
        if (phone == null || !ValidationUtil.isValidPhone(phone)) {
            return "Please provide a valid phone number (7 to 20 digits/symbols).";
        }
        if (!ValidationUtil.isStrongPassword(password)) {
            return "Password must be at least 8 characters and include both letters and numbers.";
        }
        if (!password.equals(confirmPassword)) {
            return "Password and confirmation password do not match.";
        }
        if ("FARMER".equals(role)) {
            if (farmName == null || farmName.length() < 2 || farmName.length() > 120) {
                return "Farm name is required (2 to 120 characters).";
            }
            if (location == null || location.length() < 2 || location.length() > 150) {
                return "Farm location is required (2 to 150 characters).";
            }
        }
        return null;
    }

    private void preserveFormValues(HttpServletRequest request, String fullName, String email,
                                    String phone, String farmName, String location, String description,
                                    String buyerType, String businessName, String address) {
        request.setAttribute("fullNameValue", fullName);
        request.setAttribute("emailValue", email);
        request.setAttribute("phoneValue", phone);
        request.setAttribute("farmNameValue", farmName);
        request.setAttribute("locationValue", location);
        request.setAttribute("descriptionValue", description);
        request.setAttribute("buyerTypeValue", buyerType);
        request.setAttribute("businessNameValue", businessName);
        request.setAttribute("addressValue", address);
    }
}

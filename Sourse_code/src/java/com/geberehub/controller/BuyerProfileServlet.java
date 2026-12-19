package com.geberehub.controller;

import com.geberehub.dao.UserDAO;
import com.geberehub.model.User;
import com.geberehub.util.CsrfUtil;
import com.geberehub.util.FileUploadUtil;
import com.geberehub.util.PasswordUtil;
import com.geberehub.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/buyer/profile")
@MultipartConfig(
    fileSizeThreshold = 512 * 1024,
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 8 * 1024 * 1024
)
public class BuyerProfileServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        int userId = (Integer) session.getAttribute("userId");
        try {
            User user = userDAO.findById(userId);
            if (user != null) {
                user.setPasswordHash(null);
                session.setAttribute("userProfileImage", user.getProfileImage());
            }
            request.setAttribute("profileUser", user);
            CsrfUtil.getToken(request);
            request.getRequestDispatcher("/WEB-INF/views/buyer/profile.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        int userId = (Integer) session.getAttribute("userId");

        try {
            if (!CsrfUtil.isValid(request)) {
                request.setAttribute("error", "Security token expired. Please try again.");
                doGet(request, response);
                return;
            }

            String action = ValidationUtil.trimToNull(request.getParameter("action"));
            User existing = userDAO.findById(userId);
            if (existing == null) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            if ("password".equals(action)) {
                String currentPwd = request.getParameter("currentPassword");
                String newPwd = request.getParameter("newPassword");
                String confirmPwd = request.getParameter("confirmPassword");

                if (!PasswordUtil.verifyPassword(currentPwd, existing.getPasswordHash())) {
                    request.setAttribute("error", "Current password is incorrect.");
                } else if (!ValidationUtil.isStrongPassword(newPwd)) {
                    request.setAttribute("error", "New password must be at least 8 characters with letters and digits.");
                } else if (!newPwd.equals(confirmPwd)) {
                    request.setAttribute("error", "New passwords do not match.");
                } else {
                    userDAO.updatePassword(userId, PasswordUtil.hashPassword(newPwd));
                    request.setAttribute("success", "Password updated successfully.");
                }
            } else if ("removeProfileImage".equals(action)) {
                if (existing.getProfileImage() != null) {
                    FileUploadUtil.deleteImageQuietly(existing.getProfileImage());
                    userDAO.updateProfileImage(userId, null);
                    session.setAttribute("userProfileImage", null);
                    request.setAttribute("success", "Profile picture removed.");
                } else {
                    request.setAttribute("success", "Default placeholder image is active.");
                }
            } else {
                String fullName = ValidationUtil.trimToNull(request.getParameter("fullName"));
                String phone = ValidationUtil.trimToNull(request.getParameter("phone"));
                String buyerType = ValidationUtil.trimToNull(request.getParameter("buyerType"));
                String businessName = ValidationUtil.trimToNull(request.getParameter("businessName"));
                String address = ValidationUtil.trimToNull(request.getParameter("address"));

                if (buyerType == null || !ValidationUtil.BUYER_TYPES.contains(buyerType)) {
                    buyerType = "INDIVIDUAL";
                }

                if (fullName == null || fullName.length() < 2 || fullName.length() > 100) {
                    request.setAttribute("error", "Full name must be between 2 and 100 characters.");
                } else if (phone == null || !ValidationUtil.isValidPhone(phone)) {
                    request.setAttribute("error", "Please enter a valid phone number.");
                } else {
                    String newProfileImg = null;
                    Part imagePart = getSafePart(request, "profileImage");
                    if (imagePart != null && imagePart.getSize() > 0) {
                        newProfileImg = FileUploadUtil.saveImage(imagePart, "profiles", "buyer");
                    }

                    userDAO.updateBuyerProfile(userId, fullName, phone, buyerType, businessName, address);
                    if (newProfileImg != null) {
                        userDAO.updateProfileImage(userId, newProfileImg);
                        FileUploadUtil.deleteImageQuietly(existing.getProfileImage());
                        session.setAttribute("userProfileImage", newProfileImg);
                    }
                    session.setAttribute("userName", fullName);
                    request.setAttribute("success", "Buyer profile updated successfully.");
                }
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            request.setAttribute("error", friendlyUploadMessage(e));
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Unable to update profile right now.");
        }
        doGet(request, response);
    }

    private Part getSafePart(HttpServletRequest request, String name) throws IOException, ServletException {
        String ct = request.getContentType();
        if (ct != null && ct.toLowerCase().startsWith("multipart/")) {
            return request.getPart(name);
        }
        return null;
    }

    private String friendlyUploadMessage(Exception e) {
        String msg = e.getMessage();
        if (msg != null && msg.toLowerCase().contains("size")) {
            return "Uploaded image exceeds the 5 MB file size limit.";
        }
        return msg != null ? msg : "Invalid upload request.";
    }
}

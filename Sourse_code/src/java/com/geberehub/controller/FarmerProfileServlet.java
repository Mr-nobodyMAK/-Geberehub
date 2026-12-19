package com.geberehub.controller;

import com.geberehub.dao.FarmerDAO;
import com.geberehub.dao.UserDAO;
import com.geberehub.model.Farmer;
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

@WebServlet("/farmer/profile")
@MultipartConfig(
    fileSizeThreshold = 512 * 1024,
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 12 * 1024 * 1024
)
public class FarmerProfileServlet extends HttpServlet {

    private final FarmerDAO farmerDAO = new FarmerDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        int userId = (Integer) session.getAttribute("userId");

        try {
            Farmer farmer = farmerDAO.findByUserId(userId);
            if (farmer == null) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            session.setAttribute("userProfileImage", farmer.getProfileImage());
            request.setAttribute("farmer", farmer);
            CsrfUtil.getToken(request);
            request.getRequestDispatcher("/WEB-INF/views/farmer/profile.jsp").forward(request, response);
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

            Farmer farmer = farmerDAO.findByUserId(userId);
            if (farmer == null) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            String action = ValidationUtil.trimToNull(request.getParameter("action"));

            if ("password".equals(action)) {
                String currentPwd = request.getParameter("currentPassword");
                String newPwd = request.getParameter("newPassword");
                String confirmPwd = request.getParameter("confirmPassword");
                User user = userDAO.findById(userId);

                if (user == null || !PasswordUtil.verifyPassword(currentPwd, user.getPasswordHash())) {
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
                if (farmer.getProfileImage() != null) {
                    FileUploadUtil.deleteImageQuietly(farmer.getProfileImage());
                    userDAO.updateProfileImage(userId, null);
                    session.setAttribute("userProfileImage", null);
                    request.setAttribute("success", "Profile picture removed.");
                }
            } else if ("removeFarmImage".equals(action)) {
                if (farmer.getFarmImage() != null) {
                    FileUploadUtil.deleteImageQuietly(farmer.getFarmImage());
                    farmerDAO.updateFarmImage(farmer.getFarmerId(), null);
                    request.setAttribute("success", "Farm image removed.");
                }
            } else {
                String fullName = ValidationUtil.trimToNull(request.getParameter("fullName"));
                String phone = ValidationUtil.trimToNull(request.getParameter("phone"));
                String farmName = ValidationUtil.trimToNull(request.getParameter("farmName"));
                String location = ValidationUtil.trimToNull(request.getParameter("location"));
                String description = ValidationUtil.trimToNull(request.getParameter("description"));

                if (fullName == null || fullName.length() < 2) {
                    request.setAttribute("error", "Full name is required.");
                } else if (phone == null || !ValidationUtil.isValidPhone(phone)) {
                    request.setAttribute("error", "Please enter a valid phone number.");
                } else if (farmName == null || farmName.length() < 2) {
                    request.setAttribute("error", "Farm name is required.");
                } else if (location == null || location.length() < 2) {
                    request.setAttribute("error", "Farm location is required.");
                } else {
                    String newProfileImg = null;
                    String newFarmImg = null;
                    Part profilePart = getSafePart(request, "profileImage");
                    Part farmPart = getSafePart(request, "farmImage");

                    try {
                        if (profilePart != null && profilePart.getSize() > 0) {
                            newProfileImg = FileUploadUtil.saveImage(profilePart, "profiles", "farmer");
                        }
                        if (farmPart != null && farmPart.getSize() > 0) {
                            newFarmImg = FileUploadUtil.saveImage(farmPart, "farms", "farm");
                        }
                    } catch (RuntimeException | IOException ex) {
                        FileUploadUtil.deleteImageQuietly(newProfileImg);
                        FileUploadUtil.deleteImageQuietly(newFarmImg);
                        throw ex;
                    }

                    userDAO.updateProfile(userId, fullName, phone);
                    farmerDAO.updateProfile(farmer.getFarmerId(), farmName, location, description);

                    if (newProfileImg != null) {
                        userDAO.updateProfileImage(userId, newProfileImg);
                        FileUploadUtil.deleteImageQuietly(farmer.getProfileImage());
                        session.setAttribute("userProfileImage", newProfileImg);
                    }
                    if (newFarmImg != null) {
                        farmerDAO.updateFarmImage(farmer.getFarmerId(), newFarmImg);
                        FileUploadUtil.deleteImageQuietly(farmer.getFarmImage());
                    }

                    session.setAttribute("userName", fullName);
                    session.setAttribute("farmName", farmName);
                    request.setAttribute("success", "Farm and personal profile updated successfully.");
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

package com.geberehub.filter;

import com.geberehub.dao.FarmerDAO;
import com.geberehub.dao.UserDAO;
import com.geberehub.model.Farmer;
import com.geberehub.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Ensures the user has a valid authenticated session and an ACTIVE account.
 */
public class AuthFilter implements Filter {

    private final UserDAO userDAO = new UserDAO();
    private final FarmerDAO farmerDAO = new FarmerDAO();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String ctx = request.getContextPath();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(ctx + "/login?error=auth");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        try {
            User freshUser = userDAO.findById(userId);
            if (freshUser == null || !"ACTIVE".equals(freshUser.getAccountStatus())) {
                session.invalidate();
                response.sendRedirect(ctx + "/login?error=suspended");
                return;
            }
            // Keep session attributes synced with database state
            session.setAttribute("userRole", freshUser.getRole());
            session.setAttribute("userName", freshUser.getFullName());
            session.setAttribute("userEmail", freshUser.getEmail());
            session.setAttribute("userProfileImage", freshUser.getProfileImage());

            if ("FARMER".equals(freshUser.getRole())) {
                Farmer farmer = farmerDAO.findByUserId(userId);
                if (farmer != null) {
                    session.setAttribute("farmerId", farmer.getFarmerId());
                    session.setAttribute("farmName", farmer.getFarmName());
                    session.setAttribute("farmerVerificationStatus", farmer.getVerificationStatus());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        chain.doFilter(req, res);
    }
}

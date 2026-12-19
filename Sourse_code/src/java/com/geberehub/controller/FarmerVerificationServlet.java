package com.geberehub.controller;

import com.geberehub.dao.FarmerDAO;
import com.geberehub.model.Farmer;
import com.geberehub.util.CsrfUtil;
import com.geberehub.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

@WebServlet(urlPatterns = {"/admin/farmers", "/admin/farmers/verify"})
public class FarmerVerificationServlet extends HttpServlet {

    private final FarmerDAO farmerDAO = new FarmerDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String statusFilter = ValidationUtil.trimToNull(request.getParameter("status"));
        String search = ValidationUtil.trimToNull(request.getParameter("q"));

        try {
            List<Farmer> farmers = farmerDAO.findAll(statusFilter, search);
            request.setAttribute("farmers", farmers);
            request.setAttribute("selectedStatus", statusFilter);
            request.setAttribute("search", search);
            CsrfUtil.getToken(request);

            request.getRequestDispatcher("/WEB-INF/views/admin/farmers.jsp").forward(request, response);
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
            response.sendRedirect(ctx + "/admin/farmers?error=" + encode("Security token expired."));
            return;
        }

        Integer farmerId = ValidationUtil.parsePositiveInt(request.getParameter("farmerId"));
        String verificationStatus = ValidationUtil.trimToNull(request.getParameter("verificationStatus"));
        String returnTo = ValidationUtil.trimToNull(request.getParameter("returnTo"));

        if (farmerId == null || (!"APPROVED".equals(verificationStatus)
                && !"REJECTED".equals(verificationStatus) && !"PENDING".equals(verificationStatus))) {
            response.sendRedirect(ctx + "/admin/farmers?error=" + encode("Invalid farmer verification request."));
            return;
        }

        try {
            farmerDAO.updateVerificationStatus(farmerId, verificationStatus);
            String target = "dashboard".equals(returnTo) ? "/admin/dashboard?verified=" : "/admin/farmers?verified=";
            response.sendRedirect(ctx + target + verificationStatus);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect(ctx + "/admin/farmers?error=" + encode("Failed to update farmer verification status."));
        }
    }

    private String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}

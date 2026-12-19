package com.geberehub.controller;

import com.geberehub.dao.FarmerDAO;
import com.geberehub.dao.OrderDAO;
import com.geberehub.model.DashboardStats;
import com.geberehub.model.Farmer;
import com.geberehub.model.Order;
import com.geberehub.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();
    private final FarmerDAO farmerDAO = new FarmerDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            DashboardStats stats = orderDAO.getAdminStats();
            List<Farmer> pendingFarmers = farmerDAO.findAll("PENDING", null);
            List<Order> recentOrders = orderDAO.findAllForAdmin(null, null);
            if (recentOrders.size() > 6) {
                recentOrders = recentOrders.subList(0, 6);
            }

            request.setAttribute("stats", stats);
            request.setAttribute("pendingFarmers", pendingFarmers);
            request.setAttribute("recentOrders", recentOrders);
            CsrfUtil.getToken(request);

            request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}

package com.geberehub.controller;

import com.geberehub.dao.FarmerDAO;
import com.geberehub.dao.OrderDAO;
import com.geberehub.model.DashboardStats;
import com.geberehub.model.Farmer;
import com.geberehub.model.Order;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet(urlPatterns = {"/admin/orders", "/admin/orders/payment", "/admin/reports"})
public class AdminOrderServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();
    private final FarmerDAO farmerDAO = new FarmerDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        CsrfUtil.getToken(request);

        try {
            if ("/admin/reports".equals(path)) {
                DashboardStats stats = orderDAO.getAdminStats();
                List<Order> allOrders = orderDAO.findAllForAdmin(null, null);
                List<Farmer> allFarmers = farmerDAO.findAll();

                Map<String, Integer> statusCounts = new LinkedHashMap<>();
                for (String s : new String[]{"PENDING", "CONFIRMED", "READY", "SHIPPED", "DELIVERED", "CANCELLED"}) {
                    statusCounts.put(s, 0);
                }
                for (Order o : allOrders) {
                    statusCounts.put(o.getOrderStatus(), statusCounts.getOrDefault(o.getOrderStatus(), 0) + 1);
                }

                request.setAttribute("stats", stats);
                request.setAttribute("statusCounts", statusCounts);
                request.setAttribute("farmersCount", allFarmers.size());
                request.setAttribute("recentOrders", allOrders.size() > 10 ? allOrders.subList(0, 10) : allOrders);
                request.getRequestDispatcher("/WEB-INF/views/admin/reports.jsp").forward(request, response);
                return;
            }

            String statusFilter = ValidationUtil.trimToNull(request.getParameter("status"));
            String search = ValidationUtil.trimToNull(request.getParameter("q"));
            List<Order> orders = orderDAO.findAllForAdmin(statusFilter, search);

            request.setAttribute("orders", orders);
            request.setAttribute("selectedStatus", statusFilter);
            request.setAttribute("search", search);
            request.getRequestDispatcher("/WEB-INF/views/admin/orders.jsp").forward(request, response);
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
            response.sendRedirect(ctx + "/admin/orders?error=" + encode("Security token expired."));
            return;
        }

        Integer orderId = ValidationUtil.parsePositiveInt(request.getParameter("orderId"));
        String paymentStatus = ValidationUtil.trimToNull(request.getParameter("paymentStatus"));
        if (orderId == null || paymentStatus == null || !ValidationUtil.PAYMENT_STATUSES.contains(paymentStatus)) {
            response.sendRedirect(ctx + "/admin/orders?error=" + encode("Invalid payment update request."));
            return;
        }

        try {
            orderDAO.updatePaymentStatusByAdmin(orderId, paymentStatus);
            response.sendRedirect(ctx + "/admin/orders?paymentUpdated=" + orderId);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect(ctx + "/admin/orders?error=" + encode("Failed to update payment status."));
        }
    }

    private String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}

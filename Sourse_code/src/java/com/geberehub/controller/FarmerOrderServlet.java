package com.geberehub.controller;

import com.geberehub.dao.FarmerDAO;
import com.geberehub.dao.OrderDAO;
import com.geberehub.model.Farmer;
import com.geberehub.model.Order;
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
import java.time.LocalDate;
import java.util.List;

@WebServlet(urlPatterns = {"/farmer/orders", "/farmer/orders/status", "/farmer/orders/payment"})
public class FarmerOrderServlet extends HttpServlet {

    private final FarmerDAO farmerDAO = new FarmerDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        int userId = (Integer) session.getAttribute("userId");
        String statusFilter = ValidationUtil.trimToNull(request.getParameter("status"));
        if (statusFilter != null && !ValidationUtil.ORDER_STATUSES.contains(statusFilter)) {
            statusFilter = null;
        }

        try {
            Farmer farmer = farmerDAO.findByUserId(userId);
            if (farmer == null) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            List<Order> orders = orderDAO.findByFarmerId(farmer.getFarmerId(), statusFilter);
            request.setAttribute("farmer", farmer);
            request.setAttribute("orders", orders);
            request.setAttribute("selectedStatus", statusFilter);
            CsrfUtil.getToken(request);

            request.getRequestDispatcher("/WEB-INF/views/farmer/orders.jsp").forward(request, response);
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
        String ctx = request.getContextPath();
        String path = request.getServletPath();

        if (!CsrfUtil.isValid(request)) {
            response.sendRedirect(ctx + "/farmer/orders?error=" + encode("Security token expired. Please try again."));
            return;
        }

        try {
            Farmer farmer = farmerDAO.findByUserId(userId);
            if (farmer == null) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            Integer orderId = ValidationUtil.parsePositiveInt(request.getParameter("orderId"));
            if (orderId == null) {
                response.sendRedirect(ctx + "/farmer/orders?error=" + encode("Invalid order ID."));
                return;
            }

            if ("/farmer/orders/status".equals(path)) {
                String newStatus = ValidationUtil.trimToNull(request.getParameter("orderStatus"));
                String expectedDate = ValidationUtil.trimToNull(request.getParameter("expectedDate"));
                if (newStatus == null || !ValidationUtil.ORDER_STATUSES.contains(newStatus)) {
                    response.sendRedirect(ctx + "/farmer/orders?error=" + encode("Invalid order status."));
                    return;
                }
                if (expectedDate != null) {
                    LocalDate d = ValidationUtil.parseIsoDate(expectedDate);
                    if (d == null) {
                        response.sendRedirect(ctx + "/farmer/orders?error=" + encode("Invalid expected delivery date format."));
                        return;
                    }
                    expectedDate = d.toString();
                }

                orderDAO.updateStatusByFarmer(orderId, farmer.getFarmerId(), newStatus, expectedDate);
                response.sendRedirect(ctx + "/farmer/orders?updated=" + orderId);
            } else if ("/farmer/orders/payment".equals(path)) {
                String paymentStatus = ValidationUtil.trimToNull(request.getParameter("paymentStatus"));
                if (paymentStatus == null || !ValidationUtil.PAYMENT_STATUSES.contains(paymentStatus)) {
                    response.sendRedirect(ctx + "/farmer/orders?error=" + encode("Invalid payment status."));
                    return;
                }
                boolean updated = orderDAO.updatePaymentStatusByFarmer(orderId, farmer.getFarmerId(), paymentStatus);
                if (updated) {
                    response.sendRedirect(ctx + "/farmer/orders?paymentUpdated=" + orderId);
                } else {
                    response.sendRedirect(ctx + "/farmer/orders?error=" + encode("Order not found or access denied."));
                }
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            response.sendRedirect(ctx + "/farmer/orders?error=" + encode(e.getMessage()));
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect(ctx + "/farmer/orders?error=" + encode("Unable to update order right now."));
        }
    }

    private String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}

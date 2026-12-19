package com.geberehub.controller;

import com.geberehub.dao.OrderDAO;
import com.geberehub.dao.ProductDAO;
import com.geberehub.model.DashboardStats;
import com.geberehub.model.Order;
import com.geberehub.model.Product;
import com.geberehub.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/buyer/dashboard")
public class BuyerDashboardServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        int buyerId = (Integer) session.getAttribute("userId");

        try {
            DashboardStats stats = orderDAO.getBuyerStats(buyerId);
            List<Order> recentOrders = orderDAO.findByBuyerId(buyerId);
            if (recentOrders.size() > 5) {
                recentOrders = recentOrders.subList(0, 5);
            }
            List<Product> featuredProducts = productDAO.findFeaturedAvailable(4);

            request.setAttribute("stats", stats);
            request.setAttribute("recentOrders", recentOrders);
            request.setAttribute("featuredProducts", featuredProducts);
            CsrfUtil.getToken(request);

            request.getRequestDispatcher("/WEB-INF/views/buyer/dashboard.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}

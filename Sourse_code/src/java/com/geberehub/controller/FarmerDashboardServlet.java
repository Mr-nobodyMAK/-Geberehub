package com.geberehub.controller;

import com.geberehub.dao.FarmerDAO;
import com.geberehub.dao.OrderDAO;
import com.geberehub.dao.ProductDAO;
import com.geberehub.model.DashboardStats;
import com.geberehub.model.Farmer;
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

@WebServlet("/farmer/dashboard")
public class FarmerDashboardServlet extends HttpServlet {

    private final FarmerDAO farmerDAO = new FarmerDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();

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
            session.setAttribute("farmerId", farmer.getFarmerId());
            session.setAttribute("farmName", farmer.getFarmName());
            session.setAttribute("farmerVerificationStatus", farmer.getVerificationStatus());

            DashboardStats stats = orderDAO.getFarmerStats(farmer.getFarmerId());
            List<Order> recentOrders = orderDAO.findByFarmerId(farmer.getFarmerId());
            if (recentOrders.size() > 5) {
                recentOrders = recentOrders.subList(0, 5);
            }
            List<Product> products = productDAO.findByFarmerId(farmer.getFarmerId());
            if (products.size() > 5) {
                products = products.subList(0, 5);
            }

            request.setAttribute("farmer", farmer);
            request.setAttribute("stats", stats);
            request.setAttribute("recentOrders", recentOrders);
            request.setAttribute("recentProducts", products);
            CsrfUtil.getToken(request);

            request.getRequestDispatcher("/WEB-INF/views/farmer/dashboard.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}

package com.geberehub.controller;

import com.geberehub.dao.CategoryDAO;
import com.geberehub.dao.OrderDAO;
import com.geberehub.dao.ProductDAO;
import com.geberehub.model.Category;
import com.geberehub.model.DashboardStats;
import com.geberehub.model.Product;
import com.geberehub.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet(urlPatterns = {"/home"})
public class HomeServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Category> categories = categoryDAO.findAll();
            List<Product> featuredProducts = productDAO.findFeaturedAvailable(8);
            DashboardStats stats = orderDAO.getAdminStats();

            request.setAttribute("categories", categories);
            request.setAttribute("featuredProducts", featuredProducts);
            request.setAttribute("stats", stats);
            CsrfUtil.getToken(request);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("dbWarning", "Database tables are not initialized yet. Run /setup-database if needed.");
        }

        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }
}

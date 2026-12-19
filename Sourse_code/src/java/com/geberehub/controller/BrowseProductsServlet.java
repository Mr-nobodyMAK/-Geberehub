package com.geberehub.controller;

import com.geberehub.dao.CategoryDAO;
import com.geberehub.dao.ProductDAO;
import com.geberehub.model.Category;
import com.geberehub.model.Product;
import com.geberehub.util.CsrfUtil;
import com.geberehub.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet(urlPatterns = {"/products", "/buyer/products"})
public class BrowseProductsServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String keyword = ValidationUtil.trimToNull(request.getParameter("q"));
        Integer categoryId = ValidationUtil.parsePositiveInt(request.getParameter("category"));
        String sortBy = ValidationUtil.trimToNull(request.getParameter("sort"));
        if (sortBy == null) {
            sortBy = "newest";
        }

        try {
            List<Category> categories = categoryDAO.findAll();
            List<Product> products = productDAO.searchProducts(keyword, categoryId, sortBy, 0);

            request.setAttribute("categories", categories);
            request.setAttribute("products", products);
            request.setAttribute("keyword", keyword);
            request.setAttribute("selectedCategoryId", categoryId);
            request.setAttribute("selectedSort", sortBy);
            CsrfUtil.getToken(request);

            String servletPath = request.getServletPath();
            if ("/buyer/products".equals(servletPath)) {
                request.getRequestDispatcher("/WEB-INF/views/buyer/products.jsp").forward(request, response);
            } else {
                request.getRequestDispatcher("/WEB-INF/views/public/products.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}

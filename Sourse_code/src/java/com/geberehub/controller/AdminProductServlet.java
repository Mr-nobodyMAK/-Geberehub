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
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

@WebServlet(urlPatterns = {
    "/admin/products",
    "/admin/products/status",
    "/admin/categories",
    "/admin/categories/save",
    "/admin/categories/delete"
})
public class AdminProductServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        CsrfUtil.getToken(request);

        try {
            List<Category> categories = categoryDAO.findAll();
            request.setAttribute("categories", categories);

            if ("/admin/categories".equals(path)) {
                request.getRequestDispatcher("/WEB-INF/views/admin/categories.jsp").forward(request, response);
                return;
            }

            String search = ValidationUtil.trimToNull(request.getParameter("q"));
            Integer categoryId = ValidationUtil.parsePositiveInt(request.getParameter("category"));
            String statusFilter = ValidationUtil.trimToNull(request.getParameter("status"));

            List<Product> products = productDAO.findAllForAdmin(search, categoryId, statusFilter);
            request.setAttribute("products", products);
            request.setAttribute("search", search);
            request.setAttribute("selectedCategoryId", categoryId);
            request.setAttribute("selectedStatus", statusFilter);

            request.getRequestDispatcher("/WEB-INF/views/admin/products.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        String ctx = request.getContextPath();

        if (!CsrfUtil.isValid(request)) {
            String back = path.contains("categories") ? "/admin/categories" : "/admin/products";
            response.sendRedirect(ctx + back + "?error=" + encode("Security token expired."));
            return;
        }

        try {
            if ("/admin/products/status".equals(path)) {
                Integer productId = ValidationUtil.parsePositiveInt(request.getParameter("productId"));
                String status = ValidationUtil.trimToNull(request.getParameter("productStatus"));
                if (productId == null || status == null || !ValidationUtil.PRODUCT_STATUSES.contains(status)) {
                    response.sendRedirect(ctx + "/admin/products?error=" + encode("Invalid product status request."));
                    return;
                }
                productDAO.updateProductStatusByAdmin(productId, status);
                response.sendRedirect(ctx + "/admin/products?updated=" + productId);
            } else if ("/admin/categories/save".equals(path)) {
                Integer categoryId = ValidationUtil.parsePositiveInt(request.getParameter("categoryId"));
                String name = ValidationUtil.trimToNull(request.getParameter("categoryName"));
                String description = ValidationUtil.trimToNull(request.getParameter("description"));

                if (name == null || name.length() < 2 || name.length() > 80) {
                    response.sendRedirect(ctx + "/admin/categories?error=" + encode("Category name must be 2 to 80 characters."));
                    return;
                }

                Category c = new Category(name, description);
                if (categoryId != null) {
                    c.setCategoryId(categoryId);
                    categoryDAO.updateCategory(c);
                } else {
                    categoryDAO.addCategory(c);
                }
                response.sendRedirect(ctx + "/admin/categories?saved=1");
            } else if ("/admin/categories/delete".equals(path)) {
                Integer categoryId = ValidationUtil.parsePositiveInt(request.getParameter("categoryId"));
                if (categoryId == null) {
                    response.sendRedirect(ctx + "/admin/categories?error=" + encode("Invalid category ID."));
                    return;
                }
                if (categoryDAO.isCategoryInUse(categoryId)) {
                    response.sendRedirect(ctx + "/admin/categories?error=" + encode("Cannot delete a category that is currently used by products."));
                    return;
                }
                categoryDAO.deleteCategory(categoryId);
                response.sendRedirect(ctx + "/admin/categories?deleted=1");
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            String back = path.contains("categories") ? "/admin/categories" : "/admin/products";
            response.sendRedirect(ctx + back + "?error=" + encode("Operation failed. Name may already exist."));
        }
    }

    private String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}

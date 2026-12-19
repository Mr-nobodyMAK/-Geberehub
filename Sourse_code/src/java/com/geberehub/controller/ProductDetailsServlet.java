package com.geberehub.controller;

import com.geberehub.dao.ProductDAO;
import com.geberehub.dao.UserDAO;
import com.geberehub.model.Product;
import com.geberehub.model.User;
import com.geberehub.util.CsrfUtil;
import com.geberehub.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"/product", "/buyer/product"})
public class ProductDetailsServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer productId = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (productId == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            Product product = productDAO.findPublicAvailableById(productId);
            if (product == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            request.setAttribute("product", product);
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("userId") != null
                    && "BUYER".equals(session.getAttribute("userRole"))) {
                User buyer = userDAO.findById((Integer) session.getAttribute("userId"));
                if (buyer != null && buyer.getAddress() != null) {
                    request.setAttribute("defaultDeliveryAddress", buyer.getAddress());
                }
            }
            CsrfUtil.getToken(request);

            if ("/buyer/product".equals(request.getServletPath())) {
                request.getRequestDispatcher("/WEB-INF/views/buyer/product-details.jsp").forward(request, response);
            } else {
                request.getRequestDispatcher("/WEB-INF/views/public/product-details.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}

package com.geberehub.controller;

import com.geberehub.dao.OrderDAO;
import com.geberehub.dao.ProductDAO;
import com.geberehub.model.Order;
import com.geberehub.model.Product;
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
import java.util.List;

@WebServlet(urlPatterns = {"/buyer/orders", "/buyer/orders/place", "/buyer/orders/cancel"})
public class OrderServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        int buyerId = (Integer) session.getAttribute("userId");

        try {
            List<Order> orders = orderDAO.findByBuyerId(buyerId);
            request.setAttribute("orders", orders);
            CsrfUtil.getToken(request);
            request.getRequestDispatcher("/WEB-INF/views/buyer/orders.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        int buyerId = (Integer) session.getAttribute("userId");
        String ctx = request.getContextPath();
        String path = request.getServletPath();

        if (!CsrfUtil.isValid(request)) {
            response.sendRedirect(ctx + "/buyer/orders?error=" + encode("Security token expired. Please try again."));
            return;
        }

        if ("/buyer/orders/place".equals(path)) {
            handlePlaceOrder(request, response, buyerId, ctx);
        } else if ("/buyer/orders/cancel".equals(path)) {
            handleCancelOrder(request, response, buyerId, ctx);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handlePlaceOrder(HttpServletRequest request, HttpServletResponse response, int buyerId, String ctx)
            throws ServletException, IOException {
        Integer productId = ValidationUtil.parsePositiveInt(request.getParameter("productId"));
        Double quantity = ValidationUtil.parsePositiveDouble(request.getParameter("quantity"));
        String deliveryAddress = ValidationUtil.trimToNull(request.getParameter("deliveryAddress"));
        String paymentMethod = ValidationUtil.trimToNull(request.getParameter("paymentMethod"));
        String orderNotes = ValidationUtil.trimToNull(request.getParameter("orderNotes"));
        if (orderNotes != null && orderNotes.length() > 500) {
            orderNotes = orderNotes.substring(0, 500);
        }

        if (productId == null) {
            response.sendRedirect(ctx + "/buyer/products?error=" + encode("Invalid product selected."));
            return;
        }

        if (quantity == null || quantity <= 0) {
            forwardBackToProduct(request, response, productId, "Please enter a valid quantity greater than zero.");
            return;
        }

        if (deliveryAddress == null || deliveryAddress.length() < 5 || deliveryAddress.length() > 300) {
            forwardBackToProduct(request, response, productId, "Please enter a complete delivery address (5 to 300 characters).");
            return;
        }

        if (paymentMethod == null || !ValidationUtil.PAYMENT_METHODS.contains(paymentMethod)) {
            paymentMethod = "CASH";
        }

        try {
            int orderId = orderDAO.createOrder(buyerId, productId, quantity, deliveryAddress, paymentMethod, orderNotes);
            response.sendRedirect(ctx + "/buyer/orders?placed=" + orderId);
        } catch (IllegalArgumentException | IllegalStateException e) {
            forwardBackToProduct(request, response, productId, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            forwardBackToProduct(request, response, productId, "Could not place pre-order due to a database error.");
        }
    }

    private void handleCancelOrder(HttpServletRequest request, HttpServletResponse response, int buyerId, String ctx)
            throws IOException {
        Integer orderId = ValidationUtil.parsePositiveInt(request.getParameter("orderId"));
        if (orderId == null) {
            response.sendRedirect(ctx + "/buyer/orders?error=" + encode("Invalid order ID."));
            return;
        }
        try {
            orderDAO.cancelOrderByBuyer(orderId, buyerId);
            response.sendRedirect(ctx + "/buyer/orders?cancelled=" + orderId);
        } catch (IllegalArgumentException | IllegalStateException e) {
            response.sendRedirect(ctx + "/buyer/orders?error=" + encode(e.getMessage()));
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect(ctx + "/buyer/orders?error=" + encode("Failed to cancel order."));
        }
    }

    private void forwardBackToProduct(HttpServletRequest request, HttpServletResponse response,
                                      int productId, String errorMsg) throws ServletException, IOException {
        try {
            Product product = productDAO.findPublicAvailableById(productId);
            if (product == null) {
                response.sendRedirect(request.getContextPath() + "/buyer/products?error=" + encode(errorMsg));
                return;
            }
            request.setAttribute("product", product);
            request.setAttribute("error", errorMsg);
            CsrfUtil.getToken(request);
            request.getRequestDispatcher("/WEB-INF/views/buyer/product-details.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}

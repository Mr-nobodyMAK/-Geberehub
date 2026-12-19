package com.geberehub.controller;

import com.geberehub.dao.CategoryDAO;
import com.geberehub.dao.FarmerDAO;
import com.geberehub.dao.ProductDAO;
import com.geberehub.dao.ProductImageDAO;
import com.geberehub.model.Category;
import com.geberehub.model.Farmer;
import com.geberehub.model.Product;
import com.geberehub.model.ProductImage;
import com.geberehub.util.CsrfUtil;
import com.geberehub.util.FileUploadUtil;
import com.geberehub.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@WebServlet(urlPatterns = {
    "/farmer/products",
    "/farmer/products/add",
    "/farmer/products/edit",
    "/farmer/products/delete",
    "/farmer/products/status",
    "/farmer/products/image/delete",
    "/farmer/products/image/primary"
})
@MultipartConfig(
    fileSizeThreshold = 512 * 1024,
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 32 * 1024 * 1024
)
public class ProductServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final ProductImageDAO productImageDAO = new ProductImageDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final FarmerDAO farmerDAO = new FarmerDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        int userId = (Integer) session.getAttribute("userId");
        String path = request.getServletPath();
        String ctx = request.getContextPath();

        try {
            Farmer farmer = farmerDAO.findByUserId(userId);
            if (farmer == null) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            request.setAttribute("farmer", farmer);
            CsrfUtil.getToken(request);

            if ("/farmer/products".equals(path)) {
                List<Product> products = productDAO.findByFarmerId(farmer.getFarmerId());
                request.setAttribute("products", products);
                request.getRequestDispatcher("/WEB-INF/views/farmer/products.jsp").forward(request, response);
                return;
            }

            if (!"APPROVED".equals(farmer.getVerificationStatus())) {
                response.sendRedirect(ctx + "/farmer/products?error="
                        + encode("Only administrator-approved farmers can add or edit products."));
                return;
            }

            List<Category> categories = categoryDAO.findAll();
            request.setAttribute("categories", categories);

            if ("/farmer/products/add".equals(path)) {
                request.getRequestDispatcher("/WEB-INF/views/farmer/add-product.jsp").forward(request, response);
            } else if ("/farmer/products/edit".equals(path)) {
                Integer productId = ValidationUtil.parsePositiveInt(request.getParameter("id"));
                if (productId == null) {
                    response.sendRedirect(ctx + "/farmer/products?error=" + encode("Invalid product ID."));
                    return;
                }
                Product product = productDAO.findById(productId);
                if (product == null || product.getFarmerId() != farmer.getFarmerId()) {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    request.getRequestDispatcher("/WEB-INF/views/errors/403.jsp").forward(request, response);
                    return;
                }
                request.setAttribute("product", product);
                request.getRequestDispatcher("/WEB-INF/views/farmer/edit-product.jsp").forward(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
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
        String path = request.getServletPath();
        String ctx = request.getContextPath();

        try {
            if (!CsrfUtil.isValid(request)) {
                response.sendRedirect(ctx + "/farmer/products?error=" + encode("Security token expired. Please try again."));
                return;
            }

            Farmer farmer = farmerDAO.findByUserId(userId);
            if (farmer == null) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            if ("/farmer/products/delete".equals(path)) {
                handleDelete(request, response, farmer, ctx);
                return;
            }

            if (!"APPROVED".equals(farmer.getVerificationStatus())) {
                response.sendRedirect(ctx + "/farmer/products?error="
                        + encode("Only approved farmers can publish or modify products."));
                return;
            }

            if ("/farmer/products/add".equals(path)) {
                handleAdd(request, response, farmer, ctx);
            } else if ("/farmer/products/edit".equals(path)) {
                handleEdit(request, response, farmer, ctx);
            } else if ("/farmer/products/status".equals(path)) {
                handleStatusToggle(request, response, farmer, ctx);
            } else if ("/farmer/products/image/delete".equals(path)) {
                handleImageDelete(request, response, farmer, ctx);
            } else if ("/farmer/products/image/primary".equals(path)) {
                handleImagePrimary(request, response, farmer, ctx);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            String msg = e.getMessage();
            if (msg != null && msg.toLowerCase().contains("size")) {
                msg = "Each uploaded image must be 5 MB or less.";
            }
            request.setAttribute("error", msg != null ? msg : "Invalid product submission.");
            reloadFormOnError(request, response, path);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Unable to save product due to a database error.");
            reloadFormOnError(request, response, path);
        }
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response, Farmer farmer, String ctx)
            throws ServletException, IOException, SQLException {
        Product parsed = parseAndValidateProduct(request, false);
        parsed.setFarmerId(farmer.getFarmerId());

        Collection<Part> parts = getSafeParts(request);
        List<String> uploaded = FileUploadUtil.saveMultipleImages(
                parts, "productImages", "products", "prod", FileUploadUtil.MAX_PRODUCT_IMAGES);
        if (uploaded.isEmpty()) {
            // Also accept legacy single field name productImage if submitted
            uploaded = FileUploadUtil.saveMultipleImages(
                    parts, "productImage", "products", "prod", FileUploadUtil.MAX_PRODUCT_IMAGES);
        }

        if (!uploaded.isEmpty()) {
            parsed.setProductImage(uploaded.get(0));
        }

        try {
            int productId = productDAO.addProduct(parsed);
            if (productId > 0 && !uploaded.isEmpty()) {
                productImageDAO.addImages(productId, uploaded);
            }
        } catch (SQLException e) {
            for (String p : uploaded) {
                FileUploadUtil.deleteImageQuietly(p);
            }
            throw e;
        }
        response.sendRedirect(ctx + "/farmer/products?saved=1");
    }

    private void handleEdit(HttpServletRequest request, HttpServletResponse response, Farmer farmer, String ctx)
            throws ServletException, IOException, SQLException {
        Integer productId = ValidationUtil.parsePositiveInt(request.getParameter("productId"));
        if (productId == null) {
            response.sendRedirect(ctx + "/farmer/products?error=" + encode("Invalid product ID."));
            return;
        }
        Product existing = productDAO.findById(productId);
        if (existing == null || existing.getFarmerId() != farmer.getFarmerId()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.getRequestDispatcher("/WEB-INF/views/errors/403.jsp").forward(request, response);
            return;
        }

        Product parsed = parseAndValidateProduct(request, true);
        parsed.setProductId(productId);
        parsed.setFarmerId(farmer.getFarmerId());
        parsed.setProductImage(existing.getProductImage());

        int currentCount = productImageDAO.countByProductId(productId);
        int remainingSlots = Math.max(0, FileUploadUtil.MAX_PRODUCT_IMAGES - currentCount);

        Collection<Part> parts = getSafeParts(request);
        List<String> newUploads = FileUploadUtil.saveMultipleImages(
                parts, "productImages", "products", "prod", Math.max(1, remainingSlots));
        if (newUploads.isEmpty()) {
            newUploads = FileUploadUtil.saveMultipleImages(
                    parts, "productImage", "products", "prod", Math.max(1, remainingSlots));
        }

        if (!newUploads.isEmpty() && currentCount + newUploads.size() > FileUploadUtil.MAX_PRODUCT_IMAGES) {
            for (String p : newUploads) {
                FileUploadUtil.deleteImageQuietly(p);
            }
            throw new IllegalArgumentException("A product can have at most "
                    + FileUploadUtil.MAX_PRODUCT_IMAGES + " images. Remove an existing image first.");
        }

        if (parsed.getProductImage() == null && !newUploads.isEmpty()) {
            parsed.setProductImage(newUploads.get(0));
        }

        productDAO.updateProduct(parsed);
        if (!newUploads.isEmpty()) {
            productImageDAO.addImages(productId, newUploads);
        }
        response.sendRedirect(ctx + "/farmer/products/edit?id=" + productId + "&updated=1");
    }

    private void handleImageDelete(HttpServletRequest request, HttpServletResponse response, Farmer farmer, String ctx)
            throws IOException, SQLException {
        Integer productId = ValidationUtil.parsePositiveInt(request.getParameter("productId"));
        Integer imageId = ValidationUtil.parsePositiveInt(request.getParameter("imageId"));
        if (productId == null || imageId == null) {
            response.sendRedirect(ctx + "/farmer/products?error=" + encode("Invalid image request."));
            return;
        }
        String deletedPath = productImageDAO.deleteImage(imageId, productId, farmer.getFarmerId());
        if (deletedPath == null) {
            response.sendRedirect(ctx + "/farmer/products/edit?id=" + productId + "&error=" + encode("Image not found or access denied."));
            return;
        }
        FileUploadUtil.deleteImageQuietly(deletedPath);
        response.sendRedirect(ctx + "/farmer/products/edit?id=" + productId + "&deleted=1");
    }

    private void handleImagePrimary(HttpServletRequest request, HttpServletResponse response, Farmer farmer, String ctx)
            throws IOException, SQLException {
        Integer productId = ValidationUtil.parsePositiveInt(request.getParameter("productId"));
        Integer imageId = ValidationUtil.parsePositiveInt(request.getParameter("imageId"));
        if (productId == null || imageId == null) {
            response.sendRedirect(ctx + "/farmer/products?error=" + encode("Invalid image request."));
            return;
        }
        boolean ok = productImageDAO.setPrimaryImage(imageId, productId, farmer.getFarmerId());
        if (ok) {
            response.sendRedirect(ctx + "/farmer/products/edit?id=" + productId + "&updated=1");
        } else {
            response.sendRedirect(ctx + "/farmer/products/edit?id=" + productId + "&error=" + encode("Unable to update primary image."));
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response, Farmer farmer, String ctx)
            throws IOException, SQLException {
        Integer productId = ValidationUtil.parsePositiveInt(request.getParameter("productId"));
        if (productId == null) {
            response.sendRedirect(ctx + "/farmer/products?error=" + encode("Invalid product ID."));
            return;
        }
        Product existing = productDAO.findById(productId);
        if (existing == null || existing.getFarmerId() != farmer.getFarmerId()) {
            response.sendRedirect(ctx + "/farmer/products?error=" + encode("Product not found or access denied."));
            return;
        }

        if (productDAO.isProductInOrders(productId)) {
            productDAO.updateProductStatusByFarmer(productId, farmer.getFarmerId(), "INACTIVE");
            response.sendRedirect(ctx + "/farmer/products?deactivated=1");
        } else {
            List<ProductImage> imgs = existing.getImages();
            productDAO.deleteProduct(productId, farmer.getFarmerId());
            FileUploadUtil.deleteImageQuietly(existing.getProductImage());
            if (imgs != null) {
                for (ProductImage img : imgs) {
                    FileUploadUtil.deleteImageQuietly(img.getImagePath());
                }
            }
            response.sendRedirect(ctx + "/farmer/products?deleted=1");
        }
    }

    private void handleStatusToggle(HttpServletRequest request, HttpServletResponse response, Farmer farmer, String ctx)
            throws IOException, SQLException {
        Integer productId = ValidationUtil.parsePositiveInt(request.getParameter("productId"));
        String status = ValidationUtil.trimToNull(request.getParameter("productStatus"));
        if (productId == null || status == null || !ValidationUtil.PRODUCT_STATUSES.contains(status)) {
            response.sendRedirect(ctx + "/farmer/products?error=" + encode("Invalid product status request."));
            return;
        }
        Product existing = productDAO.findById(productId);
        if (existing == null || existing.getFarmerId() != farmer.getFarmerId()) {
            response.sendRedirect(ctx + "/farmer/products?error=" + encode("Access denied."));
            return;
        }
        if ("AVAILABLE".equals(status) && existing.getQuantityAvailable() <= 0) {
            response.sendRedirect(ctx + "/farmer/products?error=" + encode("Update stock above 0 before setting status to AVAILABLE."));
            return;
        }
        productDAO.updateProductStatusByFarmer(productId, farmer.getFarmerId(), status);
        response.sendRedirect(ctx + "/farmer/products?updated=1");
    }

    private Product parseAndValidateProduct(HttpServletRequest request, boolean isEdit) throws SQLException {
        String productName = ValidationUtil.trimToNull(request.getParameter("productName"));
        Integer categoryId = ValidationUtil.parsePositiveInt(request.getParameter("categoryId"));
        String description = ValidationUtil.trimToNull(request.getParameter("description"));
        Double price = ValidationUtil.parseNonNegativeDouble(request.getParameter("price"));
        Double quantity = ValidationUtil.parseNonNegativeDouble(request.getParameter("quantityAvailable"));
        String unit = ValidationUtil.trimToNull(request.getParameter("unit"));
        String harvestDateStr = ValidationUtil.trimToNull(request.getParameter("harvestDate"));
        String status = ValidationUtil.trimToNull(request.getParameter("productStatus"));

        if (productName == null || productName.length() < 2 || productName.length() > 120) {
            throw new IllegalArgumentException("Product name must be between 2 and 120 characters.");
        }
        if (categoryId == null || categoryDAO.findById(categoryId) == null) {
            throw new IllegalArgumentException("Please select a valid product category.");
        }
        if (price == null || price <= 0) {
            throw new IllegalArgumentException("Price must be a valid positive amount.");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("Available quantity cannot be negative.");
        }
        if (unit == null || !ValidationUtil.ALLOWED_UNITS.contains(unit.toLowerCase())) {
            throw new IllegalArgumentException("Please select a valid measurement unit.");
        }
        LocalDate parsedDate = ValidationUtil.parseIsoDate(harvestDateStr);
        if (parsedDate == null) {
            throw new IllegalArgumentException("Please enter a valid expected harvest date (YYYY-MM-DD).");
        }

        String finalStatus;
        if (isEdit && status != null && ValidationUtil.PRODUCT_STATUSES.contains(status)) {
            finalStatus = (quantity <= 0 && "AVAILABLE".equals(status)) ? "SOLD_OUT" : status;
        } else {
            finalStatus = quantity > 0 ? "AVAILABLE" : "SOLD_OUT";
        }

        Product p = new Product();
        p.setCategoryId(categoryId);
        p.setProductName(productName);
        p.setDescription(description);
        p.setPrice(Math.round(price * 100.0) / 100.0);
        p.setQuantityAvailable(quantity);
        p.setUnit(unit.toLowerCase());
        p.setHarvestDate(parsedDate.toString());
        p.setProductStatus(finalStatus);
        return p;
    }

    private Collection<Part> getSafeParts(HttpServletRequest request) throws IOException, ServletException {
        String ct = request.getContentType();
        if (ct != null && ct.toLowerCase().startsWith("multipart/")) {
            return request.getParts();
        }
        return java.util.Collections.emptyList();
    }

    private void reloadFormOnError(HttpServletRequest request, HttpServletResponse response, String path)
            throws ServletException, IOException {
        try {
            request.setAttribute("categories", categoryDAO.findAll());
            CsrfUtil.getToken(request);
            if ("/farmer/products/edit".equals(path)) {
                Integer productId = ValidationUtil.parsePositiveInt(request.getParameter("productId"));
                if (productId != null) {
                    request.setAttribute("product", productDAO.findById(productId));
                }
                request.getRequestDispatcher("/WEB-INF/views/farmer/edit-product.jsp").forward(request, response);
            } else {
                request.getRequestDispatcher("/WEB-INF/views/farmer/add-product.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}

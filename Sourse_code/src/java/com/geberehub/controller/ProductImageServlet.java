package com.geberehub.controller;

import com.geberehub.config.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.regex.Pattern;

/**
 * Safely serves uploaded JPEG, PNG, and WebP images stored outside the temporary build folder.
 * Prevents path traversal and script execution.
 */
@WebServlet("/uploads/*")
public class ProductImageServlet extends HttpServlet {

    private static final Pattern SAFE_REL_PATH =
            Pattern.compile("^(?:(?:profiles|farms|products)/)?[A-Za-z0-9_\\-]+\\.(?:jpg|jpeg|png|webp)$",
                    Pattern.CASE_INSENSITIVE);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String relPath = pathInfo.substring(1).replace('\\', '/');
        if (!SAFE_REL_PATH.matcher(relPath).matches()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        String lower = relPath.toLowerCase();
        String contentType;
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            contentType = "image/jpeg";
        } else if (lower.endsWith(".png")) {
            contentType = "image/png";
        } else if (lower.endsWith(".webp")) {
            contentType = "image/webp";
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        File root = DBConnection.getUploadRootDir();
        File file = new File(root, relPath);
        if (!file.exists() || !file.isFile()) {
            if (!relPath.contains("/")) {
                file = new File(DBConnection.getLegacyProductUploadDir(), relPath);
            } else if (relPath.startsWith("products/")) {
                file = new File(DBConnection.getLegacyProductUploadDir(), relPath.substring("products/".length()));
            }
        }
        if (!file.exists() || !file.isFile()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String canonicalFile = file.getCanonicalPath();
        String canonicalRoot = root.getCanonicalPath();
        String canonicalLegacy = DBConnection.getLegacyProductUploadDir().getCanonicalPath();
        if (!canonicalFile.startsWith(canonicalRoot + File.separator)
                && !canonicalFile.startsWith(canonicalLegacy + File.separator)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        response.setContentType(contentType);
        response.setContentLengthLong(file.length());
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Content-Disposition", "inline");
        response.setHeader("Cache-Control", "public, max-age=86400");
        Files.copy(file.toPath(), response.getOutputStream());
    }
}

package com.geberehub.util;

import com.geberehub.config.DBConnection;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Validates and saves uploaded images securely (JPEG, PNG, WebP only).
 */
public final class FileUploadUtil {

    public static final long MAX_IMAGE_BYTES = 5L * 1024L * 1024L; // 5 MB
    public static final int MAX_PRODUCT_IMAGES = 6;
    private static final Set<String> ALLOWED_EXTENSIONS =
            new HashSet<>(Arrays.asList(".jpg", ".jpeg", ".png", ".webp"));

    private FileUploadUtil() {
    }

    public static String saveProductImage(Part filePart) throws IOException {
        return saveImage(filePart, "products", "prod");
    }

    public static String saveImage(Part filePart, String categorySubdir, String prefix) throws IOException {
        if (filePart == null || filePart.getSize() <= 0) {
            return null;
        }
        String submitted = filePart.getSubmittedFileName();
        if (submitted == null || submitted.trim().isEmpty()) {
            return null;
        }
        if (filePart.getSize() > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException("Image '" + safeDisplayName(submitted) + "' exceeds the 5 MB size limit.");
        }

        String baseName = new File(submitted).getName().toLowerCase();
        int dotIdx = baseName.lastIndexOf('.');
        if (dotIdx < 0) {
            throw new IllegalArgumentException("Image file must have a valid extension (.jpg, .jpeg, .png, .webp).");
        }
        String ext = baseName.substring(dotIdx);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Unsupported image format. Only JPEG, PNG, and WebP images are allowed.");
        }

        byte[] header = new byte[12];
        int read;
        try (InputStream in = filePart.getInputStream()) {
            read = in.read(header);
        }
        String detectedExt = detectImageExtension(header, read);
        if (detectedExt == null) {
            throw new IllegalArgumentException("Uploaded file '" + safeDisplayName(submitted) + "' is not a valid JPEG, PNG, or WebP image.");
        }

        String cleanSubdir = sanitizeSubdir(categorySubdir);
        String safeFileName = prefix + "_" + UUID.randomUUID().toString().replace("-", "") + detectedExt;
        File targetDir = DBConnection.getUploadSubDir(cleanSubdir);
        File target = new File(targetDir, safeFileName);
        try (InputStream in = filePart.getInputStream()) {
            Files.copy(in, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        return cleanSubdir + "/" + safeFileName;
    }

    public static List<String> saveMultipleImages(Collection<Part> parts, String fieldName,
                                                  String categorySubdir, String prefix, int maxAllowed)
            throws IOException {
        List<String> saved = new ArrayList<>();
        if (parts == null) {
            return saved;
        }
        try {
            for (Part part : parts) {
                if (part == null || !fieldName.equals(part.getName())) {
                    continue;
                }
                if (part.getSize() <= 0 || part.getSubmittedFileName() == null
                        || part.getSubmittedFileName().trim().isEmpty()) {
                    continue;
                }
                if (saved.size() >= maxAllowed) {
                    throw new IllegalArgumentException("You can upload at most " + maxAllowed + " images.");
                }
                String path = saveImage(part, categorySubdir, prefix);
                if (path != null) {
                    saved.add(path);
                }
            }
            return saved;
        } catch (RuntimeException | IOException e) {
            for (String path : saved) {
                deleteImageQuietly(path);
            }
            throw e;
        }
    }

    public static void deleteProductImageQuietly(String relativePath) {
        deleteImageQuietly(relativePath);
    }

    public static void deleteImageQuietly(String relativePath) {
        if (relativePath == null || relativePath.trim().isEmpty()) {
            return;
        }
        String clean = relativePath.trim().replace('\\', '/');
        if (clean.contains("..") || clean.startsWith("/")) {
            return;
        }
        File root = DBConnection.getUploadRootDir();
        File file = new File(root, clean);
        try {
            String rootCanonical = root.getCanonicalPath();
            String fileCanonical = file.getCanonicalPath();
            if (fileCanonical.startsWith(rootCanonical + File.separator) && file.exists() && file.isFile()) {
                file.delete();
                return;
            }
        } catch (IOException ignored) {
            return;
        }

        if (!clean.contains("/")) {
            File legacy = new File(DBConnection.getLegacyProductUploadDir(), clean);
            if (legacy.exists() && legacy.isFile()) {
                legacy.delete();
            }
        }
    }

    private static String sanitizeSubdir(String subdir) {
        if ("profiles".equals(subdir) || "farms".equals(subdir) || "products".equals(subdir)) {
            return subdir;
        }
        return "products";
    }

    private static String safeDisplayName(String submitted) {
        return new File(submitted).getName();
    }

    private static String detectImageExtension(byte[] header, int len) {
        if (len >= 3 && (header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }
        if (len >= 8 && (header[0] & 0xFF) == 0x89 && header[1] == 'P' && header[2] == 'N' && header[3] == 'G'
                && header[4] == 0x0D && header[5] == 0x0A && header[6] == 0x1A && header[7] == 0x0A) {
            return ".png";
        }
        if (len >= 12 && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P') {
            return ".webp";
        }
        return null;
    }
}

package com.geberehub.util;

import java.text.DecimalFormat;

/**
 * Output escaping and formatting helpers for JSP views.
 */
public final class HtmlUtil {

    private HtmlUtil() {
    }

    public static String escape(String input) {
        if (input == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '&':
                    sb.append("&amp;");
                    break;
                case '<':
                    sb.append("&lt;");
                    break;
                case '>':
                    sb.append("&gt;");
                    break;
                case '"':
                    sb.append("&quot;");
                    break;
                case '\'':
                    sb.append("&#x27;");
                    break;
                case '/':
                    sb.append("&#x2F;");
                    break;
                default:
                    sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String formatMoney(double amount) {
        DecimalFormat df = new DecimalFormat("#,##0.00");
        return df.format(amount) + " ETB";
    }

    public static String formatQty(double qty) {
        if (qty == Math.floor(qty) && !Double.isInfinite(qty)) {
            return String.valueOf((long) qty);
        }
        DecimalFormat df = new DecimalFormat("0.##");
        return df.format(qty);
    }

    public static String badgeClass(String status) {
        if (status == null) {
            return "badge-neutral";
        }
        switch (status.toUpperCase()) {
            case "ACTIVE":
            case "APPROVED":
            case "AVAILABLE":
            case "DELIVERED":
            case "PAID":
                return "badge-success";
            case "PENDING":
            case "CONFIRMED":
            case "PREPARING":
                return "badge-warning";
            case "READY":
            case "SHIPPED":
            case "IN_TRANSIT":
                return "badge-info";
            case "SUSPENDED":
            case "REJECTED":
            case "SOLD_OUT":
            case "CANCELLED":
            case "REFUNDED":
            case "UNPAID":
            case "INACTIVE":
                return "badge-danger";
            default:
                return "badge-neutral";
        }
    }

    public static String profileImageUrl(String contextPath, String profileImage) {
        if (profileImage != null && !profileImage.trim().isEmpty()) {
            String trimmed = profileImage.trim().replace('\\', '/');
            if (trimmed.startsWith("assets/")) {
                return contextPath + "/" + trimmed;
            }
            return contextPath + "/uploads/" + escapePath(trimmed);
        }
        return contextPath + "/assets/images/default-avatar.svg";
    }

    public static String farmImageUrl(String contextPath, String farmImage) {
        if (farmImage != null && !farmImage.trim().isEmpty()) {
            String trimmed = farmImage.trim().replace('\\', '/');
            if (trimmed.startsWith("assets/")) {
                return contextPath + "/" + trimmed;
            }
            return contextPath + "/uploads/" + escapePath(trimmed);
        }
        return contextPath + "/assets/images/default-farm.svg";
    }

    public static String productImageUrl(String contextPath, String productImage, String categoryName) {
        if (productImage != null && !productImage.trim().isEmpty()) {
            String trimmed = productImage.trim().replace('\\', '/');
            if (trimmed.startsWith("assets/")) {
                return contextPath + "/" + trimmed;
            }
            return contextPath + "/uploads/" + escapePath(trimmed);
        }
        String cat = categoryName == null ? "" : categoryName.trim().toLowerCase();
        switch (cat) {
            case "vegetables":
                return contextPath + "/assets/images/vegetables.svg";
            case "fruits":
                return contextPath + "/assets/images/fruits.svg";
            case "grains":
                return contextPath + "/assets/images/grains.svg";
            case "dairy":
                return contextPath + "/assets/images/dairy.svg";
            case "poultry":
                return contextPath + "/assets/images/poultry.svg";
            case "legumes":
                return contextPath + "/assets/images/legumes.svg";
            default:
                return contextPath + "/assets/images/default-product.svg";
        }
    }

    private static String escapePath(String path) {
        String[] parts = path.split("/");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                sb.append('/');
            }
            sb.append(escape(parts[i]));
        }
        return sb.toString();
    }
}

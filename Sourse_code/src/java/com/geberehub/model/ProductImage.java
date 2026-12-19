package com.geberehub.model;

/**
 * Represents an uploaded image associated with an agricultural product.
 */
public class ProductImage {

    private int imageId;
    private int productId;
    private String imagePath;
    private boolean primary;
    private int displayOrder;
    private String createdAt;

    public ProductImage() {
    }

    public ProductImage(int productId, String imagePath, boolean primary, int displayOrder) {
        this.productId = productId;
        this.imagePath = imagePath;
        this.primary = primary;
        this.displayOrder = displayOrder;
    }

    public int getImageId() {
        return imageId;
    }

    public void setImageId(int imageId) {
        this.imageId = imageId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean isPrimary() {
        return primary;
    }

    public void setPrimary(boolean primary) {
        this.primary = primary;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}

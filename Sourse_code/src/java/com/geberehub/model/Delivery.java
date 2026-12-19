package com.geberehub.model;

public class Delivery {

    private int deliveryId;
    private int orderId;
    private String deliveryStatus;
    private String expectedDate;
    private String deliveredAt;

    public Delivery() {
    }

    public Delivery(int orderId, String deliveryStatus, String expectedDate) {
        this.orderId = orderId;
        this.deliveryStatus = deliveryStatus;
        this.expectedDate = expectedDate;
    }

    public int getDeliveryId() {
        return deliveryId;
    }

    public void setDeliveryId(int deliveryId) {
        this.deliveryId = deliveryId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public String getExpectedDate() {
        return expectedDate;
    }

    public void setExpectedDate(String expectedDate) {
        this.expectedDate = expectedDate;
    }

    public String getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(String deliveredAt) {
        this.deliveredAt = deliveredAt;
    }
}

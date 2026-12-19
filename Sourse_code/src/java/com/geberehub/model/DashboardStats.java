package com.geberehub.model;

/**
 * Holds aggregated dashboard statistics for Admin, Farmer, and Buyer views.
 */
public class DashboardStats {

    private int totalUsers;
    private int totalBuyers;
    private int totalFarmers;
    private int pendingFarmers;
    private int approvedFarmers;
    private int totalProducts;
    private int availableProducts;
    private int totalOrders;
    private int pendingOrders;
    private int completedOrders;
    private int cancelledOrders;
    private double totalRevenue;
    private double paidRevenue;

    public int getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(int totalUsers) {
        this.totalUsers = totalUsers;
    }

    public int getTotalBuyers() {
        return totalBuyers;
    }

    public void setTotalBuyers(int totalBuyers) {
        this.totalBuyers = totalBuyers;
    }

    public int getTotalFarmers() {
        return totalFarmers;
    }

    public void setTotalFarmers(int totalFarmers) {
        this.totalFarmers = totalFarmers;
    }

    public int getPendingFarmers() {
        return pendingFarmers;
    }

    public void setPendingFarmers(int pendingFarmers) {
        this.pendingFarmers = pendingFarmers;
    }

    public int getApprovedFarmers() {
        return approvedFarmers;
    }

    public void setApprovedFarmers(int approvedFarmers) {
        this.approvedFarmers = approvedFarmers;
    }

    public int getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(int totalProducts) {
        this.totalProducts = totalProducts;
    }

    public int getAvailableProducts() {
        return availableProducts;
    }

    public void setAvailableProducts(int availableProducts) {
        this.availableProducts = availableProducts;
    }

    public int getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }

    public int getPendingOrders() {
        return pendingOrders;
    }

    public void setPendingOrders(int pendingOrders) {
        this.pendingOrders = pendingOrders;
    }

    public int getCompletedOrders() {
        return completedOrders;
    }

    public void setCompletedOrders(int completedOrders) {
        this.completedOrders = completedOrders;
    }

    public int getCancelledOrders() {
        return cancelledOrders;
    }

    public void setCancelledOrders(int cancelledOrders) {
        this.cancelledOrders = cancelledOrders;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public double getPaidRevenue() {
        return paidRevenue;
    }

    public void setPaidRevenue(double paidRevenue) {
        this.paidRevenue = paidRevenue;
    }
}

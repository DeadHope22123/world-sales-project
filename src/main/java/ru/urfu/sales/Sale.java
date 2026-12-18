package ru.urfu.sales;

import java.time.LocalDate;

public class Sale {
    private final String region;
    private final String country;
    private final String itemType;
    private final String salesChannel;
    private final String orderPriority;
    private final LocalDate orderDate;
    private final int unitsSold;
    private final double totalProfit;

    public Sale(String region, String country, String itemType, String salesChannel,
                String orderPriority, LocalDate orderDate, int unitsSold, double totalProfit) {
        this.region = region;
        this.country = country;
        this.itemType = itemType;
        this.salesChannel = salesChannel;
        this.orderPriority = orderPriority;
        this.orderDate = orderDate;
        this.unitsSold = unitsSold;
        this.totalProfit = totalProfit;
    }

    public String getRegion() {
        return region;
    }

    public String getCountry() {
        return country;
    }

    public String getItemType() {
        return itemType;
    }

    public String getSalesChannel() {
        return salesChannel;
    }

    public String getOrderPriority() {
        return orderPriority;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public int getUnitsSold() {
        return unitsSold;
    }

    public double getTotalProfit() {
        return totalProfit;
    }
}

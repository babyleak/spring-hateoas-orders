package com.itis.orders;

import java.math.BigDecimal;

public class OrderItem {
    private String productId;
    private int qty;
    private BigDecimal price;

    public OrderItem() {}

    public OrderItem(String productId, int qty, BigDecimal price) {
        this.productId = productId;
        this.qty = qty;
        this.price = price;
    }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}

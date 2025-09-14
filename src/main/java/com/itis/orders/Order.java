package com.itis.orders;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Order {
    private Long id;
    private List<OrderItem> items = new ArrayList<>();
    private BigDecimal total;
    private String currency;
    private String customerId;
    private String shippingAddress;
    private Instant createdAt;
    private OrderStatus status;

    public Order() {}

    public Order(Long id, List<OrderItem> items, BigDecimal total, String currency, String customerId,
                 String shippingAddress, Instant createdAt, OrderStatus status) {
        this.id = id;
        if (items != null) this.items = items;
        this.total = total;
        this.currency = currency;
        this.customerId = customerId;
        this.shippingAddress = shippingAddress;
        this.createdAt = createdAt;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
}

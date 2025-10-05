package org.example.model;

import java.time.LocalDate;

public class Order {
    private Long id;
    private Long productId;
    private Long customerId;
    private LocalDate orderDate;
    private Integer quantity;
    private Long statusId;

    // Конструкторы
    public Order() {}

    public Order(Long productId, Long customerId, Integer quantity, Long statusId) {
        this.productId = productId;
        this.customerId = customerId;
        this.orderDate = LocalDate.now();
        this.quantity = quantity;
        this.statusId = statusId;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public LocalDate getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Long getStatusId() { return statusId; }
    public void setStatusId(Long statusId) { this.statusId = statusId; }

    @Override
    public String toString() {
        return String.format("Order{id=%d, productId=%d, customerId=%d, orderDate=%s, quantity=%d, statusId=%d}",
                id, productId, customerId, orderDate, quantity, statusId);
    }
}

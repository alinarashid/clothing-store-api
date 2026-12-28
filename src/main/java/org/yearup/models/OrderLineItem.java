package org.yearup.models;

import jakarta.persistence.*;

import java.math.BigDecimal;

// One product on an order, like one line on a receipt.
// Each object is one row in the order_line_items table.
@Entity
@Table(name = "order_line_items")
public class OrderLineItem {

    // Unique number for each line. MySQL creates it.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_line_item_id")
    private int orderLineItemId;

    // The order this line belongs to
    @Column(name = "order_id")
    private int orderId;

    // The product that was bought
    @Column(name = "product_id")
    private int productId;

    // The price when it was bought, so it stays the same if the store price changes later
    @Column(name = "sales_price")
    private BigDecimal salesPrice;

    // How many were bought
    @Column(name = "quantity")
    private int quantity;

    // Money taken off. None for now.
    @Column(name = "discount")
    private BigDecimal discount = BigDecimal.ZERO;

    // Getters and setters: let other classes read and change the private fields


    public int getOrderLineItemId() {
        return orderLineItemId;
    }

    public void setOrderLineItemId(int orderLineItemId) {
        this.orderLineItemId = orderLineItemId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public BigDecimal getSalesPrice() {
        return salesPrice;
    }

    public void setSalesPrice(BigDecimal salesPrice) {
        this.salesPrice = salesPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }
}
package com.woe.inventory_service.model;

import jakarta.persistence.*;

@Entity
@Table(name = "inbound_delivery_items")
public class InboundDeliveryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inbound_delivery_id", nullable = false)
    private InboundDelivery inboundDelivery;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    public InboundDeliveryItem() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public InboundDelivery getInboundDelivery() { return inboundDelivery; }
    public void setInboundDelivery(InboundDelivery inboundDelivery) {
        this.inboundDelivery = inboundDelivery;
    }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
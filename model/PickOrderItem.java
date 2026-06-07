package com.woe.order_service.model;

import jakarta.persistence.*;

@Entity
@Table(name = "pick_order_items")
public class PickOrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pick_order_id", nullable = false)
    private PickOrder pickOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bin_id", nullable = false)
    private Bin bin;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Boolean picked = false;

    public PickOrderItem() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PickOrder getPickOrder() { return pickOrder; }
    public void setPickOrder(PickOrder pickOrder) { this.pickOrder = pickOrder; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public Bin getBin() { return bin; }
    public void setBin(Bin bin) { this.bin = bin; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Boolean getPicked() { return picked; }
    public void setPicked(Boolean picked) { this.picked = picked; }
}
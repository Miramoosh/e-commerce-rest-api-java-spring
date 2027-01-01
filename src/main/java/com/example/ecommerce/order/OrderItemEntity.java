package com.example.ecommerce.order;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_items")
public class OrderItemEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "order_id", nullable = false)
	private OrderEntity order;

	@Column(nullable = false)
	private Long productId;

	@Column(nullable = false, length = 64)
	private String productSku;

	@Column(nullable = false, length = 160)
	private String productName;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal unitPrice;

	@Column(nullable = false)
	private int quantity;

	protected OrderItemEntity() {
	}

	public OrderItemEntity(Long productId, String productSku, String productName, BigDecimal unitPrice, int quantity) {
		this.productId = productId;
		this.productSku = productSku;
		this.productName = productName;
		this.unitPrice = unitPrice;
		this.quantity = quantity;
	}

	void setOrder(OrderEntity order) {
		this.order = order;
	}

	public Long getProductId() {
		return productId;
	}

	public String getProductSku() {
		return productSku;
	}

	public String getProductName() {
		return productName;
	}

	public BigDecimal getUnitPrice() {
		return unitPrice;
	}

	public int getQuantity() {
		return quantity;
	}
}

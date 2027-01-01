package com.example.ecommerce.product;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "products")
public class ProductEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 64)
	private String sku;

	@Column(nullable = false, length = 160)
	private String name;

	@Column(nullable = false, length = 4000)
	private String description;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal price;

	@Column(nullable = false)
	private int inventoryQuantity;

	@Column(nullable = false)
	private boolean active = true;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Version
	private long version;

	protected ProductEntity() {
	}

	public ProductEntity(String sku, String name, String description, BigDecimal price, int inventoryQuantity) {
		this.sku = sku;
		this.name = name;
		this.description = description;
		this.price = price;
		this.inventoryQuantity = inventoryQuantity;
		this.createdAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public String getSku() {
		return sku;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public int getInventoryQuantity() {
		return inventoryQuantity;
	}

	public boolean isActive() {
		return active;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void update(String sku, String name, String description, BigDecimal price, int inventoryQuantity) {
		this.sku = sku;
		this.name = name;
		this.description = description;
		this.price = price;
		this.inventoryQuantity = inventoryQuantity;
	}

	public void deactivate() {
		this.active = false;
	}

	public void reduceInventory(int quantity) {
		if (quantity > inventoryQuantity) {
			throw new IllegalStateException("Insufficient inventory for product " + sku);
		}
		this.inventoryQuantity -= quantity;
	}

	public void increaseInventory(int quantity) {
		this.inventoryQuantity += quantity;
	}
}

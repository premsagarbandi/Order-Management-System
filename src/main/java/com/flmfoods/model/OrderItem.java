package com.flmfoods.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int orderItemId;
	
	private double price;
	
	private int quantity;
	
	private double discount;
	
	@Column(name = "place_order_item_status")
	private boolean placeOrderItemStatus;
	
	@Column(name = "item_stock_availability")
	private boolean itemStockAvailability;
	
	@ManyToOne
	@JoinColumn(name = "item_id")
	private Item item;
	
	@ManyToOne
	@JoinColumn(name = "order_id")
	private Order order;

	public OrderItem(double price, int quantity, double discount, Item item) {
		super();
		this.price = price;
		this.quantity = quantity;
		this.discount = discount;
		this.item = item;
	}

	public OrderItem(double price, int quantity, double discount) {
		super();
		this.price = price;
		this.quantity = quantity;
		this.discount = discount;
	}

	public OrderItem(double price, int quantity, double discount, boolean placeOrderItemStatus) {
		super();
		this.price = price;
		this.quantity = quantity;
		this.discount = discount;
		this.placeOrderItemStatus = placeOrderItemStatus;
	}

	public OrderItem(double price, int quantity, double discount, boolean placeOrderItemStatus, Item item,
			Order order) {
		super();
		this.price = price;
		this.quantity = quantity;
		this.discount = discount;
		this.placeOrderItemStatus = placeOrderItemStatus;
		this.item = item;
		this.order = order;
	}
	
	
}

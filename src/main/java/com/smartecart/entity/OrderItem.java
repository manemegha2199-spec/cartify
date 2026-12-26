package com.smartecart.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Entity
@Data
public class OrderItem {

	@Id
	@GeneratedValue
	private Long id;

	@ManyToOne
	private Product product;

	private int quantity;

	private double price;

	@ManyToOne
	@JoinColumn(name = "order_id")
	@JsonBackReference // This is the "back" part that will be ignored during serialization
	private Order order;
}
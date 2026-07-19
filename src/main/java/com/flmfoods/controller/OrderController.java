package com.flmfoods.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.flmfoods.dto.OrderResponseDTO;
import com.flmfoods.dto.PlaceOrderRequestDTO;
import com.flmfoods.service.OrderService;

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;

@RestController
@RequestMapping("/orders")
public class OrderController {

	@Autowired
	OrderService orderService;
	
	@PostMapping("/place_order")
	@Timed(value = "order.place.time")
	@Counted(value = "order.place.count")
	public OrderResponseDTO placeOrder(@RequestBody PlaceOrderRequestDTO orderRequestDTO) {
		
		return orderService.placeOrder(orderRequestDTO);
		
	}
	
}

package com.flmfoods.serviceimpl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.flmfoods.dao.ItemRepository;
import com.flmfoods.dao.OrderRepository;
import com.flmfoods.dto.OrderItemRequestDTO;
import com.flmfoods.dto.OrderItemResponseDTO;
import com.flmfoods.dto.OrderResponseDTO;
import com.flmfoods.dto.PlaceOrderRequestDTO;
import com.flmfoods.model.Item;
import com.flmfoods.model.Order;
import com.flmfoods.model.OrderItem;
import com.flmfoods.service.OrderService;


@Service
public class OrderServiceImpl implements OrderService{

	@Autowired
	ItemRepository itemRepository;
	
	@Autowired
	OrderRepository orderRepository;
	
	@Override
	public OrderResponseDTO placeOrder(PlaceOrderRequestDTO orderRequestDTO) {
		
		List<OrderItemRequestDTO> orderItemRequestList = orderRequestDTO.getOrderItemRequestList();
		
		Order order = new Order();
		List<OrderItem> orderItemList = new ArrayList<OrderItem>();
		
		double finalDiscount = 0;
		
		double finalOrderPrice = 0;
		
		int totalItemQuantity = 0;
		
		boolean placeOrderStatus = false;
		
		boolean itemStockAvailability = false;
		
		for(OrderItemRequestDTO orderItemDTO : orderItemRequestList) {
			
			Item item = itemRepository.findById(orderItemDTO.getItemId()).get();
			
			if(item.getStockQuantity() >= orderItemDTO.getQuantity()) {
				
				placeOrderStatus = true;
				
			} else {
				
				placeOrderStatus = false;
				break;
			}
			
		}
		
		for(OrderItemRequestDTO orderItemDTO : orderItemRequestList) {
			
			Item item = itemRepository.findById(orderItemDTO.getItemId()).get();
			OrderItem orderItem = new OrderItem();
			
		if(item.getStockQuantity() >= orderItemDTO.getQuantity()) {
			
			if(placeOrderStatus == true) {
				int updateStockQuantity = item.getStockQuantity() - orderItemDTO.getQuantity();
				item.setStockQuantity(updateStockQuantity);
				double discount = ((item.getDiscount()/item.getPrice()) * 100) * orderItemDTO.getQuantity();
				finalDiscount += discount;
				orderItem.setDiscount(discount);
				double itemPrice = (item.getPrice() * orderItemDTO.getQuantity()) - discount;
				finalOrderPrice += itemPrice;
				orderItem.setPrice(itemPrice);
				itemRepository.save(item);
			}
			orderItem.setItem(item);
			orderItem.setQuantity(orderItemDTO.getQuantity());
			
			totalItemQuantity += orderItem.getQuantity();
			
			orderItem.setOrder(order);
			orderItem.setPlaceOrderItemStatus(placeOrderStatus);
			
			itemStockAvailability = true;
			orderItem.setItemStockAvailability(itemStockAvailability);
			orderItemList.add(orderItem);
			
		} else {
			orderItem.setItem(item);
			orderItem.setQuantity(orderItemDTO.getQuantity());
		
			orderItem.setOrder(order);
			
			orderItem.setPlaceOrderItemStatus(placeOrderStatus);
			itemStockAvailability = false;
			orderItem.setItemStockAvailability(itemStockAvailability);
			
			orderItemList.add(orderItem);
		}
			
		}
		
		order.setOrderItems(orderItemList);
		order.setDiscount(finalDiscount);
		order.setPrice(finalOrderPrice);
		order.setTotalItemsQuantity(totalItemQuantity);
		order.setPlaceOrderStatus(placeOrderStatus);
		
		Order savedOrder = orderRepository.save(order);
		
		OrderResponseDTO orderResponseDTO = new OrderResponseDTO();
		
		List<OrderItemResponseDTO> orderItemResponseDTOList = new ArrayList<OrderItemResponseDTO>();
		
		List<OrderItem> orderItems = savedOrder.getOrderItems();
		
		for(OrderItem orderItem : orderItems) {
			
			OrderItemResponseDTO orderItemResponseDTO = new OrderItemResponseDTO();
			
			// have to create itemStockAvailability boolean
			
			if(placeOrderStatus) {
				orderItemResponseDTO.setItemName(orderItem.getItem().getItemName());
				orderItemResponseDTO.setQuantity(orderItem.getQuantity());
				orderItemResponseDTO.setPrice(orderItem.getItem().getPrice());
				orderItemResponseDTO.setOrderItemDisount(orderItem.getDiscount());
				orderItemResponseDTO.setTotalPrice(orderItem.getPrice());
				orderItemResponseDTO.setPlaceOrderItemStatus(orderItem.isPlaceOrderItemStatus());
				orderItemResponseDTO.setPlaceOrderItemStatusMessage("Order Placed Successfully");
				
				orderItemResponseDTOList.add(orderItemResponseDTO);
				
			} else {
				
				if(orderItem.isItemStockAvailability()) {
					orderItemResponseDTO.setItemName(orderItem.getItem().getItemName());
					orderItemResponseDTO.setQuantity(orderItem.getQuantity());
					orderItemResponseDTO.setPrice(orderItem.getItem().getPrice());
					orderItemResponseDTO.setOrderItemDisount(orderItem.getDiscount());
					orderItemResponseDTO.setTotalPrice(orderItem.getPrice());
					orderItemResponseDTO.setPlaceOrderItemStatus(orderItem.isPlaceOrderItemStatus());
					orderItemResponseDTO.setPlaceOrderItemStatusMessage("Item: " +
														orderItem.getItem().getItemName() 
													+ " is available");
					
					orderItemResponseDTOList.add(orderItemResponseDTO);
				} else {
					
					orderItemResponseDTO.setItemName(orderItem.getItem().getItemName());
					orderItemResponseDTO.setQuantity(orderItem.getQuantity());
					orderItemResponseDTO.setPrice(orderItem.getItem().getPrice());
					orderItemResponseDTO.setOrderItemDisount(orderItem.getDiscount());
					orderItemResponseDTO.setTotalPrice(orderItem.getPrice());
					orderItemResponseDTO.setPlaceOrderItemStatus(orderItem.isPlaceOrderItemStatus());
					orderItemResponseDTO.setPlaceOrderItemStatusMessage("Item: " +
														orderItem.getItem().getItemName() 
													+ " Stock quantity is not available to place order");
					
					orderItemResponseDTOList.add(orderItemResponseDTO);
					
				}
			}
			
		}
		
		orderResponseDTO.setOrderId(order.getOrderId());
		orderResponseDTO.setOrderItemResponseDTO(orderItemResponseDTOList);
		orderResponseDTO.setOrderDiscount(order.getDiscount());
		orderResponseDTO.setTotalPrice(order.getPrice());
		orderResponseDTO.setTotalItemsQuatity(order.getTotalItemsQuantity());
		orderResponseDTO.setPlaceOrderStatus(order.isPlaceOrderStatus());
		
		
		return orderResponseDTO;
	}
	
}

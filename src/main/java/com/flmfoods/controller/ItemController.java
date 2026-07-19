package com.flmfoods.controller;

import com.flmfoods.dao.ItemRepository;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.flmfoods.dto.AddItemRequestDTO;
import com.flmfoods.dto.AddItemResponseDTO;
import com.flmfoods.dto.ItemResponseDTO;
import com.flmfoods.dto.UpdateItemRequestDTO;
import com.flmfoods.dto.UpdateRatingDTO;
import com.flmfoods.service.ItemService;

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;


@RestController
@RequestMapping("/items")
public class ItemController {

	private final ItemRepository itemRepository;
	@Autowired
	ItemService itemService;
	
	private static final Logger logger = LoggerFactory.getLogger(ItemController.class);

	ItemController(ItemRepository itemRepository) {
		this.itemRepository = itemRepository;
	}
	
	@PostMapping("/addItem")
	public ResponseEntity<AddItemResponseDTO> addItem(@RequestBody AddItemRequestDTO addItemRequestDTO) {
			
		logger.trace("Request recieved to add item in the item controller");
		
		logger.debug("Received ItemRequestDTO, {}", addItemRequestDTO);
		
		logger.trace("Calling service from item controller");
			 AddItemResponseDTO addItemResponseDTO = itemService.addItem(addItemRequestDTO);
		logger.trace("Received data from item servcie");
			 
		logger.trace("Sending response for add item from item controller");
		logger.info("Item response dto - {} from item controller", addItemResponseDTO);
			 return new ResponseEntity<>(addItemResponseDTO, HttpStatus.CREATED);	
	}
	
	
	// /items - because nothing is given. RequestMapping is default if not keep any name
	@GetMapping
	@Timed(value = "items.get.time")
	@Counted(value = "items.get.count")
	public ResponseEntity <List<ItemResponseDTO>> getAllItems(){
		
		 List<ItemResponseDTO> allItems = itemService.getAllItems();
		 
		 return new ResponseEntity<>(allItems, HttpStatus.OK);
		 
		
	}
	
	@GetMapping("/getItem/{itemId}")
	public ItemResponseDTO getItem(@PathVariable int itemId) {
		
		return itemService.getItemById(itemId);
		
	}
	
	@GetMapping("/byDiscount")
	public List<ItemResponseDTO> getItemsByDiscountGreaterThan(@RequestParam(required = false, name = "discount") Double discount){		
		
		return itemService.getItemsByDicountGreaterThan(discount);
	}
	
	@DeleteMapping("/delete/{id}")
	public String deleteItem(@PathVariable int id) {
		 
		return itemService.deleteItem(id);
	}
	
	@PutMapping("/update/{id}")
	public ItemResponseDTO updateItem(@PathVariable int id,@RequestBody UpdateItemRequestDTO updateItemRequestDTO) {
		
		return itemService.updateItem(id, updateItemRequestDTO);
	}
	
	@PutMapping("/rating")
	public ItemResponseDTO updateRating(@RequestBody UpdateRatingDTO updateRatingDTO) {
		
		return itemService.updateRating(updateRatingDTO);
		
	}
}

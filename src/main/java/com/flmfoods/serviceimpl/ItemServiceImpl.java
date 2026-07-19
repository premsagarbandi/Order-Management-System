package com.flmfoods.serviceimpl;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.flmfoods.dao.ItemRepository;
import com.flmfoods.dto.AddItemRequestDTO;
import com.flmfoods.dto.AddItemResponseDTO;
import com.flmfoods.dto.ItemResponseDTO;
import com.flmfoods.dto.UpdateItemRequestDTO;
import com.flmfoods.dto.UpdateRatingDTO;
import com.flmfoods.exceptions.InvalidRatingException;
import com.flmfoods.exceptions.ItemNotFoundException;
import com.flmfoods.model.Item;
import com.flmfoods.service.ItemService;

@Service
public class ItemServiceImpl implements ItemService{

	@Autowired
	ItemRepository itemRepository;
	
	Logger logger = LoggerFactory.getLogger(ItemServiceImpl.class);
	
	@Override
	public AddItemResponseDTO addItem(AddItemRequestDTO addItemRequestDTO) {
		
		logger.trace("Entered into add item method in item service");
		
		Item item = new Item();
		
		logger.trace("Started copying addItemRequestDTO into item object");
		item.setItemName(addItemRequestDTO.getItemName());
		item.setPrice(addItemRequestDTO.getPrice());
		item.setStockQuantity(addItemRequestDTO.getStockQuantity());
		item.setDiscount(addItemRequestDTO.getDiscount());
		item.setRating(0);
		
		logger.debug("build item object from item request dto, Item - {}", item);
		
		logger.debug("Saving item into repository");
		Item item2 = itemRepository.save(item);
		
		logger.info("Saved item : {}", item2);
		
		logger.trace("Started conventing item object to Item response dto");
		AddItemResponseDTO response = new AddItemResponseDTO();
		
		BeanUtils.copyProperties(item2, response);
		logger.info("Returning final saved item response dto - {}", response);
		
		logger.trace("Returning back from add item method to item service");
		return response;
	}

	@Override
	@Cacheable(value = "items")
	public List<ItemResponseDTO> getAllItems() {

		List<Item> allItems = itemRepository.findAll();
		
		List<ItemResponseDTO> allItemsList = allItems.stream()
				.map(item -> {
					
						ItemResponseDTO dto = new ItemResponseDTO();
						BeanUtils.copyProperties(item, dto);
						return dto;	
					}
				)
				.toList();
		
		return allItemsList;
	}

	@Override
	public ItemResponseDTO getItemById(int itemId) {
		
		
		Optional<Item> byId = itemRepository.findById(itemId);
		Item item = byId
		.orElseThrow(() -> new ItemNotFoundException("Item not found with ID: " + itemId));
		
		ItemResponseDTO itemReponse = new ItemResponseDTO();
		BeanUtils.copyProperties(item, itemReponse);
		
		return itemReponse;
	}

	@Override
	public List<ItemResponseDTO> getItemsByDicountGreaterThan(Double discount) {

		List<Item> allItems = itemRepository.findAll();
		
		if(discount == null) {
			
			List<ItemResponseDTO> dtoList = convertIntoDTO(allItems);
			return dtoList;
			
//			List<ItemResponseDTO> list = allItems
//					.stream()
//					.map(item -> 
//					{
//						ItemResponseDTO dto = new ItemResponseDTO();
//						BeanUtils.copyProperties(item, dto);
//						return dto;
//					})
//					.toList();
//			
//			return list;
		}
		
		List<ItemResponseDTO> items = allItems
				.stream()
				.filter(item -> item.getDiscount() > discount)
				.map(item -> {
								ItemResponseDTO dto = new ItemResponseDTO();
								BeanUtils.copyProperties(item, dto);
								return dto;
							}
						)
				.toList();
		
		return items;
	}
	
	public static List<ItemResponseDTO> convertIntoDTO(List<Item> list){
		
		List<ItemResponseDTO> listDTO = list
			.stream()
			.map(item -> 
			{
				ItemResponseDTO dto = new ItemResponseDTO();
				BeanUtils.copyProperties(item, dto);
				return dto;
			}
			)
			.toList();
		
		return listDTO;
	}

	@Override
	@CacheEvict(value = "items", key = "#id")
	public String deleteItem(int id) {

		itemRepository.deleteById(id);
		return "Deleted item with Id: " + id ; 
	}

	@Override
	@CachePut(value = "items", key = "#id")
	public ItemResponseDTO updateItem(int id, UpdateItemRequestDTO dto) {

		Item item = itemRepository.findById(id).get();
		
		BeanUtils.copyProperties(dto, item);
		
		Item savedItem = itemRepository.save(item);
		
		ItemResponseDTO itemResponseDTO = new ItemResponseDTO();
		
		BeanUtils.copyProperties(savedItem, itemResponseDTO);
		return itemResponseDTO;
	}

	@Override
	public ItemResponseDTO updateRating(UpdateRatingDTO updateRatingDTO) {
		
		if(updateRatingDTO.getRating() < 0 || updateRatingDTO.getRating() > 5) {
			
			throw new InvalidRatingException("Invalid Rating");
		}
		
		Item item = itemRepository.findById(updateRatingDTO.getItemId())
					.orElseThrow(() ->
						new  ItemNotFoundException(
							"Item not found on ID: " + updateRatingDTO.getItemId()));
		
		item.setRatingCount(item.getRatingCount()+1);
		
		item.setTotalRating(item.getTotalRating() + updateRatingDTO.getRating());
		
		double rating = item.getTotalRating()/item.getRatingCount();
		
		
		item.setRating(rating);
		
		Item updatedItem = itemRepository.save(item);
			
		ItemResponseDTO itemResponseDTO = new ItemResponseDTO();
		BeanUtils.copyProperties(updatedItem, itemResponseDTO);
		return itemResponseDTO;
			
 	}
	
}

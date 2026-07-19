package com.flmfoods.service;

import java.util.List;

import com.flmfoods.dto.AddItemRequestDTO;
import com.flmfoods.dto.AddItemResponseDTO;
import com.flmfoods.dto.ItemResponseDTO;
import com.flmfoods.dto.UpdateItemRequestDTO;
import com.flmfoods.dto.UpdateRatingDTO;

public interface ItemService {

	public AddItemResponseDTO addItem(AddItemRequestDTO addItemRequestDTO);
	
	public List<ItemResponseDTO> getAllItems();
	
	public ItemResponseDTO getItemById(int itemId);
	
	public List<ItemResponseDTO> getItemsByDicountGreaterThan(Double discount);
	
	public String deleteItem(int id);
	
	public  ItemResponseDTO updateItem(int id, UpdateItemRequestDTO dto);
	
	public ItemResponseDTO updateRating(UpdateRatingDTO updateRatingDTO);
}

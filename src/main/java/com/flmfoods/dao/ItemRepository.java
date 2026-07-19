package com.flmfoods.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.flmfoods.model.Item;


@Repository
public interface ItemRepository extends JpaRepository<Item, Integer>{

	@Query("update Item set rating = ?2 where itemId = ?1")
	@Modifying
	@Transactional
	public int updateItem(int itemId, double rating); 
	
}

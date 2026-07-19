package com.flmfoods.config;

import java.util.concurrent.TimeUnit;

import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.benmanes.caffeine.cache.Caffeine;

@Configuration
public class CacheConfig {

	@Bean
	public CacheManager cacheManager() {
		
		CaffeineCacheManager cacheManager = new CaffeineCacheManager("items");
		
		cacheManager.setCaffeine(
					Caffeine.newBuilder()
						.maximumSize(100)
						.expireAfterWrite(2, TimeUnit.MINUTES)
				);
		
		return cacheManager;
	}
	
}

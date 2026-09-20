package com.osb.server.storage;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration 
public class StorageConfig {
    
    @Bean
	CommandLineRunner init(StorageService storageService){
		return (args) -> storageService.init();
	}

}

package com.osb.server.storage;

import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    void init();

    UUID store(MultipartFile file);

    Resource loadResource(String filename);

    void delete(String filename);
    
    void deleteAll();
}

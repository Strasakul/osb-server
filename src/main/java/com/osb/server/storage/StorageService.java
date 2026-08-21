package com.osb.server.storage;

import java.nio.file.Path;
import java.util.UUID;
import java.util.stream.Stream;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    void init();

    UUID store(MultipartFile file);
    
    Stream<Path> loadAll();

    Path load(String filename);

    Resource loadResource(String filename);

    void deleteAll();
}

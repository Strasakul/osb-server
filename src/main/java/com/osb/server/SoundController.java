package com.osb.server;

import java.util.List;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.osb.server.storage.StorageService;


@RestController
@RequestMapping("/api/v1/sounds")
public class SoundController {
    
    private final StorageService storageService;
    private final SoundRepository soundRepository;

    public SoundController(StorageService storageService, SoundRepository soundRepository){
        this.storageService = storageService;
        this.soundRepository = soundRepository;
    }

    @PostMapping
    public ResponseEntity<UUID> uploadSound(@RequestParam("file") MultipartFile file){
        UUID id = storageService.store(file);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }

    @GetMapping("/{id}/stream")
    public ResponseEntity<Resource> streamSound(@PathVariable UUID id){
        
        Sound sound = soundRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sound not found in database"));

        Resource resource = storageService.loadResource(sound.getFilePath());

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
            .contentType(MediaType.parseMediaType("audio/mpeg"))
            .body(resource);
        
    }

    @GetMapping
    public ResponseEntity<List<Sound>> getAllSounds() {
        return ResponseEntity.ok(soundRepository.findAll());
    }
   
}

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
    public ResponseEntity<Sound> uploadSound(@RequestParam("file") MultipartFile file){
        UUID id = storageService.store(file);
        Sound sound = soundRepository.findById(id).orElseThrow();
        return ResponseEntity.status(HttpStatus.CREATED).body(sound);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Sound> getSoundMetadata(@PathVariable UUID id){
        return soundRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/stream")
    public ResponseEntity<Resource> streamSound(@PathVariable UUID id){
        return soundRepository.findById(id)
            .map(sound -> {
                Resource file = storageService.loadResource(sound.getFilePath());
                return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, "audio/mpeg")
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + sound.getOriginalFileName() + "\"")
                    .body(file);
            })
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Sound>> getAllSounds() {
        return ResponseEntity.ok(soundRepository.findAll());
    }

    @DeleteMapping ("/{id}")
    public ResponseEntity<Void> deleteSound(@PathVariable UUID id) {
        return soundRepository.findById(id)
            .map(sound -> {
                storageService.delete(sound.getFilePath());
                soundRepository.delete(sound);
                return ResponseEntity.noContent().<Void>build();
            })
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
   
}

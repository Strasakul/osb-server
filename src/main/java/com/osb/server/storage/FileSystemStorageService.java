package com.osb.server.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.multipart.MultipartFile;

import com.osb.server.Sound;
import com.osb.server.SoundRepository;

@Service
public class FileSystemStorageService implements StorageService{

    private final Path rootLocation;
    private final SoundRepository soundRepository;

    public FileSystemStorageService(StorageProperties properties, SoundRepository soundRepository){
        this.rootLocation = Paths.get(properties.getLocation());
        this.soundRepository = soundRepository;
    }

    @Override 
    public void init() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new StorageException("Could not initialize storage directory", e);
        }
    }

    @Override
    public UUID store(MultipartFile file) {
        if (file.isEmpty()) {
            throw new StorageException("Failed to store empty file.");
        }

        UUID soundId = UUID.randomUUID();
        String originalFileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "unknown.mp3";
        String diskFileName = soundId + ".mp3";
        Path destinationFile = this.rootLocation.resolve(Paths.get(diskFileName));

        String title = originalFileName.contains(".")
            ? originalFileName.substring(0, originalFileName.lastIndexOf("."))
            : originalFileName;

        try {
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            Sound sound = new Sound(title, originalFileName, diskFileName);
            sound.setId(soundId);
            soundRepository.save(sound);

            return soundId;
        } catch (Exception e) {
            try {
                Files.deleteIfExists(destinationFile);
            } catch (IOException cleanupException) {
                e.addSuppressed(cleanupException);
            }
            throw new StorageException("Failed to store file and metadata.", e);
        }
    }

    @Override
    public Resource loadResource(String filename) {
        try {
            Path file = rootLocation.resolve(filename);
            Resource resource = new UrlResource(file.toUri());
            if(resource.exists() || resource.isReadable()){
                return resource;
            } else {
                throw new StorageFileNotFoundException("Could not read file: " + filename);
            }
        } catch (IOException e) {
            throw new StorageFileNotFoundException("Could not read file: " + filename, e);
        }
    }

    @Override 
    public void delete(String filename) {
        try {
            Path file = rootLocation.resolve(filename);
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new StorageException("Failed to delete file: " + filename, e);
        }
    }

    @Override
    public void deleteAll() {
        soundRepository.deleteAll();
        FileSystemUtils.deleteRecursively(rootLocation.toFile());
    }
    
}

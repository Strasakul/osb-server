package com.osb.server.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    public FileSystemStorageService(StorageProperties properties, SoundRepository soundRepository){
        if(properties.getLocation().trim().length() == 0){
            throw new StorageException("File upload location can not be Empty.");
        }

        this.rootLocation = Paths.get(properties.getLocation());
        this.soundRepository = soundRepository;
    }

    @Override
    public void init() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new StorageException("Could not initialize storage", e);
        }
    }

    @Override
    public UUID store(MultipartFile file) {
        try {
            if(file.isEmpty()){
                throw new StorageException("Failed to store empty file.");
            }
            UUID soundID = UUID.randomUUID();
            String soundFilePath = soundID.toString() + ".mp3";

            Path destinationFile = this.rootLocation.resolve(
                Paths.get(soundFilePath))
                .normalize().toAbsolutePath();
            if(! destinationFile.getParent().equals(this.rootLocation.toAbsolutePath())){
                throw new StorageException("Cannot store file outside current directory.");
            }

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            // Store in Repository
            Sound newSound = new Sound();
            newSound.setId(soundID);
            newSound.setFilePath(soundFilePath);
            newSound.setTitle(file.getOriginalFilename());

            soundRepository.save(newSound);
            
            return soundID;

        } catch (IOException e) {
            throw new StorageException("Failed to store file.", e);
        }
    }

    @Override
    public Stream<Path> loadAll() {
        try {
            return Files.walk(this.rootLocation, 1)
            .filter(path -> !path.equals(this.rootLocation))
            .map(this.rootLocation::relativize);
        } catch (IOException e) {
            throw new StorageException("Failed to read stored files.", e);
        }
    }

    @Override
    public Path load(String filename) {
        return rootLocation.resolve(filename);
    }

    @Override
    public Resource loadResource(String filename) {
        try {
            Path file = load(filename);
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
    public void deleteAll() {
        soundRepository.deleteAll();
        FileSystemUtils.deleteRecursively(rootLocation.toFile());
    }
    
}

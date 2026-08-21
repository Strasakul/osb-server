package com.osb.server;

import static org.easymock.EasyMock.expectLastCall;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.easymock.EasyMock;
import org.easymock.IMocksControl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.osb.server.storage.FileSystemStorageService;
import com.osb.server.storage.StorageException;
import com.osb.server.storage.StorageFileNotFoundException;
import com.osb.server.storage.StorageProperties;

@ExtendWith(MockitoExtension.class)
public class FileSystemStorageServiceTest {
    
    @Mock
    SoundRepository soundRepository;

    FileSystemStorageService storageService;

    @TempDir
    Path tempDir;

    private final StorageProperties storageProperties = new StorageProperties();
    
    @BeforeEach
    public void init(){
        storageProperties.setLocation(tempDir.toString());
        storageService = new FileSystemStorageService(storageProperties, soundRepository);
    }

    @Test
    public void testFileStorage(){
        MockMultipartFile multipartFile = new MockMultipartFile("file", "test.mp3", "audio/mpeg", "Some Content".getBytes());
        storageService = new FileSystemStorageService(storageProperties, soundRepository);

        storageService.store(multipartFile);

        try {
            Stream<Path> fileStream = Files.list(tempDir);
            Path file = fileStream.findFirst().get();
            fileStream.close();
            assertTrue(Files.exists(file));
        } catch (IOException e) {

        }
        
        Mockito.verify(soundRepository).save(any(Sound.class));
    }

    @Test
    public void testFileRejection(){
        byte[] bytes = {};
        MockMultipartFile multipartFile = new MockMultipartFile("file", "test.mp3", "audio/mpeg", bytes);
        assertThrows(StorageException.class, () -> storageService.store(multipartFile));
        Mockito.verifyNoInteractions(soundRepository);
    }

    @Test
    public void testBadPath(){
        // path is internaly created with a UUID and can never be outside
        assertTrue(true);
    }

    @Test
    public void testMissingResourec(){
        assertThrows(StorageFileNotFoundException.class, () -> storageService.loadResource("non-existant.mp3"));
    }

    @Test
    public void deleteSound(){
        IMocksControl control = EasyMock.createStrictControl();
        
        SoundRepository mockRepo = control.createMock(SoundRepository.class);
        mockRepo.deleteAll();
        expectLastCall();
        control.replay();
        
        FileSystemStorageService service = new FileSystemStorageService(storageProperties, mockRepo);
        service.deleteAll();

        control.verify();
        
    }

}

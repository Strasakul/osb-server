package com.osb.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.osb.server.storage.FileSystemStorageService;
import com.osb.server.storage.StorageException;
import com.osb.server.storage.StorageFileNotFoundException;
import com.osb.server.storage.StorageProperties;

@ExtendWith(MockitoExtension.class)
public class FileSystemStorageServiceTest {
    
    @Mock
    private SoundRepository soundRepository;

    private FileSystemStorageService storageService;

    @TempDir
    private Path tempDir;

    private final StorageProperties storageProperties = new StorageProperties();
    
    @BeforeEach
    public void init(){
        storageProperties.setLocation(tempDir.toString());
        storageService = new FileSystemStorageService(storageProperties, soundRepository);
    }

    @Test
    public void testFileSotrageWritesUuidFilenameToDiskAndSavesMetadata() throws IOException{
        MockMultipartFile multipartFile = new MockMultipartFile("file", "test.mp3", "audio/mpeg", "Content".getBytes());

        when(soundRepository.save(any(Sound.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UUID assignedUUID = storageService.store(multipartFile);

        // Verify physical file was written
        Path expectedFile = tempDir.resolve(assignedUUID + ".mp3");
        assertTrue(Files.exists(expectedFile));
        
        // Verify database metadate is correct
        ArgumentCaptor<Sound> soundCaptor = ArgumentCaptor.forClass(Sound.class);
        verify(soundRepository).save(soundCaptor.capture());

        Sound savedSound = soundCaptor.getValue();
        assertEquals("test.mp3", savedSound.getOriginalFileName());
        assertEquals("test", savedSound.getTitle());
        assertEquals(assignedUUID + ".mp3", savedSound.getFilePath());
    }

    @Test 
    public void testStoreDeletesFileWhenDatabaseSaveFails() throws IOException {
        MockMultipartFile multipartFile = new MockMultipartFile("file", "fail.mp3", "audio/mpeg", "Content".getBytes());

        when(soundRepository.save(any(Sound.class))).thenThrow(new RuntimeException("Database error"));

        assertThrows(StorageException.class, () -> storageService.store(multipartFile));

        try (var stream = Files.list(tempDir)) {
            assertEquals(0, stream.count(), "File should be deleted if database save failed.");
        }
    }

    @Test 
    public void testFileRejectionOnEmptyFile() {
        MockMultipartFile multipartFile = new MockMultipartFile("file", "empty.mp3", "audio/mpeg", new byte[0]);
        assertThrows(StorageException.class, () -> storageService.store(multipartFile));
        verifyNoInteractions(soundRepository);
    }

    @Test
    public void testMissingResourceThrowsException() {
        assertThrows(StorageFileNotFoundException.class, () -> storageService.loadResource("non-existent-uuid.mp3"));
    }

    @Test 
    public void testDeleteAllClearsRepository() {
        storageService.deleteAll();
        verify(soundRepository).deleteAll();
    }

}

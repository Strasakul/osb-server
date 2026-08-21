package com.osb.server;

import java.util.Optional;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.core.io.*;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.osb.server.storage.StorageService;

@WebMvcTest(SoundController.class)
public class SoundControllerTest {
    
    @Autowired
    MockMvc mvc;

    @MockitoBean
    StorageService storageService;

    @MockitoBean
    SoundRepository soundRepository;

    @Test
    public void testPost() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.mp3", "audio/mpeg", "Hello World".getBytes());
        
        UUID expectedUuid = UUID.randomUUID();
        Mockito.when(storageService.store(Mockito.any())).thenReturn(expectedUuid);

        mvc.perform(multipart("/api/v1/sounds").file(file))
            .andExpect(status().isCreated());
        
    }

    @Test
    public void testGet() throws Exception {
        UUID testId = UUID.randomUUID();
        Sound mockSound = new Sound();
        mockSound.setId(testId);
        mockSound.setFilePath(testId.toString() + ".mp3");
        
        Mockito.when(soundRepository.findById(testId)).thenReturn(Optional.of(mockSound));

        Resource mockResource = new ByteArrayResource("Hello World".getBytes());
        Mockito.when(storageService.loadResource(mockSound.getFilePath())).thenReturn(mockResource);

        mvc.perform(get("/api/v1/sounds/" + testId + "/stream"))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "audio/mpeg"))
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "inline"));

    }

    @Test
    public void testSoundNotFound() throws Exception {
        UUID testId = UUID.randomUUID();

        assertEquals(soundRepository.findById(testId), Optional.empty());

        mvc.perform(get("/api/v1/sounds/" + testId + "/stream"))
            .andExpect(status().isNotFound());
    }
}

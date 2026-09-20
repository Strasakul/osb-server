package com.osb.server;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MultipartFile;

import com.osb.server.storage.StorageService;

@WebMvcTest(SoundController.class)
public class SoundControllerTest {
    
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private StorageService storageService;

    @MockitoBean
    private SoundRepository soundRepository;

    @Test
    public void testGetAllSoundsReturnsMetadataList() throws Exception {
        Sound sound1 = new Sound("Test1", "test1.mp3", "test1.mp3");
        Sound sound2 = new Sound("Test2", "test2.mp3", "test2.mp3");
        sound1.setId(UUID.randomUUID());
        sound2.setId(UUID.randomUUID());

        when(soundRepository.findAll()).thenReturn(List.of(sound1, sound2));

        mvc.perform(get("/api/v1/sounds"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].id", is(sound1.getId().toString())))
            .andExpect(jsonPath("$[0].title", is("Test1")))
            .andExpect(jsonPath("$[1].id", is(sound2.getId().toString())))
            .andExpect(jsonPath("$[1].title", is("Test2")));
    }

    @Test
    public void testGetSoundMetadataById() throws Exception {
        UUID testId = UUID.randomUUID();
        Sound mockSound = new Sound("Test", "test.mp3", "test.mp3");
        mockSound.setId(testId);

        when(soundRepository.findById(testId)).thenReturn(Optional.of(mockSound));

        mvc.perform(get("/api/v1/sounds/" + testId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is(testId.toString())))
            .andExpect(jsonPath("$.title", is("Test")));
    }

    @Test
    public void testPostUploadSound() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "applause.mp3", "audio/mpeg", "Audio Bytes".getBytes());
        UUID expectedUuid = UUID.randomUUID();

        Sound savedSound = new Sound("applause", "applause.mp3", expectedUuid + ".mp3");
        savedSound.setId(expectedUuid);

        // Enforce strict type matching for the multipart file
        when(storageService.store(Mockito.any(MultipartFile.class))).thenReturn(expectedUuid);
        when(soundRepository.findById(expectedUuid)).thenReturn(Optional.of(savedSound));

        mvc.perform(multipart("/api/v1/sounds").file(file))
            .andDo(org.springframework.test.web.servlet.result.MockMvcResultHandlers.print())
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(expectedUuid.toString()));
    }

    @Test
    public void testStreamAudio() throws Exception {
        UUID testId = UUID.randomUUID();
        Sound mockSound = new Sound("Test", "test.mp3", "test.mp3");

        when(soundRepository.findById(testId)).thenReturn(Optional.of(mockSound));

        Resource mockResource = new ByteArrayResource("Audio Bytes".getBytes());
        when(storageService.loadResource(mockSound.getFilePath())).thenReturn(mockResource);

        mvc.perform(get("/api/v1/sounds/" + testId + "/stream"))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "audio/mpeg"))
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + mockSound.getOriginalFileName() + "\""));
    }

    @Test
    public void testSoundNotFound() throws Exception {
        UUID testId = UUID.randomUUID();

        when(soundRepository.findById(testId)).thenReturn(Optional.empty());

        mvc.perform(get("/api/v1/sounds/" + testId + "/stream"))
            .andExpect(status().isNotFound());
    }
}

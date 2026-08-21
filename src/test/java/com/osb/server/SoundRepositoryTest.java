package com.osb.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;


@DataJpaTest
public class SoundRepositoryTest {
    @Autowired
    SoundRepository soundRepository;

    @Test
    public void testSoundFoundById() {
        Sound mockSound = new Sound();
        UUID testid = UUID.randomUUID();
        mockSound.setId(testid);
        mockSound.setFilePath(testid + ".mp3");
        mockSound.setTitle("test");

        soundRepository.save(mockSound);

        Optional<Sound> retreivedOptional = soundRepository.findById(testid);

        assertTrue(retreivedOptional.isPresent());

        Sound retrievedSound = retreivedOptional.get();
        assertEquals(testid, retrievedSound.getId());
        assertEquals("test", retrievedSound.getTitle());
        assertEquals(testid + ".mp3", retrievedSound.getFilePath());
    }

}

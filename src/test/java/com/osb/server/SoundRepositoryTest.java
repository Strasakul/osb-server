package com.osb.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;


@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class SoundRepositoryTest {
    @Autowired
    private SoundRepository soundRepository;

    @Test
    public void testSaveAndRetrieveSoundMetadata() {
        UUID id = UUID.randomUUID();
        Sound mockSound = new Sound("Title", "test_sound.mp3", "test_sound.mp3");
        mockSound.setId(id);

        soundRepository.save(mockSound);

        Optional<Sound> retrievedOptional = soundRepository.findById(id);

        assertTrue(retrievedOptional.isPresent());
        assertEquals("Title", retrievedOptional.get().getTitle());
    }

    @Test
    public void testAllowDuplicateTitlesWithDifferentUUIDs(){
        Sound sound1 = new Sound("Title", "sound_1.mp3", "sound_1.mp3");
        Sound sound2 = new Sound("Title", "sound_2.mp3", "sound_2.mp3");
        sound1.setId(UUID.randomUUID());
        sound2.setId(UUID.randomUUID());

        soundRepository.save(sound1);
        soundRepository.save(sound2);

        List<Sound> sounds = soundRepository.findByTitle("Title");
        assertEquals(2, sounds.size());
    }

}

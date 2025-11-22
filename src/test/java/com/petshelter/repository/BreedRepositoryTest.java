package com.petshelter.repository;

import com.petshelter.entity.Breed;
import com.petshelter.entity.BreedSize;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class BreedRepositoryTest {

    @Autowired
    private BreedRepository breedRepository;

    @Test
    void shouldSaveBreed() {
        Breed breed = Breed.builder()
                .name("Labrador")
                .size(BreedSize.LARGE)
                .build();

        Breed saved = breedRepository.save(breed);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Labrador");
        assertThat(saved.getSize()).isEqualTo(BreedSize.LARGE);
    }

    @Test
    void shouldFindBreedByName() {
        Breed breed = Breed.builder()
                .name("Golden Retriever")
                .size(BreedSize.LARGE)
                .build();
        breedRepository.save(breed);

        Optional<Breed> found = breedRepository.findByName("Golden Retriever");

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Golden Retriever");
    }

    @Test
    void shouldReturnEmptyWhenBreedNotFoundByName() {
        Optional<Breed> found = breedRepository.findByName("NonExistent");

        assertThat(found).isEmpty();
    }

    @Test
    void shouldCheckIfBreedExistsByName() {
        Breed breed = Breed.builder()
                .name("Beagle")
                .size(BreedSize.SMALL)
                .build();
        breedRepository.save(breed);

        boolean exists = breedRepository.existsByName("Beagle");
        boolean notExists = breedRepository.existsByName("NonExistent");

        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }
}

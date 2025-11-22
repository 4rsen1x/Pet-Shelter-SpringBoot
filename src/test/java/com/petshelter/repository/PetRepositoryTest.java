package com.petshelter.repository;

import com.petshelter.entity.Breed;
import com.petshelter.entity.BreedSize;
import com.petshelter.entity.Pet;
import com.petshelter.entity.PetStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class PetRepositoryTest {

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private BreedRepository breedRepository;

    private Breed labrador;

    @BeforeEach
    void setUp() {
        labrador = breedRepository.save(Breed.builder()
                .name("Labrador")
                .size(BreedSize.LARGE)
                .build());
    }

    @Test
    void shouldSavePet() {
        Pet pet = Pet.builder()
                .name("Max")
                .breed(labrador)
                .age(3)
                .description("Friendly dog")
                .status(PetStatus.AVAILABLE)
                .arrivalDate(LocalDate.now())
                .build();

        Pet saved = petRepository.save(pet);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Max");
        assertThat(saved.getAge()).isEqualTo(3);
    }

    @Test
    void shouldFindPetsByStatus() {
        Pet available = Pet.builder()
                .name("Max")
                .breed(labrador)
                .age(3)
                .status(PetStatus.AVAILABLE)
                .arrivalDate(LocalDate.now())
                .build();

        Pet adopted = Pet.builder()
                .name("Buddy")
                .breed(labrador)
                .age(5)
                .status(PetStatus.ADOPTED)
                .arrivalDate(LocalDate.now())
                .build();

        petRepository.save(available);
        petRepository.save(adopted);

        List<Pet> availablePets = petRepository.findByStatus(PetStatus.AVAILABLE);

        assertThat(availablePets).hasSize(1);
        assertThat(availablePets.get(0).getName()).isEqualTo("Max");
    }

    @Test
    void shouldFindPetsByBreedIdAndAge() {
        Pet pet1 = Pet.builder()
                .name("Max")
                .breed(labrador)
                .age(3)
                .status(PetStatus.AVAILABLE)
                .arrivalDate(LocalDate.now())
                .build();

        Pet pet2 = Pet.builder()
                .name("Buddy")
                .breed(labrador)
                .age(5)
                .status(PetStatus.AVAILABLE)
                .arrivalDate(LocalDate.now())
                .build();

        petRepository.save(pet1);
        petRepository.save(pet2);

        List<Pet> filtered = petRepository.findByFilters(labrador.getId(), 3);

        assertThat(filtered).hasSize(1);
        assertThat(filtered.get(0).getName()).isEqualTo("Max");
    }

    @Test
    void shouldFindAllPetsWhenNoFiltersProvided() {
        Pet pet1 = Pet.builder()
                .name("Max")
                .breed(labrador)
                .age(3)
                .status(PetStatus.AVAILABLE)
                .arrivalDate(LocalDate.now())
                .build();

        Pet pet2 = Pet.builder()
                .name("Buddy")
                .breed(labrador)
                .age(5)
                .status(PetStatus.AVAILABLE)
                .arrivalDate(LocalDate.now())
                .build();

        petRepository.save(pet1);
        petRepository.save(pet2);

        List<Pet> allPets = petRepository.findByFilters(null, null);

        assertThat(allPets).hasSize(2);
    }
}

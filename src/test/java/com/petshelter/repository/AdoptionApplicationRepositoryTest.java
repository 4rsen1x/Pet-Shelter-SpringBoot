package com.petshelter.repository;

import com.petshelter.entity.*;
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
class AdoptionApplicationRepositoryTest {

    @Autowired
    private AdoptionApplicationRepository applicationRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private AdopterRepository adopterRepository;

    @Autowired
    private BreedRepository breedRepository;

    private Pet pet;
    private Adopter adopter;

    @BeforeEach
    void setUp() {
        Breed breed = breedRepository.save(Breed.builder()
                .name("Labrador")
                .size(BreedSize.LARGE)
                .build());

        pet = petRepository.save(Pet.builder()
                .name("Max")
                .breed(breed)
                .age(3)
                .status(PetStatus.AVAILABLE)
                .arrivalDate(LocalDate.now())
                .build());

        adopter = adopterRepository.save(Adopter.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("+1234567890")
                .address("123 Main St")
                .build());
    }

    @Test
    void shouldSaveAdoptionApplication() {
        AdoptionApplication application = AdoptionApplication.builder()
                .pet(pet)
                .adopter(adopter)
                .status(ApplicationStatus.PENDING)
                .applicationDate(LocalDate.now())
                .build();

        AdoptionApplication saved = applicationRepository.save(application);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStatus()).isEqualTo(ApplicationStatus.PENDING);
        assertThat(saved.getPet().getId()).isEqualTo(pet.getId());
    }

    @Test
    void shouldFindApplicationsByStatus() {
        AdoptionApplication pending = AdoptionApplication.builder()
                .pet(pet)
                .adopter(adopter)
                .status(ApplicationStatus.PENDING)
                .applicationDate(LocalDate.now())
                .build();

        AdoptionApplication approved = AdoptionApplication.builder()
                .pet(pet)
                .adopter(adopter)
                .status(ApplicationStatus.APPROVED)
                .applicationDate(LocalDate.now())
                .build();

        applicationRepository.save(pending);
        applicationRepository.save(approved);

        List<AdoptionApplication> pendingApps = applicationRepository.findByStatus(ApplicationStatus.PENDING);

        assertThat(pendingApps).hasSize(1);
        assertThat(pendingApps.get(0).getStatus()).isEqualTo(ApplicationStatus.PENDING);
    }

    @Test
    void shouldFindActivePetApplications() {
        AdoptionApplication pending = AdoptionApplication.builder()
                .pet(pet)
                .adopter(adopter)
                .status(ApplicationStatus.PENDING)
                .applicationDate(LocalDate.now())
                .build();

        AdoptionApplication rejected = AdoptionApplication.builder()
                .pet(pet)
                .adopter(adopter)
                .status(ApplicationStatus.REJECTED)
                .applicationDate(LocalDate.now())
                .build();

        applicationRepository.save(pending);
        applicationRepository.save(rejected);

        List<AdoptionApplication> activeApps = applicationRepository.findActivePetApplications(pet.getId());

        assertThat(activeApps).hasSize(1);
        assertThat(activeApps.get(0).getStatus()).isEqualTo(ApplicationStatus.PENDING);
    }

    @Test
    void shouldCheckIfHasActiveApplicationForPet() {
        AdoptionApplication application = AdoptionApplication.builder()
                .pet(pet)
                .adopter(adopter)
                .status(ApplicationStatus.PENDING)
                .applicationDate(LocalDate.now())
                .build();

        applicationRepository.save(application);

        boolean hasActive = applicationRepository.hasActiveApplicationForPet(pet.getId(), adopter.getId());

        assertThat(hasActive).isTrue();
    }

    @Test
    void shouldReturnFalseWhenNoActiveApplicationForPet() {
        boolean hasActive = applicationRepository.hasActiveApplicationForPet(pet.getId(), adopter.getId());

        assertThat(hasActive).isFalse();
    }
}

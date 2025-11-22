package com.petshelter.repository;

import com.petshelter.entity.Adopter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class AdopterRepositoryTest {

    @Autowired
    private AdopterRepository adopterRepository;

    @Test
    void shouldSaveAdopter() {
        Adopter adopter = Adopter.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("+1234567890")
                .address("123 Main St")
                .build();

        Adopter saved = adopterRepository.save(adopter);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getFirstName()).isEqualTo("John");
        assertThat(saved.getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    void shouldFindAdopterByEmail() {
        Adopter adopter = Adopter.builder()
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .phone("+9876543210")
                .address("456 Oak Ave")
                .build();
        adopterRepository.save(adopter);

        Optional<Adopter> found = adopterRepository.findByEmail("jane.smith@example.com");

        assertThat(found).isPresent();
        assertThat(found.get().getFirstName()).isEqualTo("Jane");
    }

    @Test
    void shouldReturnEmptyWhenAdopterNotFoundByEmail() {
        Optional<Adopter> found = adopterRepository.findByEmail("nonexistent@example.com");

        assertThat(found).isEmpty();
    }

    @Test
    void shouldCheckIfAdopterExistsByEmail() {
        Adopter adopter = Adopter.builder()
                .firstName("Bob")
                .lastName("Johnson")
                .email("bob.johnson@example.com")
                .phone("+1111111111")
                .address("789 Elm St")
                .build();
        adopterRepository.save(adopter);

        boolean exists = adopterRepository.existsByEmail("bob.johnson@example.com");
        boolean notExists = adopterRepository.existsByEmail("nonexistent@example.com");

        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    void shouldCheckIfAdopterExistsByPhone() {
        Adopter adopter = Adopter.builder()
                .firstName("Alice")
                .lastName("Williams")
                .email("alice.williams@example.com")
                .phone("+2222222222")
                .address("321 Pine St")
                .build();
        adopterRepository.save(adopter);

        boolean exists = adopterRepository.existsByPhone("+2222222222");
        boolean notExists = adopterRepository.existsByPhone("+9999999999");

        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }
}

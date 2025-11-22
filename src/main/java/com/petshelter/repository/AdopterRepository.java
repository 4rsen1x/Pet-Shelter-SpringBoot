package com.petshelter.repository;

import com.petshelter.entity.Adopter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdopterRepository extends JpaRepository<Adopter, Long> {
    Optional<Adopter> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
}

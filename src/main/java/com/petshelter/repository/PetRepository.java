package com.petshelter.repository;

import com.petshelter.entity.Pet;
import com.petshelter.entity.PetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PetRepository extends JpaRepository<Pet, Long> {
    List<Pet> findByStatus(PetStatus status);

    @Query("SELECT p FROM Pet p WHERE " +
           "(:breedId IS NULL OR p.breed.id = :breedId) AND " +
           "(:age IS NULL OR p.age = :age)")
    List<Pet> findByFilters(@Param("breedId") Long breedId, @Param("age") Integer age);
}

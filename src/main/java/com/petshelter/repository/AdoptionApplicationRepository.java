package com.petshelter.repository;

import com.petshelter.entity.AdoptionApplication;
import com.petshelter.entity.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdoptionApplicationRepository extends JpaRepository<AdoptionApplication, Long> {
    List<AdoptionApplication> findByStatus(ApplicationStatus status);

    @Query("SELECT a FROM AdoptionApplication a WHERE a.pet.id = :petId AND a.status IN ('PENDING', 'APPROVED')")
    List<AdoptionApplication> findActivePetApplications(@Param("petId") Long petId);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM AdoptionApplication a " +
           "WHERE a.pet.id = :petId AND a.adopter.id = :adopterId AND a.status IN ('PENDING', 'APPROVED')")
    boolean hasActiveApplicationForPet(@Param("petId") Long petId, @Param("adopterId") Long adopterId);
}

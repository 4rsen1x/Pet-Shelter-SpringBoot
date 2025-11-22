package com.petshelter.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "breeds")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Breed {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Breed name is required")
    @Size(min = 2, max = 30, message = "Breed name must be between 2 and 30 characters")
    @Column(nullable = false, unique = true, length = 30)
    private String name;

    @NotNull(message = "Breed size is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BreedSize size;

    @OneToMany(mappedBy = "breed", cascade = CascadeType.ALL, orphanRemoval = false)
    @Builder.Default
    private List<Pet> pets = new ArrayList<>();
}

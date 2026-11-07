package com.safecare.Safecare_Back.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String nomFichier;

    @NotBlank
    private String chemin;

    private LocalDateTime dateDepot;

    @ManyToOne(optional = false)
    @JsonIgnore
    private Prestataire prestataire;

    @PrePersist
    void initialiser() {
        if (dateDepot == null) {
            dateDepot = LocalDateTime.now();
        }
    }
}

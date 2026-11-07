package com.safecare.Safecare_Back.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
public abstract class Prestataire extends User {
    @NotBlank
    private String ville;
    @Positive
    private double tarifHoraire;

    // ========== Sprint 2 ==========
    private String description;
    private String photo;           // chemin ou URL de la photo
    private double latitude;
    private double longitude;

    @Enumerated(EnumType.STRING)
    private StatutCompte statutCompte = StatutCompte.EN_ATTENTE;

    @OneToMany(mappedBy = "prestataire", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Document> documents = new ArrayList<>();

    @OneToMany(mappedBy = "prestataire", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Disponibilite> disponibilites = new ArrayList<>();

    public abstract String getType();

    // Helpers Sprint 2
    public void ajouterDocument(Document doc) {
        doc.setPrestataire(this);
        documents.add(doc);
    }

    public void ajouterDisponibilite(Disponibilite dispo) {
        dispo.setPrestataire(this);
        disponibilites.add(dispo);
    }
}

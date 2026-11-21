package com.safecare.Safecare_Back.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class CritereScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String libelle;

    private double points;

    private double pointsMax;

    @ManyToOne(optional = false)
    @JsonIgnore
    private Prestataire prestataire;

    public CritereScore(String libelle, double pointsMax) {
        this.libelle = libelle;
        this.pointsMax = pointsMax;
    }
}

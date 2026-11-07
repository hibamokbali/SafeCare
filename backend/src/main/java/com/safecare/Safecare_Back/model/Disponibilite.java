package com.safecare.Safecare_Back.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Disponibilite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private DayOfWeek jour;

    private LocalTime heureDebut;
    private LocalTime heureFin;

    @ManyToOne(optional = false)
    @JsonIgnore
    private Prestataire prestataire;

    /**
     * Vérifie si la disponibilité couvre l'intervalle [debut, fin].
     * Les heures doivent être le même jour (jour de la semaine).
     */
    public boolean estDisponible(LocalTime debut, LocalTime fin) {
        if (debut == null || fin == null || heureDebut == null || heureFin == null) {
            return false;
        }
        return !debut.isBefore(heureDebut) && !fin.isAfter(heureFin) && !debut.isAfter(fin);
    }
}

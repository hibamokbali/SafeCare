package com.safecare.Safecare_Back.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateDemande;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private double montant;
    @Column(nullable = false)
    private String adresse;

    @Column(length = 1000)
    private String instructions;

    @Enumerated(EnumType.STRING)
    private StatutReservation statut;

    @ManyToOne(optional = false)
    private Client client;

    @ManyToOne(optional = false)
    private Prestataire prestataire;

    @PrePersist
    void initialiser() {
        if (dateDemande == null) dateDemande = LocalDateTime.now();
        if (statut == null) statut = StatutReservation.EN_ATTENTE;
    }


    /** T12 : montant = tarif horaire du prestataire x durée en heures (arrondi à 2 décimales). */
    public void calculerMontant() {
        double heures = Duration.between(dateDebut, dateFin).toMinutes() / 60.0;
        this.montant = Math.round(heures * prestataire.getTarifHoraire() * 100.0) / 100.0;
    }

    public void confirmer() {
        this.statut = StatutReservation.CONFIRMEE;
    }

    public void annuler() {
        this.statut = StatutReservation.ANNULEE;
    }

}

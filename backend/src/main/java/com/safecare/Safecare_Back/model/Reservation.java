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

    // T12 : montant = tarif x nb d'heures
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

    public void envoyerDemande() {
        this.dateDemande = LocalDateTime.now();
        this.statut = StatutReservation.EN_ATTENTE;
    }

    // annulation client : EN_ATTENTE, ou CONFIRMEE à plus de 12h du début
    public boolean verifierDelai() {
        if (statut == StatutReservation.EN_ATTENTE) return true;
        return statut == StatutReservation.CONFIRMEE
                && LocalDateTime.now().plusHours(12).isBefore(dateDebut);
    }

    public void annulerParClient() {
        if (!verifierDelai()) {
            throw new IllegalStateException("Annulation impossible : moins de 12 heures avant le début");
        }
        this.statut = StatutReservation.ANNULEE;
    }

    public boolean verifierPrestationTerminee() {
        return statut == StatutReservation.CONFIRMEE
                && dateFin != null && dateFin.isBefore(LocalDateTime.now());
    }

    public Evaluation evaluer(int note, String commentaire) {
        if (!verifierPrestationTerminee()) {
            throw new IllegalStateException("La prestation n'est pas encore terminée");
        }
        Evaluation evaluation = new Evaluation();
        evaluation.setNote(note);
        evaluation.setCommentaire(commentaire);
        evaluation.setReservation(this);
        return evaluation;
    }

}

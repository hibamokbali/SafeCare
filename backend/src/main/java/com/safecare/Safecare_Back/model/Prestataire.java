package com.safecare.Safecare_Back.model;

import jakarta.persistence.*;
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
    private String ville;
    private double tarifHoraire;

    private String description;
    private String photo;
    private double latitude;
    private double longitude;

    @Enumerated(EnumType.STRING)
    private StatutCompte statutCompte = StatutCompte.EN_ATTENTE;

    @OneToMany(mappedBy = "prestataire", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Document> documents = new ArrayList<>();

    @OneToMany(mappedBy = "prestataire", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Disponibilite> disponibilites = new ArrayList<>();

    // default 0 pour les prestataires déjà en base
    @Column(columnDefinition = "double precision default 0 not null")
    private double score;

    @Column(columnDefinition = "double precision default 0 not null")
    private double penalite;

    @Column(columnDefinition = "double precision default 0 not null")
    private double noteMoyenne;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(20) default 'AUCUN'")
    private Badge badge = Badge.AUCUN;

    @OneToMany(mappedBy = "prestataire", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<CritereScore> criteres = new ArrayList<>();

    public abstract String getType();

    public void ajouterDocument(Document doc) {
        doc.setPrestataire(this);
        documents.add(doc);
    }

    public void ajouterDisponibilite(Disponibilite dispo) {
        dispo.setPrestataire(this);
        disponibilites.add(dispo);
    }

    // score /20 = critères + bonus avis (4.5 -> +3, 3.5 -> +2, 2.5 -> +1) - pénalité
    public double calculerScore() {
        double total = 0;
        for (CritereScore c : criteres) {
            total += c.getPoints();
        }
        if (noteMoyenne >= 4.5) total += 3;
        else if (noteMoyenne >= 3.5) total += 2;
        else if (noteMoyenne >= 2.5) total += 1;
        total -= penalite;
        total = Math.max(0, Math.min(20, total));
        this.score = Math.round(total * 10) / 10.0;
        return score;
    }

    public void attribuerBadge() {
        if (score >= 18) badge = Badge.PLATINE;
        else if (score >= 16) badge = Badge.OR;
        else if (score >= 13) badge = Badge.ARGENT;
        else if (score >= 10) badge = Badge.BRONZE;
        else badge = Badge.AUCUN;
    }

    public void sanctionner(double points) {
        if (points <= 0) {
            throw new IllegalArgumentException("Le nombre de points de la sanction doit être positif");
        }
        this.penalite += points;
        calculerScore();
        attribuerBadge();
    }
}

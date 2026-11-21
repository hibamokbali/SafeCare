package com.safecare.Safecare_Back.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Min(1)
    @Max(5)
    private int note;

    @Column(length = 1000)
    private String commentaire;

    private LocalDateTime dateEvaluation;

    // une seule évaluation par réservation
    @OneToOne(optional = false)
    @JoinColumn(unique = true)
    @JsonIgnore
    private Reservation reservation;

    @PrePersist
    void initialiser() {
        if (dateEvaluation == null) dateEvaluation = LocalDateTime.now();
    }
}

package com.safecare.Safecare_Back.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TypeNotification type;

    private String objet;

    @Column(length = 2000)
    private String contenu;

    private LocalDateTime dateEnvoi;

    @ManyToOne(optional = false)
    private User destinataire;

    @ManyToOne
    private Reservation reservation;

    @PrePersist
    void initialiser() {
        if (dateEnvoi == null) dateEnvoi = LocalDateTime.now();
    }

}

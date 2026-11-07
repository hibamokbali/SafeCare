package com.safecare.Safecare_Back.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 2000)
    private String contenu;

    private LocalDateTime dateEnvoi;

    // @JsonIgnore : évite une boucle infinie conversation -> messages -> conversation
    @ManyToOne(optional = false)
    @JsonIgnore
    private Conversation conversation;

    @ManyToOne(optional = false)
    private User expediteur;

    @PrePersist
    void initialiser() {
        if (dateEnvoi == null) dateEnvoi = LocalDateTime.now();
    }

}

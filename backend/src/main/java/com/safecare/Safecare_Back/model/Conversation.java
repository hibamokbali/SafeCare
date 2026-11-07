package com.safecare.Safecare_Back.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateCreation;

    @ManyToOne(optional = false)
    private Client client;

    @ManyToOne(optional = false)
    private Prestataire prestataire;

    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("dateEnvoi ASC, id ASC")
    private List<Message> messages = new ArrayList<>();

    @PrePersist
    void initialiser() {
        if (dateCreation == null) dateCreation = LocalDateTime.now();
    }

    public void ajouterMessage(Message m) {
        m.setConversation(this);
        messages.add(m);
    }

}

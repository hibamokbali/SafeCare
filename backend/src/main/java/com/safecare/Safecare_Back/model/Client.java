package com.safecare.Safecare_Back.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Client extends User {

    // ========== Sprint 2 ==========
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Enfant> enfants = new ArrayList<>();

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Animal> animaux = new ArrayList<>();

    public void ajouterEnfant(Enfant enfant) {
        enfant.setClient(this);
        enfants.add(enfant);
    }

    public void ajouterAnimal(Animal animal) {
        animal.setClient(this);
        animaux.add(animal);
    }
}

package com.safecare.Safecare_Back.model;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Petsitter extends Prestataire {

    private String typesAnimaux;
    private boolean possedeJardin;
    @Override
    public String getType() { return "PETSITTING"; }

}

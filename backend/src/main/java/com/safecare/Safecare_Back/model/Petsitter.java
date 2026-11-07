package com.safecare.Safecare_Back.model;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Petsitter extends Prestataire {

    @NotBlank
    private String typesAnimaux;
    private boolean possedeJardin;
    @Override
    public String getType() { return "PETSITTING"; }
    public String getTypesAnimaux() {
        return typesAnimaux;
    }

    public void setTypesAnimaux(String typesAnimaux) {
        this.typesAnimaux = typesAnimaux;
    }

    public boolean isPossedeJardin() {
        return possedeJardin;
    }

    public void setPossedeJardin(boolean possedeJardin) {
        this.possedeJardin = possedeJardin;
    }
}

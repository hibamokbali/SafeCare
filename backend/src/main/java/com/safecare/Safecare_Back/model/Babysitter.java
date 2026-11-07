package com.safecare.Safecare_Back.model;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Babysitter extends Prestataire {


    @Min(1)
    private int nbEnfantsMax;

    private boolean premiersSecours;
    @Override
    public String getType() { return "BABYSITTING"; }

    public int getNbEnfantsMax() {
        return nbEnfantsMax;
    }

    public void setNbEnfantsMax(int nbEnfantsMax) {
        this.nbEnfantsMax = nbEnfantsMax;
    }

    public boolean isPremiersSecours() {
        return premiersSecours;
    }

    public void setPremiersSecours(boolean premiersSecours) {
        this.premiersSecours = premiersSecours;
    }
}

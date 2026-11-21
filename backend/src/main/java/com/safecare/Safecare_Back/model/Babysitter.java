package com.safecare.Safecare_Back.model;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Babysitter extends Prestataire {

    private int nbEnfantsMax;

    private boolean premiersSecours;
    @Override
    public String getType() { return "BABYSITTING"; }

}

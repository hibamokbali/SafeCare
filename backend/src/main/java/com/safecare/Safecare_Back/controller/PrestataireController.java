package com.safecare.Safecare_Back.controller;


import com.safecare.Safecare_Back.model.Babysitter;
import com.safecare.Safecare_Back.model.Petsitter;
import com.safecare.Safecare_Back.model.Prestataire;
import com.safecare.Safecare_Back.service.PrestataireService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PrestataireController {

    private final PrestataireService service;

    // US-02
    @GetMapping("/prestataires")
    public List<Prestataire> lister(@RequestParam(required = false) String ville,
                                    @RequestParam(required = false) String type) {
        return service.rechercher(ville, type);
    }
    @GetMapping("/prestataires/tous")
    public List<Prestataire> listerTous() {
        return service.listerTous();
    }
    @GetMapping("/prestataires/{id}")
    public Prestataire trouver(@PathVariable Long id) {
        return service.trouverParId(id);
    }

    // US-01 : ajouter
    @PostMapping("/babysitters")
    @ResponseStatus(HttpStatus.CREATED)
    public Babysitter ajouterBabysitter(@Valid @RequestBody Babysitter babysitter) {
        return service.ajouterBabysitter(babysitter);
    }

    @PostMapping("/petsitters")
    @ResponseStatus(HttpStatus.CREATED)
    public Petsitter ajouterPetsitter(@Valid @RequestBody Petsitter petsitter) {
        return service.ajouterPetsitter(petsitter);
    }

    // US-01 : modifier
    @PutMapping("/babysitters/{id}")
    public Babysitter modifierBabysitter(@PathVariable Long id,
                                         @Valid @RequestBody Babysitter babysitter) {
        return service.modifierBabysitter(id, babysitter);
    }

    @PutMapping("/petsitters/{id}")
    public Petsitter modifierPetsitter(@PathVariable Long id,
                                       @Valid @RequestBody Petsitter petsitter) {
        return service.modifierPetsitter(id, petsitter);
    }

    // US-01 : supprimer
    @DeleteMapping("/prestataires/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}

package com.safecare.Safecare_Back.controller;

import com.safecare.Safecare_Back.model.Enfant;
import com.safecare.Safecare_Back.service.EnfantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EnfantController {

    private final EnfantService service;

    public EnfantController(EnfantService service) {
        this.service = service;
    }

    @GetMapping("/clients/{clientId}/enfants")
    public List<Enfant> lister(@PathVariable Long clientId) {
        return service.listerParClient(clientId);
    }

    @GetMapping("/enfants/{id}")
    public Enfant trouver(@PathVariable Long id) {
        return service.trouverParId(id);
    }

    @PostMapping("/clients/{clientId}/enfants")
    @ResponseStatus(HttpStatus.CREATED)
    public Enfant ajouter(@PathVariable Long clientId, @Valid @RequestBody Enfant enfant) {
        return service.ajouter(clientId, enfant);
    }

    @PutMapping("/enfants/{id}")
    public Enfant modifier(@PathVariable Long id, @Valid @RequestBody Enfant enfant) {
        return service.modifier(id, enfant);
    }

    @DeleteMapping("/enfants/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}

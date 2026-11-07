package com.safecare.Safecare_Back.controller;

import com.safecare.Safecare_Back.model.Disponibilite;
import com.safecare.Safecare_Back.service.DisponibiliteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DisponibiliteController {

    private final DisponibiliteService service;

    @GetMapping("/prestataires/{prestataireId}/disponibilites")
    public List<Disponibilite> lister(@PathVariable Long prestataireId) {
        return service.listerParPrestataire(prestataireId);
    }

    @GetMapping("/disponibilites/{id}")
    public Disponibilite trouver(@PathVariable Long id) {
        return service.trouverParId(id);
    }

    @PostMapping("/prestataires/{prestataireId}/disponibilites")
    @ResponseStatus(HttpStatus.CREATED)
    public Disponibilite ajouter(@PathVariable Long prestataireId, @Valid @RequestBody Disponibilite disponibilite) {
        return service.ajouter(prestataireId, disponibilite);
    }

    @PutMapping("/disponibilites/{id}")
    public Disponibilite modifier(@PathVariable Long id, @Valid @RequestBody Disponibilite disponibilite) {
        return service.modifier(id, disponibilite);
    }

    @DeleteMapping("/disponibilites/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    /** Vérifie la disponibilité d'un prestataire sur un créneau. */
    @GetMapping("/prestataires/{prestataireId}/disponible")
    public Map<String, Boolean> estDisponible(
            @PathVariable Long prestataireId,
            @RequestParam DayOfWeek jour,
            @RequestParam LocalTime debut,
            @RequestParam LocalTime fin) {
        boolean dispo = service.estDisponible(prestataireId, jour, debut, fin);
        return Map.of("disponible", dispo);
    }
}

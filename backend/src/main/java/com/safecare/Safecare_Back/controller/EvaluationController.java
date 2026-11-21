package com.safecare.Safecare_Back.controller;

import com.safecare.Safecare_Back.model.Evaluation;
import com.safecare.Safecare_Back.service.EvaluationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EvaluationController {

    private final EvaluationService service;

    public EvaluationController(EvaluationService service) {
        this.service = service;
    }

    public record EvaluationDemande(int note, String commentaire) {}

    @PostMapping("/reservations/{id}/evaluation")
    @ResponseStatus(HttpStatus.CREATED)
    public Evaluation evaluer(@PathVariable Long id,
                              @RequestParam Long clientId,
                              @RequestBody EvaluationDemande demande) {
        return service.evaluer(id, clientId, demande.note(), demande.commentaire());
    }

    @GetMapping("/reservations/{id}/evaluation")
    public Evaluation trouver(@PathVariable Long id) {
        return service.trouverParReservation(id);
    }

    @GetMapping("/prestataires/{id}/evaluations")
    public List<Evaluation> lister(@PathVariable Long id) {
        return service.listerParPrestataire(id);
    }
}

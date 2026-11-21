package com.safecare.Safecare_Back.controller;

import com.safecare.Safecare_Back.model.Reservation;
import com.safecare.Safecare_Back.service.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService service;

    public ReservationController(ReservationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation reserver(@RequestParam Long prestataireId,
                                @RequestParam(required = false) Long clientId,
                                @RequestBody Reservation requete) {
        return service.creer(prestataireId, clientId, requete);
    }

    @GetMapping
    public List<Reservation> lister(@RequestParam(required = false) Long prestataireId,
                                    @RequestParam(required = false) Long clientId,
                                    @RequestParam(required = false) String clientEmail) {
        return service.lister(prestataireId, clientId, clientEmail);
    }

    @GetMapping("/{id}")
    public Reservation trouver(@PathVariable Long id) {
        return service.trouverParId(id);
    }

    @PutMapping("/{id}/confirmer")
    public Reservation confirmer(@PathVariable Long id,
                                 @RequestParam(required = false) Long prestataireId) {
        return service.confirmer(id, prestataireId);
    }

    @PutMapping("/{id}/annuler")
    public Reservation annuler(@PathVariable Long id,
                               @RequestParam(required = false) Long prestataireId) {
        return service.annuler(id, prestataireId);
    }

    @PutMapping("/{id}/annuler-par-client")
    public Reservation annulerParClient(@PathVariable Long id, @RequestParam Long clientId) {
        return service.annulerParClient(id, clientId);
    }
}

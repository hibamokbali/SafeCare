package com.safecare.Safecare_Back.controller;

import com.safecare.Safecare_Back.model.Reservation;
import com.safecare.Safecare_Back.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService service;

    // US-03
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation reserver(@RequestParam Long prestataireId,
                                @RequestBody Reservation requete) {
        return service.creer(prestataireId, requete);
    }

    @GetMapping
    public List<Reservation> lister(@RequestParam(required = false) Long prestataireId,
                                    @RequestParam(required = false) String clientEmail) {
        return service.lister(prestataireId, clientEmail);
    }

    @GetMapping("/{id}")
    public Reservation trouver(@PathVariable Long id) {
        return service.trouverParId(id);
    }

    // US-05
    @PutMapping("/{id}/confirmer")
    public Reservation confirmer(@PathVariable Long id) {
        return service.confirmer(id);
    }

    @PutMapping("/{id}/annuler")
    public Reservation annuler(@PathVariable Long id) {
        return service.annuler(id);
    }
}

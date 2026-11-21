package com.safecare.Safecare_Back.controller;

import com.safecare.Safecare_Back.model.Prestataire;
import com.safecare.Safecare_Back.model.StatutCompte;
import com.safecare.Safecare_Back.service.AdministrateurService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdministrateurController {

    private final AdministrateurService service;

    public AdministrateurController(AdministrateurService service) {
        this.service = service;
    }

    @GetMapping("/prestataires")
    public List<Prestataire> lister(@RequestParam Long adminId,
                                    @RequestParam(required = false) StatutCompte statut) {
        return service.listerPrestataires(adminId, statut);
    }

    @PutMapping("/prestataires/{id}/approuver")
    public Prestataire approuver(@PathVariable Long id, @RequestParam Long adminId) {
        return service.approuver(adminId, id);
    }

    @PutMapping("/prestataires/{id}/refuser")
    public Prestataire refuser(@PathVariable Long id, @RequestParam Long adminId) {
        return service.refuser(adminId, id);
    }

    @PutMapping("/criteres/{critereId}")
    public Prestataire noterCritere(@PathVariable Long critereId,
                                    @RequestParam Long adminId,
                                    @RequestParam double points) {
        return service.noterCritere(adminId, critereId, points);
    }

    @PutMapping("/prestataires/{id}/sanctionner")
    public Prestataire sanctionner(@PathVariable Long id,
                                   @RequestParam Long adminId,
                                   @RequestParam double points) {
        return service.sanctionner(adminId, id, points);
    }

    @GetMapping("/statistiques")
    public Map<String, Object> statistiques(@RequestParam Long adminId) {
        return service.statistiques(adminId);
    }
}

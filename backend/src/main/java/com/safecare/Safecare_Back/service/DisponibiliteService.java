package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.Disponibilite;
import com.safecare.Safecare_Back.model.Prestataire;
import com.safecare.Safecare_Back.repository.DisponibiliteRepository;
import com.safecare.Safecare_Back.repository.PrestataireRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DisponibiliteService {

    private final DisponibiliteRepository disponibiliteRepository;
    private final PrestataireRepository prestataireRepository;

    @Transactional(readOnly = true)
    public List<Disponibilite> listerParPrestataire(Long prestataireId) {
        verifierPrestataire(prestataireId);
        return disponibiliteRepository.findByPrestataireId(prestataireId);
    }

    @Transactional(readOnly = true)
    public Disponibilite trouverParId(Long id) {
        return disponibiliteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Disponibilité introuvable : " + id));
    }

    @Transactional
    public Disponibilite ajouter(Long prestataireId, Disponibilite disponibilite) {
        Prestataire prestataire = verifierPrestataire(prestataireId);
        disponibilite.setId(null);
        disponibilite.setPrestataire(prestataire);
        return disponibiliteRepository.save(disponibilite);
    }

    @Transactional
    public Disponibilite modifier(Long id, Disponibilite donnees) {
        Disponibilite dispo = trouverParId(id);
        dispo.setJour(donnees.getJour());
        dispo.setHeureDebut(donnees.getHeureDebut());
        dispo.setHeureFin(donnees.getHeureFin());
        return disponibiliteRepository.save(dispo);
    }

    @Transactional
    public void supprimer(Long id) {
        if (!disponibiliteRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Disponibilité introuvable : " + id);
        }
        disponibiliteRepository.deleteById(id);
    }

    /**
     * Vérifie si le prestataire est disponible sur un créneau donné.
     */
    @Transactional(readOnly = true)
    public boolean estDisponible(Long prestataireId, DayOfWeek jour, LocalTime debut, LocalTime fin) {
        List<Disponibilite> dispos = disponibiliteRepository.findByPrestataireIdAndJour(prestataireId, jour);
        return dispos.stream().anyMatch(d -> d.estDisponible(debut, fin));
    }

    private Prestataire verifierPrestataire(Long id) {
        return prestataireRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestataire introuvable : " + id));
    }
}

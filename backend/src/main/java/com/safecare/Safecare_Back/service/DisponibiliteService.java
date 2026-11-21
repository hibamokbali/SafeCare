package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.Disponibilite;
import com.safecare.Safecare_Back.model.Prestataire;
import com.safecare.Safecare_Back.repository.DisponibiliteRepository;
import com.safecare.Safecare_Back.repository.PrestataireRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Service
public class DisponibiliteService {

    private final DisponibiliteRepository disponibiliteRepository;
    private final PrestataireRepository prestataireRepository;

    public DisponibiliteService(DisponibiliteRepository disponibiliteRepository, PrestataireRepository prestataireRepository) {
        this.disponibiliteRepository = disponibiliteRepository;
        this.prestataireRepository = prestataireRepository;
    }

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
        verifierCreneau(disponibilite);
        disponibilite.setId(null);
        disponibilite.setPrestataire(prestataire);
        return disponibiliteRepository.save(disponibilite);
    }

    @Transactional
    public Disponibilite modifier(Long id, Disponibilite donnees) {
        Disponibilite dispo = trouverParId(id);
        verifierCreneau(donnees);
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

    @Transactional(readOnly = true)
    public boolean estDisponible(Long prestataireId, DayOfWeek jour, LocalTime debut, LocalTime fin) {
        List<Disponibilite> dispos = disponibiliteRepository.findByPrestataireIdAndJour(prestataireId, jour);
        return dispos.stream().anyMatch(d -> d.estDisponible(debut, fin));
    }

    private void verifierCreneau(Disponibilite d) {
        if (d.getJour() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le jour est obligatoire");
        }
        if (d.getHeureDebut() == null || d.getHeureFin() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les heures de début et de fin sont obligatoires");
        }
        if (!d.getHeureFin().isAfter(d.getHeureDebut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'heure de fin doit être après l'heure de début");
        }
    }

    private Prestataire verifierPrestataire(Long id) {
        return prestataireRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestataire introuvable : " + id));
    }
}

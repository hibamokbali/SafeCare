package com.safecare.Safecare_Back.service;


import com.safecare.Safecare_Back.model.Babysitter;
import com.safecare.Safecare_Back.model.Petsitter;
import com.safecare.Safecare_Back.model.Prestataire;
import com.safecare.Safecare_Back.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

/** US-01 (gérer les prestataires) et US-02 (consulter la liste). */
@Service
@RequiredArgsConstructor
public class PrestataireService {

    private final PrestataireRepository prestataireRepository;
    private final BabysitterRepository babysitterRepository;
    private final PetsitterRepository petsitterRepository;
    private final ReservationRepository reservationRepository;
    private final ConversationRepository conversationRepository;

    // ---------- US-02 : consulter ----------

    /** Liste des prestataires, filtrable par ville et par type ("babysitter" ou "petsitter"). */
    @Transactional(readOnly = true)
    public List<Prestataire> rechercher(String ville, String type) {
        List<Prestataire> liste;

        if (type == null || type.isBlank()) {
            liste = prestataireRepository.findAll();
        } else if (type.equalsIgnoreCase("babysitter")) {
            liste = new ArrayList<>(babysitterRepository.findAll());
        } else if (type.equalsIgnoreCase("petsitter")) {
            liste = new ArrayList<>(petsitterRepository.findAll());
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Type inconnu : utilise 'babysitter' ou 'petsitter'");
        }

        if (ville != null && !ville.isBlank()) {
            String villeCherchee = ville.trim();
            liste = liste.stream()
                    .filter(p -> p.getVille().equalsIgnoreCase(villeCherchee))
                    .toList();
        }
        return liste;
    }

    @Transactional(readOnly = true)
    public Prestataire trouverParId(Long id) {
        return prestataireRepository.findById(id)
                .orElseThrow(() -> introuvable(id));
    }

    // ---------- US-01 : ajouter ----------

    @Transactional
    public Babysitter ajouterBabysitter(Babysitter babysitter) {
        babysitter.setId(null);
        return babysitterRepository.save(babysitter);
    }

    @Transactional
    public Petsitter ajouterPetsitter(Petsitter petsitter) {
        petsitter.setId(null);
        return petsitterRepository.save(petsitter);
    }

    // ---------- US-01 : modifier ----------

    @Transactional
    public Babysitter modifierBabysitter(Long id, Babysitter donnees) {
        Babysitter babysitter = babysitterRepository.findById(id)
                .orElseThrow(() -> introuvable(id));
        copierChampsCommuns(babysitter, donnees);
        babysitter.setNbEnfantsMax(donnees.getNbEnfantsMax());
        babysitter.setPremiersSecours(donnees.isPremiersSecours());
        return babysitterRepository.save(babysitter);
    }

    @Transactional
    public Petsitter modifierPetsitter(Long id, Petsitter donnees) {
        Petsitter petsitter = petsitterRepository.findById(id)
                .orElseThrow(() -> introuvable(id));
        copierChampsCommuns(petsitter, donnees);
        petsitter.setTypesAnimaux(donnees.getTypesAnimaux());
        petsitter.setPossedeJardin(donnees.isPossedeJardin());
        return petsitterRepository.save(petsitter);
    }

    // ---------- US-01 : supprimer ----------

    @Transactional
    public void supprimer(Long id) {
        if (!prestataireRepository.existsById(id)) {
            throw introuvable(id);
        }
        if (reservationRepository.existsByPrestataireId(id)
                || conversationRepository.existsByPrestataireId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible de supprimer ce prestataire : il a des réservations ou des conversations");
        }
        prestataireRepository.deleteById(id);
    }
    @Transactional(readOnly = true)
    public List<Prestataire> listerTous() {
        return prestataireRepository.findAll();
    }

    // ---------- utilitaires ----------

    private void copierChampsCommuns(Prestataire cible, Prestataire source) {
        cible.setNom(source.getNom());
        cible.setPrenom(source.getPrenom());
        cible.setEmail(source.getEmail());
        cible.setTelephone(source.getTelephone());
        cible.setVille(source.getVille());
        cible.setTarifHoraire(source.getTarifHoraire());
        // Sprint 2
        cible.setDescription(source.getDescription());
        cible.setPhoto(source.getPhoto());
        cible.setLatitude(source.getLatitude());
        cible.setLongitude(source.getLongitude());
        if (source.getStatutCompte() != null) {
            cible.setStatutCompte(source.getStatutCompte());
        }
    }

    private ResponseStatusException introuvable(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestataire introuvable : " + id);
    }
}

package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.*;
import com.safecare.Safecare_Back.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdministrateurService {

    private final AdministrateurRepository administrateurRepository;
    private final PrestataireRepository prestataireRepository;
    private final CritereScoreRepository critereScoreRepository;
    private final ClientRepository clientRepository;
    private final ReservationRepository reservationRepository;
    private final EvaluationRepository evaluationRepository;
    private final PrestataireService prestataireService;
    private final NotificationService notificationService;

    public AdministrateurService(
            AdministrateurRepository administrateurRepository,
            PrestataireRepository prestataireRepository,
            CritereScoreRepository critereScoreRepository,
            ClientRepository clientRepository,
            ReservationRepository reservationRepository,
            EvaluationRepository evaluationRepository,
            PrestataireService prestataireService,
            NotificationService notificationService) {
        this.administrateurRepository = administrateurRepository;
        this.prestataireRepository = prestataireRepository;
        this.critereScoreRepository = critereScoreRepository;
        this.clientRepository = clientRepository;
        this.reservationRepository = reservationRepository;
        this.evaluationRepository = evaluationRepository;
        this.prestataireService = prestataireService;
        this.notificationService = notificationService;
    }

    public void verifierAdministrateur(Long adminId) {
        if (adminId == null || !administrateurRepository.existsById(adminId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Action réservée à l'administrateur");
        }
    }

    @Transactional(readOnly = true)
    public List<Prestataire> listerPrestataires(Long adminId, StatutCompte statut) {
        verifierAdministrateur(adminId);
        return statut == null
                ? prestataireRepository.findAllByOrderByNomAsc()
                : prestataireRepository.findByStatutCompteOrderByNomAsc(statut);
    }

    @Transactional
    public Prestataire approuver(Long adminId, Long prestataireId) {
        verifierAdministrateur(adminId);
        Prestataire p = prestataireService.trouverParId(prestataireId);
        if (p.getStatutCompte() == StatutCompte.APPROUVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce compte est déjà approuvé");
        }
        if (p.getVille() == null || p.getVille().isBlank() || p.getTarifHoraire() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible d'approuver : le profil est incomplet (ville et tarif horaire)");
        }
        if (p.getDocuments().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible d'approuver : le prestataire n'a déposé aucun document justificatif");
        }
        p.setStatutCompte(StatutCompte.APPROUVE);
        Prestataire enregistre = prestataireRepository.save(p);
        notificationService.notifierCompteApprouve(enregistre);
        return enregistre;
    }

    @Transactional
    public Prestataire refuser(Long adminId, Long prestataireId) {
        verifierAdministrateur(adminId);
        Prestataire p = prestataireService.trouverParId(prestataireId);
        if (p.getStatutCompte() == StatutCompte.REFUSE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce compte est déjà refusé");
        }
        p.setStatutCompte(StatutCompte.REFUSE);
        Prestataire enregistre = prestataireRepository.save(p);
        notificationService.notifierCompteRefuse(enregistre);
        return enregistre;
    }

    @Transactional
    public Prestataire noterCritere(Long adminId, Long critereId, double points) {
        verifierAdministrateur(adminId);
        CritereScore critere = critereScoreRepository.findById(critereId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Critère introuvable : " + critereId));
        if (points < 0 || points > critere.getPointsMax()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Les points de « " + critere.getLibelle() + " » doivent être entre 0 et " + critere.getPointsMax());
        }
        critere.setPoints(points);
        Prestataire p = critere.getPrestataire();
        p.calculerScore();
        p.attribuerBadge();
        return prestataireRepository.save(p);
    }

    @Transactional
    public Prestataire sanctionner(Long adminId, Long prestataireId, double points) {
        verifierAdministrateur(adminId);
        Prestataire p = prestataireService.consulterScore(prestataireId);
        try {
            p.sanctionner(points);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return prestataireRepository.save(p);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> statistiques(Long adminId) {
        verifierAdministrateur(adminId);
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("nbClients", clientRepository.count());
        stats.put("nbPrestataires", prestataireRepository.count());
        stats.put("prestatairesEnAttente", prestataireRepository.countByStatutCompte(StatutCompte.EN_ATTENTE));
        stats.put("prestatairesApprouves", prestataireRepository.countByStatutCompte(StatutCompte.APPROUVE));
        stats.put("prestatairesRefuses", prestataireRepository.countByStatutCompte(StatutCompte.REFUSE));
        stats.put("nbReservations", reservationRepository.count());
        stats.put("reservationsEnAttente", reservationRepository.countByStatut(StatutReservation.EN_ATTENTE));
        stats.put("reservationsConfirmees", reservationRepository.countByStatut(StatutReservation.CONFIRMEE));
        stats.put("reservationsAnnulees", reservationRepository.countByStatut(StatutReservation.ANNULEE));
        stats.put("montantTotalConfirme", reservationRepository.montantTotalConfirme());
        stats.put("nbEvaluations", evaluationRepository.count());
        Double moyenne = evaluationRepository.moyenneGlobale();
        stats.put("noteMoyenneGlobale", moyenne == null ? 0 : Math.round(moyenne * 10) / 10.0);
        Map<String, Long> badges = new LinkedHashMap<>();
        for (Badge b : Badge.values()) {
            badges.put(b.name(), prestataireRepository.countByBadge(b));
        }
        stats.put("prestatairesParBadge", badges);
        return stats;
    }
}

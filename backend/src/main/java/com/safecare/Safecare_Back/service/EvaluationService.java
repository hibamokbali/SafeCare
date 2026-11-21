package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.*;
import com.safecare.Safecare_Back.repository.EvaluationRepository;
import com.safecare.Safecare_Back.repository.PrestataireRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final PrestataireRepository prestataireRepository;
    private final ReservationService reservationService;
    private final PrestataireService prestataireService;

    public EvaluationService(
            EvaluationRepository evaluationRepository,
            PrestataireRepository prestataireRepository,
            ReservationService reservationService,
            PrestataireService prestataireService) {
        this.evaluationRepository = evaluationRepository;
        this.prestataireRepository = prestataireRepository;
        this.reservationService = reservationService;
        this.prestataireService = prestataireService;
    }

    @Transactional
    public Evaluation evaluer(Long reservationId, Long clientId, int note, String commentaire) {
        Reservation reservation = reservationService.trouverParId(reservationId);

        if (clientId == null || !reservation.getClient().getId().equals(clientId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Seul le client de cette réservation peut l'évaluer");
        }
        if (note < 1 || note > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La note doit être entre 1 et 5");
        }
        if (evaluationRepository.existsByReservationId(reservationId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette prestation a déjà été évaluée");
        }
        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une réservation annulée ne peut pas être évaluée");
        }
        if (!reservation.verifierPrestationTerminee()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Vous pourrez évaluer le prestataire après la fin de la prestation confirmée");
        }

        Evaluation evaluation = evaluationRepository.save(
                reservation.evaluer(note, commentaire == null ? null : commentaire.trim()));

        // recalcul moyenne -> score -> badge
        Prestataire prestataire = prestataireService.consulterScore(reservation.getPrestataire().getId());
        Double moyenne = evaluationRepository.moyenneParPrestataire(prestataire.getId());
        prestataire.setNoteMoyenne(moyenne == null ? 0 : Math.round(moyenne * 10) / 10.0);
        prestataire.calculerScore();
        prestataire.attribuerBadge();
        prestataireRepository.save(prestataire);

        return evaluation;
    }

    @Transactional(readOnly = true)
    public Evaluation trouverParReservation(Long reservationId) {
        return evaluationRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Cette réservation n'a pas encore été évaluée"));
    }

    @Transactional(readOnly = true)
    public List<Evaluation> listerParPrestataire(Long prestataireId) {
        prestataireService.trouverParId(prestataireId);
        return evaluationRepository.findByReservationPrestataireIdOrderByDateEvaluationDesc(prestataireId);
    }
}

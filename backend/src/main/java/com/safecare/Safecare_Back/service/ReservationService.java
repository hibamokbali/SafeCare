package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.Client;
import com.safecare.Safecare_Back.model.Prestataire;
import com.safecare.Safecare_Back.model.Reservation;
import com.safecare.Safecare_Back.model.StatutReservation;
import com.safecare.Safecare_Back.repository.PrestataireRepository;
import com.safecare.Safecare_Back.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

/** US-03 (réserver) et US-05 (gérer une demande : confirmer / annuler). */
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final PrestataireRepository prestataireRepository;
    private final ClientService clientService;
    private final NotificationService notificationService;

    // ---------- US-03 : réserver un prestataire ----------

    @Transactional
    public Reservation creer(Long prestataireId, Reservation req) {
        Client c = req.getClient();
        if (c == null || estVide(c.getNom()) || estVide(c.getPrenom()) || estVide(c.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Nom, prénom et email du client sont obligatoires");
        }
        if (req.getDateDebut() == null || req.getDateFin() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Les dates de début et de fin sont obligatoires");
        }
        if (!req.getDateFin().isAfter(req.getDateDebut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La date de fin doit être après la date de début");
        }
        if (req.getDateDebut().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La date de début ne peut pas être dans le passé");
        }
        if (estVide(req.getAdresse())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "L'adresse est obligatoire");
        }

        Prestataire prestataire = prestataireRepository.findById(prestataireId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Prestataire introuvable : " + prestataireId));

        Client client = clientService.trouverOuCreer(
                c.getNom(), c.getPrenom(), c.getEmail(), c.getTelephone());

        // Nouvelle réservation : on ne reprend que les données saisies par le client
        // (id, montant et statut ne doivent jamais venir de la requête).
        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setPrestataire(prestataire);
        reservation.setDateDebut(req.getDateDebut());
        reservation.setDateFin(req.getDateFin());
        reservation.setAdresse(req.getAdresse().trim());
        reservation.setInstructions(req.getInstructions());
        reservation.calculerMontant(); // T12

        Reservation enregistree = reservationRepository.save(reservation);
        notificationService.notifierReservationCreee(enregistree); // US-06
        return enregistree;
    }

    private boolean estVide(String s) {
        return s == null || s.isBlank();
    }

    // ---------- US-05 : gérer une demande ----------

    @Transactional
    public Reservation confirmer(Long id) {
        Reservation reservation = trouverParId(id);
        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Seule une demande EN_ATTENTE peut être confirmée (statut actuel : "
                            + reservation.getStatut() + ")");
        }
        reservation.confirmer();
        Reservation enregistree = reservationRepository.save(reservation);
        notificationService.notifierReservationConfirmee(enregistree);
        return enregistree;
    }

    @Transactional
    public Reservation annuler(Long id) {
        Reservation reservation = trouverParId(id);
        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cette réservation est déjà annulée");
        }
        reservation.annuler();
        Reservation enregistree = reservationRepository.save(reservation);
        notificationService.notifierReservationAnnulee(enregistree);
        return enregistree;
    }

    // ---------- consultation ----------

    @Transactional(readOnly = true)
    public Reservation trouverParId(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Réservation introuvable : " + id));
    }

    /** Filtre par prestataire, ou par email du client ; sans filtre, renvoie tout. */
    @Transactional(readOnly = true)
    public List<Reservation> lister(Long prestataireId, String clientEmail) {
        if (prestataireId != null) {
            return reservationRepository.findByPrestataireIdOrderByDateDebutDesc(prestataireId);
        }
        if (clientEmail != null && !clientEmail.isBlank()) {
            return reservationRepository
                    .findByClientEmailIgnoreCaseOrderByDateDebutDesc(clientEmail.trim());
        }
        return reservationRepository.findAll();
    }
}

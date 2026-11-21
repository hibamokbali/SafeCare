package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.*;
import com.safecare.Safecare_Back.repository.ClientRepository;
import com.safecare.Safecare_Back.repository.DisponibiliteRepository;
import com.safecare.Safecare_Back.repository.PrestataireRepository;
import com.safecare.Safecare_Back.repository.ReservationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final PrestataireRepository prestataireRepository;
    private final ClientRepository clientRepository;
    private final DisponibiliteRepository disponibiliteRepository;
    private final NotificationService notificationService;

    public ReservationService(
            ReservationRepository reservationRepository,
            PrestataireRepository prestataireRepository,
            ClientRepository clientRepository,
            DisponibiliteRepository disponibiliteRepository,
            NotificationService notificationService) {
        this.reservationRepository = reservationRepository;
        this.prestataireRepository = prestataireRepository;
        this.clientRepository = clientRepository;
        this.disponibiliteRepository = disponibiliteRepository;
        this.notificationService = notificationService;
    }

    // clientId = client connecté (l'email marche encore pour l'ancien front)
    @Transactional
    public Reservation creer(Long prestataireId, Long clientId, Reservation req) {
        if (req.getDateDebut() == null || req.getDateFin() == null) {
            throw erreur(HttpStatus.BAD_REQUEST, "Les dates de début et de fin sont obligatoires");
        }
        if (req.getDateDebut().isBefore(LocalDateTime.now())) {
            throw erreur(HttpStatus.BAD_REQUEST, "La date de début ne peut pas être dans le passé");
        }
        if (!req.getDateFin().isAfter(req.getDateDebut())) {
            throw erreur(HttpStatus.BAD_REQUEST, "La date de fin doit être après la date de début");
        }
        if (estVide(req.getAdresse())) {
            throw erreur(HttpStatus.BAD_REQUEST, "L'adresse est obligatoire");
        }

        Prestataire prestataire = prestataireRepository.findById(prestataireId)
                .orElseThrow(() -> erreur(HttpStatus.NOT_FOUND, "Prestataire introuvable : " + prestataireId));
        if (prestataire.getStatutCompte() != StatutCompte.APPROUVE) {
            throw erreur(HttpStatus.CONFLICT, "Ce prestataire n'a pas encore été validé par l'administrateur");
        }

        Client client = clientConnecte(clientId, req.getClient());

        verifierDisponibilite(prestataire, req.getDateDebut(), req.getDateFin());

        if (reservationRepository.existeChevauchement(prestataireId, req.getDateDebut(), req.getDateFin())) {
            throw erreur(HttpStatus.CONFLICT, "Ce créneau est déjà réservé pour ce prestataire");
        }

        // on ne prend pas id, montant et statut de la requête
        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setPrestataire(prestataire);
        reservation.setDateDebut(req.getDateDebut());
        reservation.setDateFin(req.getDateFin());
        reservation.setAdresse(req.getAdresse().trim());
        reservation.setInstructions(req.getInstructions());
        reservation.calculerMontant();
        reservation.envoyerDemande();

        Reservation enregistree = reservationRepository.save(reservation);
        notificationService.notifierReservationCreee(enregistree);
        return enregistree;
    }

    private Client clientConnecte(Long clientId, Client donnees) {
        if (clientId != null) {
            return clientRepository.findById(clientId)
                    .orElseThrow(() -> erreur(HttpStatus.NOT_FOUND, "Client introuvable : " + clientId));
        }
        if (donnees != null && !estVide(donnees.getEmail())) {
            Client client = clientRepository.findByEmailIgnoreCase(donnees.getEmail().trim()).orElse(null);
            if (client != null && client.getMotDePasse() != null) {
                return client;
            }
        }
        throw erreur(HttpStatus.UNAUTHORIZED, "Connectez-vous ou créez un compte client pour réserver");
    }

    // 1 jour : tout le créneau doit être dispo / plusieurs jours : arrivée et départ dispo
    private void verifierDisponibilite(Prestataire p, LocalDateTime debut, LocalDateTime fin) {
        List<Disponibilite> dispos = disponibiliteRepository.findByPrestataireId(p.getId());
        if (dispos.isEmpty()) return;   // pas de planning -> pas de contrôle

        if (debut.toLocalDate().equals(fin.toLocalDate())) {
            if (!couvre(dispos, debut, debut.toLocalTime(), fin.toLocalTime())) {
                throw indisponible(debut);
            }
            return;
        }
        if (!couvre(dispos, debut, debut.toLocalTime(), debut.toLocalTime())) throw indisponible(debut);
        if (!couvre(dispos, fin, fin.toLocalTime(), fin.toLocalTime())) throw indisponible(fin);
    }

    private boolean couvre(List<Disponibilite> dispos, LocalDateTime jour,
                           java.time.LocalTime heureDebut, java.time.LocalTime heureFin) {
        return dispos.stream()
                .filter(d -> d.getJour() == jour.getDayOfWeek())
                .anyMatch(d -> d.estDisponible(heureDebut, heureFin));
    }

    private ResponseStatusException indisponible(LocalDateTime moment) {
        String nomJour = moment.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.FRANCE);
        return erreur(HttpStatus.CONFLICT, "Le prestataire n'est pas disponible le " + nomJour
                + " à " + moment.toLocalTime() + " : consultez ses disponibilités");
    }

    @Transactional
    public Reservation confirmer(Long id, Long prestataireId) {
        Reservation reservation = trouverParId(id);
        verifierPrestataire(reservation, prestataireId);
        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            throw erreur(HttpStatus.CONFLICT, "Seule une demande EN_ATTENTE peut être confirmée (statut actuel : "
                    + reservation.getStatut() + ")");
        }
        if (reservation.getDateDebut().isBefore(LocalDateTime.now())) {
            throw erreur(HttpStatus.CONFLICT, "La date de début est déjà passée : la demande ne peut plus être confirmée");
        }
        reservation.confirmer();
        Reservation enregistree = reservationRepository.save(reservation);
        notificationService.notifierReservationConfirmee(enregistree);
        return enregistree;
    }

    @Transactional
    public Reservation annuler(Long id, Long prestataireId) {
        Reservation reservation = trouverParId(id);
        verifierPrestataire(reservation, prestataireId);
        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            throw erreur(HttpStatus.CONFLICT, "Cette réservation est déjà annulée");
        }
        if (reservation.verifierPrestationTerminee()) {
            throw erreur(HttpStatus.CONFLICT, "Cette prestation est terminée : elle ne peut plus être annulée");
        }
        reservation.annuler();
        Reservation enregistree = reservationRepository.save(reservation);
        notificationService.notifierReservationAnnulee(enregistree);
        return enregistree;
    }

    @Transactional
    public Reservation annulerParClient(Long id, Long clientId) {
        Reservation reservation = trouverParId(id);
        if (clientId == null || !reservation.getClient().getId().equals(clientId)) {
            throw erreur(HttpStatus.FORBIDDEN, "Vous ne pouvez annuler que vos propres réservations");
        }
        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            throw erreur(HttpStatus.CONFLICT, "Cette réservation est déjà annulée");
        }
        if (reservation.verifierPrestationTerminee() || reservation.getDateDebut().isBefore(LocalDateTime.now())) {
            throw erreur(HttpStatus.CONFLICT, "La prestation a déjà commencé : elle ne peut plus être annulée");
        }
        if (!reservation.verifierDelai()) {
            throw erreur(HttpStatus.CONFLICT,
                    "Annulation impossible : la réservation est confirmée et commence dans moins de 12 heures");
        }
        reservation.annulerParClient();
        Reservation enregistree = reservationRepository.save(reservation);
        notificationService.notifierAnnulationParClient(enregistree);
        return enregistree;
    }

    @Transactional(readOnly = true)
    public Reservation trouverParId(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> erreur(HttpStatus.NOT_FOUND, "Réservation introuvable : " + id));
    }

    @Transactional(readOnly = true)
    public List<Reservation> lister(Long prestataireId, Long clientId, String clientEmail) {
        if (prestataireId != null) {
            return reservationRepository.findByPrestataireIdOrderByDateDebutDesc(prestataireId);
        }
        if (clientId != null) {
            return reservationRepository.findByClientIdOrderByDateDebutDesc(clientId);
        }
        if (clientEmail != null && !clientEmail.isBlank()) {
            return reservationRepository.findByClientEmailIgnoreCaseOrderByDateDebutDesc(clientEmail.trim());
        }
        return reservationRepository.findAll();
    }

    private void verifierPrestataire(Reservation r, Long prestataireId) {
        if (prestataireId != null && !r.getPrestataire().getId().equals(prestataireId)) {
            throw erreur(HttpStatus.FORBIDDEN, "Cette réservation ne vous concerne pas");
        }
    }

    private ResponseStatusException erreur(HttpStatus statut, String message) {
        return new ResponseStatusException(statut, message);
    }

    private boolean estVide(String s) {
        return s == null || s.isBlank();
    }
}

package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.Notification;
import com.safecare.Safecare_Back.model.Reservation;
import com.safecare.Safecare_Back.model.TypeNotification;
import com.safecare.Safecare_Back.model.User;
import com.safecare.Safecare_Back.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** US-06 : notifications par email sur les événements de réservation. */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    /** Nouvelle demande : on prévient le prestataire et on accuse réception au client. */
    @Transactional
    public void notifierReservationCreee(Reservation r) {
        String nomClient = r.getClient().getPrenom() + " " + r.getClient().getNom();

        envoyer(r.getPrestataire(), TypeNotification.RESERVATION_CREEE, r,
                "Nouvelle demande de réservation",
                "Bonjour " + r.getPrestataire().getPrenom() + ",\n\n"
                        + nomClient + " souhaite vous réserver " + resume(r) + ".\n"
                        + "Vous pouvez confirmer ou annuler cette demande.\n\nL'équipe SafeCare");

        envoyer(r.getClient(), TypeNotification.RESERVATION_CREEE, r,
                "Votre demande de réservation a été envoyée",
                "Bonjour " + r.getClient().getPrenom() + ",\n\n"
                        + "Votre demande auprès de " + nomPrestataire(r) + " (" + resume(r) + ") "
                        + "a bien été envoyée. Vous serez prévenu dès sa réponse.\n\nL'équipe SafeCare");
    }

    @Transactional
    public void notifierReservationConfirmee(Reservation r) {
        envoyer(r.getClient(), TypeNotification.RESERVATION_CONFIRMEE, r,
                "Votre réservation est confirmée",
                "Bonjour " + r.getClient().getPrenom() + ",\n\n"
                        + nomPrestataire(r) + " a confirmé votre réservation (" + resume(r) + ").\n\n"
                        + "L'équipe SafeCare");
    }

    @Transactional
    public void notifierReservationAnnulee(Reservation r) {
        envoyer(r.getClient(), TypeNotification.RESERVATION_ANNULEE, r,
                "Votre réservation a été annulée",
                "Bonjour " + r.getClient().getPrenom() + ",\n\n"
                        + "La réservation auprès de " + nomPrestataire(r) + " (" + resume(r) + ") "
                        + "a été annulée.\n\nL'équipe SafeCare");
    }

    @Transactional(readOnly = true)
    public List<Notification> listerPourDestinataire(Long destinataireId) {
        return notificationRepository.findByDestinataireIdOrderByDateEnvoiDesc(destinataireId);
    }

    // ---------- utilitaires ----------

    /** Enregistre la notification en base puis envoie l'email. */
    private void envoyer(User destinataire, TypeNotification type, Reservation r,
                         String objet, String contenu) {
        Notification n = new Notification();
        n.setType(type);
        n.setObjet(objet);
        n.setContenu(contenu);
        n.setDestinataire(destinataire);
        n.setReservation(r);
        notificationRepository.save(n);

        emailService.envoyer(destinataire.getEmail(), objet, contenu);
    }

    private String nomPrestataire(Reservation r) {
        return r.getPrestataire().getPrenom() + " " + r.getPrestataire().getNom();
    }

    private String resume(Reservation r) {
        return "du " + r.getDateDebut().format(FORMAT) + " au " + r.getDateFin().format(FORMAT)
                + ", montant : " + String.format(Locale.FRANCE, "%.2f", r.getMontant()) + " DT";
    }
}

package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.Notification;
import com.safecare.Safecare_Back.model.Prestataire;
import com.safecare.Safecare_Back.model.Reservation;
import com.safecare.Safecare_Back.model.TypeNotification;
import com.safecare.Safecare_Back.model.User;
import com.safecare.Safecare_Back.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class NotificationService {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    public NotificationService(NotificationRepository notificationRepository, EmailService emailService) {
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
    }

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

    @Transactional
    public void notifierAnnulationParClient(Reservation r) {
        String nomClient = r.getClient().getPrenom() + " " + r.getClient().getNom();
        envoyer(r.getPrestataire(), TypeNotification.RESERVATION_ANNULEE, r,
                "Une réservation a été annulée par le client",
                "Bonjour " + r.getPrestataire().getPrenom() + ",\n\n"
                        + nomClient + " a annulé sa réservation (" + resume(r) + ").\n"
                        + "Ce créneau est de nouveau libre.\n\nL'équipe SafeCare");
    }

    @Transactional
    public void notifierCompteApprouve(Prestataire p) {
        envoyer(p, TypeNotification.COMPTE_APPROUVE, null,
                "Votre compte SafeCare est validé",
                "Bonjour " + p.getPrenom() + ",\n\n"
                        + "Votre compte a été validé par l'administrateur. "
                        + "Votre profil est maintenant visible par les clients.\n\nL'équipe SafeCare");
    }

    @Transactional
    public void notifierCompteRefuse(Prestataire p) {
        envoyer(p, TypeNotification.COMPTE_REFUSE, null,
                "Votre compte SafeCare n'a pas été validé",
                "Bonjour " + p.getPrenom() + ",\n\n"
                        + "Après vérification de vos documents, votre compte n'a pas été validé. "
                        + "Vous pouvez nous contacter pour plus d'informations.\n\nL'équipe SafeCare");
    }

    @Transactional(readOnly = true)
    public List<Notification> listerPourDestinataire(Long destinataireId) {
        return notificationRepository.findByDestinataireIdOrderByDateEnvoiDesc(destinataireId);
    }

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

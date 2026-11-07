package com.safecare.Safecare_Back.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * T13 : envoi des emails.
 * Si safecare.mail.enabled=false (ou si SMTP n'est pas configuré), l'email est
 * seulement affiché dans la console : pratique pour développer sans serveur SMTP.
 */
@Slf4j
@Service
public class EmailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final boolean actif;
    private final String expediteur;

    public EmailService(ObjectProvider<JavaMailSender> mailSenderProvider,
                        @Value("${safecare.mail.enabled:false}") boolean actif,
                        @Value("${safecare.mail.from:noreply@safecare.com}") String expediteur) {
        this.mailSenderProvider = mailSenderProvider;
        this.actif = actif;
        this.expediteur = expediteur;
    }

    public void envoyer(String destinataire, String objet, String contenu) {
        JavaMailSender sender = mailSenderProvider.getIfAvailable();

        if (!actif || sender == null) {
            log.info("[EMAIL SIMULÉ] à={} | objet={}\n{}", destinataire, objet, contenu);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(expediteur);
            message.setTo(destinataire);
            message.setSubject(objet);
            message.setText(contenu);
            sender.send(message);
            log.info("Email envoyé à {}", destinataire);
        } catch (MailException e) {
            // Un échec d'envoi ne doit pas annuler la réservation
            log.error("Échec d'envoi de l'email à {} : {}", destinataire, e.getMessage());
        }
    }
}

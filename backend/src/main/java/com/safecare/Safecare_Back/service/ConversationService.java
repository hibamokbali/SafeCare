package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.*;
import com.safecare.Safecare_Back.repository.ConversationRepository;
import com.safecare.Safecare_Back.repository.MessageRepository;
import com.safecare.Safecare_Back.repository.PrestataireRepository;
import com.safecare.Safecare_Back.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final PrestataireRepository prestataireRepository;
    private final UserRepository userRepository;
    private final ClientService clientService;

    public ConversationService(
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            PrestataireRepository prestataireRepository,
            UserRepository userRepository,
            ClientService clientService) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.prestataireRepository = prestataireRepository;
        this.userRepository = userRepository;
        this.clientService = clientService;
    }

    @Transactional
    public Conversation demarrer(Long expediteurId, Long destinataireId, String contenu) {

        if (contenu == null || contenu.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le message ne peut pas être vide");
        }
        if (expediteurId.equals(destinataireId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Un utilisateur ne peut pas s'écrire à lui-même");
        }

        User expediteur = userRepository.findById(expediteurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Expéditeur introuvable : " + expediteurId));
        User destinataire = userRepository.findById(destinataireId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Destinataire introuvable : " + destinataireId));

        // Identifier qui est le client et qui est le prestataire
        Client client;
        Prestataire prestataire;
        if (expediteur instanceof Client c && destinataire instanceof Prestataire p) {
            client = c;
            prestataire = p;
        } else if (expediteur instanceof Prestataire p && destinataire instanceof Client c) {
            client = c;
            prestataire = p;
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Une conversation doit relier un client et un prestataire");
        }

        Conversation conversation = conversationRepository
                .findByClientIdAndPrestataireId(client.getId(), prestataire.getId())
                .orElseGet(() -> {
                    Conversation nouvelle = new Conversation();
                    nouvelle.setClient(client);
                    nouvelle.setPrestataire(prestataire);
                    return conversationRepository.save(nouvelle);
                });

        ajouterMessage(conversation, expediteur, contenu);
        return conversation;
    }

    @Transactional
    public Message envoyerMessage(Long conversationId, Long expediteurId, String contenu) {
        Conversation conversation = trouverParId(conversationId);

        User expediteur = userRepository.findById(expediteurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Expéditeur introuvable : " + expediteurId));

        boolean participant = expediteur.getId().equals(conversation.getClient().getId())
                || expediteur.getId().equals(conversation.getPrestataire().getId());
        if (!participant) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Cet utilisateur ne participe pas à la conversation");
        }

        return ajouterMessage(conversation, expediteur, contenu);
    }

    @Transactional(readOnly = true)
    public Conversation trouverParId(Long id) {
        return conversationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Conversation introuvable : " + id));
    }

    // Messages d'une conversation, du plus ancien au plus récent.
    @Transactional(readOnly = true)
    public List<Message> consulterMessages(Long conversationId) {
        return new ArrayList<>(trouverParId(conversationId).getMessages());
    }

    @Transactional(readOnly = true)
    public List<Conversation> listerParPrestataire(Long prestataireId) {
        return conversationRepository.findByPrestataireId(prestataireId);
    }

    @Transactional(readOnly = true)
    public List<Conversation> listerParClient(Long clientId) {
        return conversationRepository.findByClientId(clientId);
    }

    private Message ajouterMessage(Conversation conversation, User expediteur, String contenu) {
        if (contenu == null || contenu.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le message ne peut pas être vide");
        Message message = new Message();
        message.setContenu(contenu.trim());
        message.setExpediteur(expediteur);
        conversation.ajouterMessage(message);
        return messageRepository.save(message);
    }
}

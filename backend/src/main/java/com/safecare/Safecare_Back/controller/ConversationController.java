package com.safecare.Safecare_Back.controller;

import com.safecare.Safecare_Back.model.Conversation;
import com.safecare.Safecare_Back.model.Message;
import com.safecare.Safecare_Back.service.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** US-04 : messagerie interne. */
@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Conversation demarrer(@RequestParam Long expediteurId,
                                 @RequestParam Long destinataireId,
                                 @RequestParam String message) {
        return service.demarrer(expediteurId, destinataireId, message);
    }

    @PostMapping("/{id}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public Message envoyerMessage(@PathVariable Long id,
                                  @RequestParam Long expediteurId,
                                  @RequestParam String contenu) {
        return service.envoyerMessage(id, expediteurId, contenu);
    }

    @GetMapping("/{id}")
    public Conversation trouver(@PathVariable Long id) {
        return service.trouverParId(id);
    }

    @GetMapping("/{id}/messages")
    public List<Message> messages(@PathVariable Long id) {
        return service.consulterMessages(id);
    }

    /** Conversations d'un prestataire ou d'un client (un des deux paramètres). */
    @GetMapping
    public List<Conversation> lister(@RequestParam(required = false) Long prestataireId,
                                     @RequestParam(required = false) Long clientId) {
        if (prestataireId != null) {
            return service.listerParPrestataire(prestataireId);
        }
        if (clientId != null) {
            return service.listerParClient(clientId);
        }
        throw new org.springframework.web.server.ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Précise prestataireId ou clientId");
    }
}

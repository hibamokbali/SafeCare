package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.Client;
import com.safecare.Safecare_Back.model.Enfant;
import com.safecare.Safecare_Back.repository.ClientRepository;
import com.safecare.Safecare_Back.repository.EnfantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EnfantService {

    private final EnfantRepository enfantRepository;
    private final ClientRepository clientRepository;

    public EnfantService(EnfantRepository enfantRepository, ClientRepository clientRepository) {
        this.enfantRepository = enfantRepository;
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<Enfant> listerParClient(Long clientId) {
        verifierClient(clientId);
        return enfantRepository.findByClientId(clientId);
    }

    @Transactional(readOnly = true)
    public Enfant trouverParId(Long id) {
        return enfantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enfant introuvable : " + id));
    }

    @Transactional
    public Enfant ajouter(Long clientId, Enfant enfant) {
        Client client = verifierClient(clientId);
        enfant.setId(null);
        enfant.setClient(client);
        return enfantRepository.save(enfant);
    }

    @Transactional
    public Enfant modifier(Long id, Enfant donnees) {
        Enfant enfant = trouverParId(id);
        enfant.setPrenom(donnees.getPrenom());
        enfant.setAge(donnees.getAge());
        enfant.setBesoinsParticuliers(donnees.getBesoinsParticuliers());
        return enfantRepository.save(enfant);
    }

    @Transactional
    public void supprimer(Long id) {
        if (!enfantRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Enfant introuvable : " + id);
        }
        enfantRepository.deleteById(id);
    }

    private Client verifierClient(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable : " + clientId));
    }
}

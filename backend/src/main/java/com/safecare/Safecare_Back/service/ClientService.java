package com.safecare.Safecare_Back.service;

import com.safecare.Safecare_Back.model.Client;
import com.safecare.Safecare_Back.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;

    /** Le client n'a pas de compte : on le retrouve par son email, sinon on le crée. */
    @Transactional
    public Client trouverOuCreer(String nom, String prenom, String email, String telephone) {
        if (estVide(nom) || estVide(prenom) || estVide(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Nom, prénom et email du client sont obligatoires");
        }
        String emailNettoye = email.trim();
        Client client = clientRepository.findByEmailIgnoreCase(emailNettoye)
                .orElseGet(Client::new);
        client.setNom(nom.trim());
        client.setPrenom(prenom.trim());
        client.setEmail(emailNettoye);
        client.setTelephone(telephone);
        return clientRepository.save(client);
    }

    private boolean estVide(String s) {
        return s == null || s.isBlank();
    }
}
